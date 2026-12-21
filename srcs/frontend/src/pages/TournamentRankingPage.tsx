import { useCallback, useEffect, useRef, useState, type CSSProperties } from 'react';
import Header from '../components/Header'; // componente header
import Footer from '../components/Footer'; // componente pie de pagina
import { useAuth } from '../hooks/useAuth'; // para el token
import { useNavigate, useParams } from 'react-router-dom'; // para navegar y leer parámetros de la URL
import type {
    ApiBracket,
    ApiDetails,
    ApiRanking,
    ApiState,
    ApiUserBatchProfile,
    CloseRoundOutcome,
    PointsChange,
    TournamentEditForm,
    TournamentMatch,
    TournamentRound,
    TournamentView,
} from '../types/tournamentRanking';

const REFRESH_INTERVAL_MS = 30000; // refresca la pagina cada 30s

async function authenticatedFetch(
    input: RequestInfo | URL,
    init: RequestInit,
    token: string | null,
    logout: () => void,
): Promise<Response> {
    const headers = new Headers(init.headers);
    if (token) headers.set('Authorization', `Bearer ${token}`);

    const response = await fetch(input, { ...init, headers });
    if (response.status === 401) logout();
    return response;
}

// Revisa si la petición fue correcta.
async function closeRound(
    id: number,
    round: number,
    token: string | null,
    logout: () => void,
): Promise<CloseRoundOutcome> {
    const response = await authenticatedFetch(`/tournament/admin/${id}/rounds/${round}/close`, {
        method: 'POST',
    }, token, logout);
    if (!response.ok) {
        const body = await response.json().catch(() => null) as { message?: unknown } | null;
        throw new Error(
            typeof body?.message === 'string'
                ? body.message
                : `No se pudo cerrar la fase (HTTP ${response.status}).`,
        );
    }
    return response.json() as Promise<CloseRoundOutcome>;
}

// endpoint: /tournament/inscription/join para unirse a un torneo
async function joinTournament(
    id: number,
    token: string | null,
    logout: () => void,
): Promise<{ ok: boolean; message?: string }> {
    try {
        const response = await authenticatedFetch(`/tournament/inscription/${id}/join`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
        }, token, logout);
        if (response.ok) return { ok: true };
        const body = await response.json().catch(() => null);
        return { ok: false, message: body?.message ?? 'No se pudo completar la inscripción.' };
    } catch {
        return { ok: false, message: 'Error de conexión.' };
    }
}

// endpoint: /tournament/inscription/leave para salir de un torneo
async function leaveTournament(
    id: number,
    token: string | null,
    logout: () => void,
): Promise<boolean> {
    try {
        const response = await authenticatedFetch(`/tournament/inscription/${id}/leave`, {
            method: 'DELETE',
            headers: { 'Content-Type': 'application/json' },
        }, token, logout);
        return response.ok;
    } catch {
        return false;
    }
}

class TournamentNotFoundError extends Error {}

//Lanza TournamentNotFoundError si recibe un 404 y un error normal para otros fallos.
async function fetchJson<T>(url: string, token: string | null, logout: () => void): Promise<T> {
    const response = await authenticatedFetch(url, {}, token, logout);
    if (response.status === 404) throw new TournamentNotFoundError();
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    return response.json() as Promise<T>;
}

// Devuelve null si todo fue bien, o un mapa participantId -> mensaje de error.
async function savePoints(
    id: number,
    round: number,
    changes: PointsChange[],
    token: string | null,
    logout: () => void,
): Promise<Record<string, string> | null> {
    let response: Response;
    try {
        response = await authenticatedFetch(`/tournament/admin/${id}/points`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ round, points: changes }),
        }, token, logout);
    } catch {
        return Object.fromEntries(changes.map((c) => [c.participantId, 'Error de conexión.']));
    }
    if (response.ok) return null;

    let serverErrors: Record<string, string> | null = null;
    try {
        const body = (await response.json()) as { errors?: Record<string, string> };
        if (body.errors && typeof body.errors === 'object') serverErrors = body.errors;
    } catch {
        // el cuerpo no es JSON
    }
    const fallback = response.status === 401 ? 'No autorizado.' : `Error ${response.status}.`;
        return Object.fromEntries(
            changes.map((change) => [
                change.participantId,
                serverErrors?.[change.participantId] ?? serverErrors?.general ?? fallback,
            ]),
        );
    }

// Puesto según la ronda en la que cae: final 1/2, semifinal 3, cuartos 4, octavos 8...
function getEliminationRanks(rounds: TournamentRound[]): Map<string, number> {
    const ranks = new Map<string, number>();
    rounds.forEach((round, index) => {
        const fromEnd = rounds.length - 1 - index;
        const loserRank = fromEnd === 0 ? 2 : fromEnd === 1 ? 3 : fromEnd === 2 ? 4 : 2 ** fromEnd;
        for (const match of round.matches) {
            if (!match.winnerId) continue;
            if (fromEnd === 0) ranks.set(match.winnerId, 1);
            for (const id of [match.participant1Id, match.participant2Id]) {
                if (id && id !== match.winnerId) ranks.set(id, loserRank);
            }
        }
    });
    return ranks;
}

function getActiveRoundParticipantIds(tournament: TournamentView, roundNumber: number): Set<string> {
    const round = tournament.bracket?.find((candidate) => candidate.name === `Ronda ${roundNumber}`);
    return new Set(
        round?.matches
            .filter((match) => !match.winnerId)
            .flatMap((match) => [match.participant1Id, match.participant2Id])
            .filter((participantId) => participantId !== '') ?? [],
    );
}

async function loadTournament(
    id: number,
    token: string | null,
    logout: () => void,
): Promise<TournamentView> {
    const base = `/tournament/${id}`;
    const [details, bracket, ranking, state] = await Promise.all([
        fetchJson<ApiDetails>(base, token, logout),
        fetchJson<ApiBracket>(`${base}/bracket`, token, logout),
        fetchJson<ApiRanking>(`${base}/ranking`, token, logout),
        fetchJson<ApiState>(`${base}/state`, token, logout),
    ]);
    const cancelled = state.status === 'CANCELLED';

    const rounds: TournamentRound[] = bracket.rounds.map((round) => ({
        name: `Ronda ${round.roundNumber}`,
        matches: round.matches.map((match) => ({
            id: String(match.id),
            participant1Id: match.participant1?.id ?? '',
            participant2Id: match.participant2?.id ?? '',
            winnerId: match.winnerId ?? undefined,
        })),
    }));

    const eliminationRanks = getEliminationRanks(rounds);

    const openRound = [...bracket.rounds]
        .sort((a, b) => a.roundNumber - b.roundNumber)
        .find((round) => round.matches.some((match) => !match.winnerId))?.roundNumber ?? null;

    return {
        name: details.name,
        description: details.description,
        location: details.location,
        creationTime: details.creationTime,
        initTime: details.initTime,
        inscriptionFinalTime: details.inscriptionFinalTime,
        capacity: details.capacity,
        enrolled: details.participants.map((participant) => participant.id),
        ranking: cancelled
            ? []
            : ranking.entries.map((entry) => ({ id: entry.participantId, points: entry.points, pointsEntered: entry.pointsEntered, pointsRound: entry.pointsRound, rank: eliminationRanks.get(entry.participantId) ?? entry.rank })),
        bracket: !cancelled && rounds.length ? rounds : null,
        status: state.status,
        registrationOpen: state.registrationOpen,
        cancelled,
        started: state.status === 'STARTED',
        openRound,
    };
}

//calcula la altura central de un partido en el tablero
function getMatchCenterY(index: number, matchCount: number, capacity: number): number {
    return ((index + 0.5) * (capacity * 20)) / matchCount;
}

//genera los trazos SVG que unen cada partido con el de la ronda siguiente, a izq. y dcha., con la final en el centro
function getBracketConnectors(
    leftRounds: TournamentMatch[][],
    rightRounds: TournamentMatch[][],
    finalRound: TournamentRound,
    capacity: number,
): string[] {
    const paths: string[] = [];
    const finalColumn = leftRounds.length;

    const addRoundConnectors = (rounds: TournamentMatch[][], side: 'left' | 'right') => {
        rounds.forEach((round, stage) => {
            const nextRound = rounds[stage + 1];
            const childMatches = round;

            if (nextRound) {
                const childColumn = side === 'left' ? stage : finalColumn + 1 + (rounds.length - 1 - stage);
                const parentColumn = side === 'left' ? stage + 1 : childColumn - 1;
                const fromX = childColumn * 100 + (side === 'left' ? 90 : 10);
                const toX = parentColumn * 100 + (side === 'left' ? 10 : 90);
                const middleX = (fromX + toX) / 2;

                nextRound.forEach((_, parentIndex) => {
                    const firstChild = parentIndex * 2;
                    const secondChild = firstChild + 1;
                    const firstY = getMatchCenterY(firstChild, childMatches.length, capacity);
                    const parentY = getMatchCenterY(parentIndex, nextRound.length, capacity);

                    if (secondChild < childMatches.length) {
                        const secondY = getMatchCenterY(secondChild, childMatches.length, capacity);
                        paths.push(`M ${fromX} ${firstY} H ${middleX}`);
                        paths.push(`M ${fromX} ${secondY} H ${middleX}`);
                        paths.push(`M ${middleX} ${firstY} V ${secondY}`);
                        paths.push(`M ${middleX} ${parentY} H ${toX}`);
                    } else {
                        paths.push(`M ${fromX} ${firstY} H ${toX}`);
                    }
                });
            }
        });
    };

    addRoundConnectors(leftRounds, 'left');
    addRoundConnectors(rightRounds, 'right');

    const leftSemi = leftRounds.at(-1)?.[0];
    const rightSemi = rightRounds.at(-1)?.[0];
    const finalMatch = finalRound.matches[0];
    if (leftSemi && finalMatch) {
        const fromX = (finalColumn - 1) * 100 + 90;
        const toX = finalColumn * 100 + 10;
        const y = getMatchCenterY(0, leftRounds.at(-1)!.length, capacity);
        paths.push(`M ${fromX} ${y} H ${toX}`);
    }
    if (rightSemi && finalMatch) {
        const fromX = (finalColumn + 1) * 100 + 10;
        const toX = finalColumn * 100 + 90;
        const y = getMatchCenterY(0, rightRounds.at(-1)!.length, capacity);
        paths.push(`M ${fromX} ${y} H ${toX}`);
    }

    return paths;
}

function createEmptyBracket(capacity: number): TournamentRound[] {
    const rounds: TournamentRound[] = [];

    for (
        let matchCount = capacity / 2, roundNumber = 1;
        matchCount >= 1;
        matchCount /= 2, roundNumber++
    ) {
        rounds.push({
            name: `Ronda ${roundNumber}`,
            matches: Array.from({ length: matchCount }, (_, index) => ({
                id: `placeholder-${roundNumber}-${index + 1}`,
                participant1Id: '',
                participant2Id: '',
            })),
        });
    }

    return rounds;
}

//divide las rondas en mitad izq. y mitad dcha., con la final en medio, monta una regilla CSS con los partidos y un SGV encima para las lineas
function TournamentBracket({ tournament, usernames }: { tournament: TournamentView; usernames: Record<number, string> }) {
    const rounds = tournament.bracket ?? createEmptyBracket(tournament.capacity);
    const finalRound = rounds.at(-1);
    if (!finalRound) return null;

    const roundsBeforeFinal = rounds.slice(0, -1);
    const leftRounds = roundsBeforeFinal.map((round) =>
        round.matches.slice(0, Math.ceil(round.matches.length / 2)),
    );
    const rightRounds = roundsBeforeFinal.map((round) =>
        round.matches.slice(Math.ceil(round.matches.length / 2)),
    );
    const finalColumn = leftRounds.length;
    const columnCount = leftRounds.length + 1 + rightRounds.length;
    const boardHeight = tournament.capacity * 20;
    const connectors = getBracketConnectors(
        leftRounds,
        rightRounds,
        finalRound,
        tournament.capacity,
    );
    const boardStyle: CSSProperties = {
        gridTemplateColumns: `repeat(${columnCount}, 100px)`,
        gridTemplateRows: `repeat(${tournament.capacity}, 20px)`,
        width: `${columnCount * 100}px`,
        height: `${boardHeight}px`,
    };

    // Partido jugado: caja gris. En la final solo se apaga el perdedor
    const renderMatch = (
        match: TournamentRound['matches'][number],
        column: number,
        row: number,
        span: number,
        isFinal = false,
    ) => {
        const played = !!match.winnerId;
        const slotClass = (participantId: string) =>
            isFinal && played && participantId && participantId !== match.winnerId
                ? 'bg-gray-300 text-gray-500'
                : '';

        return (
            <div
                className={`z-[1] flex min-h-[36px] w-[84px] flex-col justify-center self-center justify-self-center border text-[0.65rem] leading-[1.2] ${
                    played && !isFinal
                        ? 'border-gray-400 bg-gray-300 text-gray-500'
                        : 'border-black bg-lime-600/50'
                }`}
                key={match.id}
                style={{
                    gridColumn: column + 1,
                    gridRow: `${row + 1} / span ${span}`,
                }}
            >
                <span className={`overflow-hidden text-ellipsis whitespace-nowrap px-1 py-[0.2rem] ${slotClass(match.participant1Id)}`}>
                    {match.participant1Id ? (usernames[Number(match.participant1Id)] ?? match.participant1Id) : 'Por definir'}
                </span>
                <span className={`overflow-hidden text-ellipsis whitespace-nowrap border-t px-1 py-[0.2rem] ${
                    played && !isFinal ? 'border-gray-400' : 'border-black'
                } ${slotClass(match.participant2Id)}`}>
                    {match.participant2Id ? (usernames[Number(match.participant2Id)] ?? match.participant2Id) : 'Por definir'}
                </span>
            </div>
        );
    };

    const renderSideRounds = (sideRounds: TournamentMatch[][], side: 'left' | 'right') =>
        sideRounds.flatMap((matches, stage) => {
            const column = side === 'left'
                ? stage
                : finalColumn + 1 + (sideRounds.length - 1 - stage);
            const span = Math.max(1, Math.floor(tournament.capacity / matches.length));

            return matches.map((match, index) =>
                renderMatch(match, column, index * span, span),
            );
        });

    const finalMatch = finalRound.matches[0];
    const finalSpan = Math.max(1, tournament.capacity);

    return (
        <div className="w-full overflow-auto border border-black rounded bg-white p-3">
            <div className="relative mx-auto grid items-center" style={boardStyle}>
                <svg
                    className="pointer-events-none absolute inset-0 h-full w-full overflow-visible"
                    viewBox={`0 0 ${columnCount * 100} ${boardHeight}`}
                    preserveAspectRatio="none"
                    aria-hidden="true"
                >
                    {connectors.map((path, index) => (
                        <path
                            key={index}
                            d={path}
                            className="fill-none stroke-[#0059E4] [stroke-width:1.5] [vector-effect:non-scaling-stroke]"
                        />
                    ))}
                </svg>
                {renderSideRounds(leftRounds, 'left')}
                {renderSideRounds(rightRounds, 'right')}
                {finalMatch && renderMatch(finalMatch, finalColumn, 0, finalSpan, true)}
            </div>
        </div>
    );
}

// Convierte una fecha ISO a un formato compatible con input type="datetime-local"
const toLocalInput = (iso: string) => {
    const d = new Date(iso);
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
};

// Actualiza la configuración del torneo mediante una solicitud PUT al servidor.
const updateTournamentConfig = async (
        data: { id: number; name: string; description: string; location: string; inscriptionEventTime: string; initEventTime: string },
        token: string | null,
        logout: () => void,
    ) => {
        const res = await authenticatedFetch(`/tournament/inscription/admin/${data.id}/change-config`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data),
        }, token, logout);
        if (!res.ok) {
            const body = await res.json().catch(() => null);
            throw new Error(body?.message ?? 'No se pudo actualizar el torneo.');
        }
    };

const deleteTournamentById = async (id: number, token: string | null, logout: () => void) => {
    const res = await authenticatedFetch(`/tournament/inscription/admin/${id}/delete`, {
        method: 'DELETE',
    }, token, logout);
    if (!res.ok) {
        throw new Error('No se pudo borrar el torneo.');
    }
};

export default function TournamentRankingPage() {
    const { id } = useParams();
    const { token, isAdmin, logout } = useAuth();
    const navigate = useNavigate();    
    const tournamentId = Number(id);
    const isValidId = Number.isInteger(tournamentId) && tournamentId > 0;
    const [tournament, setTournament] = useState<TournamentView | null>(null);
    const [isLoading, setIsLoading] = useState(true);
    const [errorMessage, setErrorMessage] = useState<string | null>(null);
    const [editing, setEditing] = useState(false);
    const [editingRound, setEditingRound] = useState<number | null>(null);
    const [drafts, setDrafts] = useState<Record<string, string>>({});
    const [rowErrors, setRowErrors] = useState<Record<string, string>>({});
    const [saving, setSaving] = useState(false);
    const [reloadTick, setReloadTick] = useState(0);
    const [closing, setClosing] = useState(false);
    const [inscrit, setInscrit] = useState(false);
    const [inscriptionError, setInscriptionError] = useState<string | null>(null);
    const [loadingInscrit, setLoadingInscrit] = useState(false);
    const [editingTournament, setEditingTournament] = useState(false);
    const [editForm, setEditForm] = useState<TournamentEditForm>({
        name: '',
        description: '',
        location: '',
        inscriptionEventTime: '',
        initEventTime: '',
    });
    const [usernames, setUsernames] = useState<Record<number, string>>({});
    const [usernamesError, setUsernamesError] = useState<string | null>(null);
    const loadedUsernameIds = useRef(new Set<number>());
    const loadingUsernameIds = useRef(new Set<number>());

    const checkInscrito = useCallback(async (currentTournamentId: number): Promise<boolean> => {
        if (!token) return false;
        const response = await authenticatedFetch('/tournament/inscription/get-mine', {}, token, logout);
        if (!response.ok) {
            throw new Error(`No se pudo comprobar la inscripción (HTTP ${response.status}).`);
        }
        const mine: { id: number }[] = await response.json();
        return mine.some((entry) => Number(entry.id) === currentTournamentId);
    }, [token, logout]);

    //llama a loadTournament al entrar y cada 30s. limpia temporizador al salir y distingue "torneo no encontrado"
    useEffect(() => {
        if (!isValidId) return;

        let cancelled = false;
        let loaded = false;

        const refresh = () => {
            loadTournament(tournamentId, token, logout)
                .then((data) => {
                    if (cancelled) return;
                    loaded = true;
                    setTournament(data);
                    checkInscrito(tournamentId)
                        .then((isEnrolled) => {
                            if (cancelled) return;
                            setInscrit(isEnrolled);
                            setInscriptionError(null);
                        })
                        .catch((error: unknown) => {
                            if (cancelled) return;
                            setInscriptionError(error instanceof Error
                                ? error.message
                                : 'No se pudo comprobar la inscripción.');
                        });
                    setErrorMessage(null);
                })
                .catch((error: unknown) => {
                    if (cancelled) return;
                    if (error instanceof TournamentNotFoundError) {
                        loaded = false;
                        setTournament(null);
                        setErrorMessage('No se encontró el torneo.');
                    } else if (!loaded) {
                        setErrorMessage('No se pudo cargar el torneo. Inténtalo de nuevo más tarde.');
                    }
                })
                .finally(() => {
                    if (!cancelled) setIsLoading(false);
                });
        
        };

        refresh();
        const timer = window.setInterval(refresh, REFRESH_INTERVAL_MS);

        return () => {
            cancelled = true;
            window.clearInterval(timer);
        };
    }, [tournamentId, isValidId, token, logout, reloadTick, checkInscrito]);

    const visibleError = isValidId ? errorMessage : 'El identificador del torneo no es válido.';

    const activeParticipantIds = tournament && tournament.openRound !== null
        ? getActiveRoundParticipantIds(tournament, tournament.openRound)
        : new Set<string>();

    // entra en modo edicion y precarga los puntos de quien ya los tiene introducidos
   const startEditing = () => {
        if (!tournament || tournament.openRound === null) return;

        setEditingRound(tournament.openRound);
        const initialDrafts: Record<string, string> = {};
            for (const entry of tournament.ranking) {
                if (
                    activeParticipantIds.has(entry.id) &&
                    entry.pointsEntered &&
                    entry.pointsRound === tournament.openRound
                ) {
                    initialDrafts[entry.id] = String(entry.points);
                }
            }
            setDrafts(initialDrafts);
        setRowErrors({});
        setEditing(true);
    };

    const loadTournamentConfig = async () => {
        try {
            const res = await authenticatedFetch(
                `/tournament/inscription/${tournamentId}/get`,
                {},
                token,
                logout,
            );
            if (!res.ok) {
                throw new Error(`No se pudieron cargar los datos del torneo (HTTP ${res.status}).`);
            }
            const data = await res.json();
            setEditForm({
                name: data.name,
                description: data.description,
                location: data.location,
                inscriptionEventTime: toLocalInput(data.inscriptionEventTime),
                initEventTime: toLocalInput(data.initEventTime),
            });
            setEditingTournament(true);
        } catch (error) {
            alert(error instanceof Error
                ? error.message
                : 'No se pudieron cargar los datos del torneo.');
        }
    };

    const handleSaveEdition = async () => {
        if (!editForm.name.trim() || !editForm.location.trim() || !editForm.inscriptionEventTime || !editForm.initEventTime) {
            alert('Rellena nombre, ubicación y fechas.');
            return;
        }
        try {
            await updateTournamentConfig(
                {
                    id: tournamentId,
                    name: editForm.name,
                    description: editForm.description,
                    location: editForm.location,
                    inscriptionEventTime: new Date(editForm.inscriptionEventTime).toISOString(),
                    initEventTime: new Date(editForm.initEventTime).toISOString(),
                },
                token,
                logout,
            );
            setEditingTournament(false);
            setReloadTick((t) => t + 1);
        } catch (error) {
            alert(error instanceof Error ? error.message : 'No se pudo actualizar el torneo.');
        }
    };

    const handleBorrar = async () => {
        if (!window.confirm('¿Seguro que quieres borrar este torneo? Esta acción no se puede deshacer.')) return;
        try {
            await deleteTournamentById(tournamentId, token, logout);
            navigate('/tournaments');
        } catch (error) {
            alert(error instanceof Error ? error.message : 'No se pudo borrar el torneo.');
        }
    };

    //valida que el valor sea entero y mayor a 0. Envia solo lo que cambio o aun no tenia en esa ronda.
    const handleSave = async () => {
        if (!tournament || editingRound === null || saving) return;

        if (tournament.openRound !== editingRound) {
            setEditing(false);
            setDrafts({});
            setRowErrors({});
            return;
        }
        const openRoundMatches = tournament.bracket?.find((round) => round.name === `Ronda ${tournament.openRound}`)?.matches ?? [];
        const playing = new Set(
            openRoundMatches
                .filter((match) => !match.winnerId)
                .flatMap((match) => [match.participant1Id, match.participant2Id]),
        );

        const activeRoundParticipantIds = getActiveRoundParticipantIds(tournament, editingRound);
        const invalid: Record<string, string> = {};
        const changes: PointsChange[] = [];
        for (const entry of tournament.ranking) {
            if (!activeRoundParticipantIds.has(entry.id)) continue;
            const raw = drafts[entry.id];
            if (raw === undefined || !playing.has(entry.id))  continue;
            const value = Number(raw);
            if (raw.trim() === '' || !Number.isInteger(value) || value < 0) {
                invalid[entry.id] = 'Introduce un número entero mayor o igual que 0.';
            } else if (entry.pointsRound !== tournament.openRound || value !== entry.points) {
                const totalPoints = entry.pointsRound === editingRound ? value : entry.points + value;
                changes.push({ participantId: entry.id, points: totalPoints });
            }
        }
        if (Object.keys(invalid).length > 0) {
            setRowErrors(invalid);
            return;
        }
        if (changes.length === 0) {
            setRowErrors({});
            setEditing(false);
            return;
        }

        setSaving(true);
        setRowErrors({});
        const errors = await savePoints(tournamentId, editingRound, changes, token, logout);
        setSaving(false);

        if (errors) {
            setRowErrors(errors);
            return;
        }
        setEditing(false);
        setDrafts({});
        setReloadTick((tick: number) => tick + 1);
    };

    // llama a closeRound sobre la ronda abierta, y recarga si salio bien.
    const handleCloseRound = async () => {
        if (!tournament || tournament.openRound === null || closing) 
            return;
        setClosing(true);
        try {
            const result = await closeRound(tournamentId, tournament.openRound, token, logout);
            setReloadTick((tick: number) => tick + 1);
            const feedback = [`Partidos cerrados: ${result.resolved.length}.`];
            const pendingCounts = new Map<string, number>();
            Object.values(result.pending).forEach((status) => {
                pendingCounts.set(status, (pendingCounts.get(status) ?? 0) + 1);
            });
            pendingCounts.forEach((count, status) => {
                const message = status === 'TIE'
                    ? 'Empate: ajusta los puntos para resolver el partido.'
                    : status === 'POINTS_PENDING'
                        ? 'Faltan puntos por introducir en uno o ambos participantes.'
                        : `Partidos pendientes: ${status}.`;
                feedback.push(`${count}: ${message}`);
            });
            window.alert(feedback.join('\n'));
        } catch (error) {
            const message = error instanceof TypeError
                ? 'Error de conexión al cerrar la fase.'
                : error instanceof Error
                    ? error.message
                    : 'No se pudo cerrar la fase.';
            window.alert(message);
        } finally {
            setClosing(false);
        }
    };

    // llama a joinTournament para inscribirse en el torneo, y actualiza el estado si salio bien.
const handleInscrit = async () => {
    if (!tournament || inscrit) 
        return;
    setLoadingInscrit(true);
    const result = await joinTournament(tournamentId, token, logout);
    if (result.ok) {
        setInscrit(true);
        setReloadTick((tick: number) => tick + 1);
    } else {
        alert(result.message);
    }
    setLoadingInscrit(false);
};

// llama a leaveTournament para desinscribirse del torneo, y actualiza el estado si salio bien.
const handleUnsubscribe = async () => {
    if (!tournament || !inscrit) return;
    setLoadingInscrit(true);
    const ok = await leaveTournament(tournamentId, token, logout);
    if (ok) {
        setInscrit(false);
        setReloadTick((tick) => tick + 1);
    }
    setLoadingInscrit(false);
};

const enrolledIdsKey = [...new Set((tournament?.enrolled ?? [])
    .map(Number)
    .filter((userId) => Number.isSafeInteger(userId) && userId > 0))]
    .join(',');
useEffect(() => {
    if (!enrolledIdsKey) return;

    const loadingIds = loadingUsernameIds.current;
    const participantIds = enrolledIdsKey.split(',').map(Number);
    const idsToLoad = participantIds.filter((userId) =>
        !loadedUsernameIds.current.has(userId) && !loadingIds.has(userId)
    );
    if (idsToLoad.length === 0) return;

    idsToLoad.forEach((userId) => loadingIds.add(userId));
    let cancelled = false;

    const loadUsernames = async () => {
        try {
            setUsernamesError(null);
            const response = await authenticatedFetch('/user/batch', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(idsToLoad),
            }, token, logout);
            if (!response.ok) {
                throw new Error(`No se pudieron cargar los nombres de los participantes (HTTP ${response.status}).`);
            }

            const users: unknown = await response.json();
            if (!Array.isArray(users)) {
                throw new Error('La respuesta de nombres de usuario no es válida.');
            }

            const namesById: Record<number, string> = {};
            for (const user of users) {
                if (typeof user !== 'object' || user === null) continue;
                const profile = user as Partial<ApiUserBatchProfile>;
                const userId = Number(profile.id);
                if (idsToLoad.includes(userId) && typeof profile.username === 'string') {
                    namesById[userId] = profile.username;
                }
            }

            if (cancelled) return;
            Object.keys(namesById).forEach((userId) => loadedUsernameIds.current.add(Number(userId)));
            setUsernames((previous) => ({ ...previous, ...namesById }));
            if (idsToLoad.some((userId) => !namesById[userId])) {
                setUsernamesError('No se encontraron nombres para algunos participantes.');
            }
        } catch (error) {
            if (!cancelled) {
                setUsernamesError(error instanceof Error
                    ? error.message
                    : 'No se pudieron cargar los nombres de los participantes.');
            }
        } finally {
            idsToLoad.forEach((userId) => loadingIds.delete(userId));
        }
    };

    void loadUsernames();
    return () => {
        cancelled = true;
        idsToLoad.forEach((userId) => loadingIds.delete(userId));
    };
}, [enrolledIdsKey, token, logout]);

    const canEdit = !!tournament && !tournament.cancelled && tournament.openRound !== null && tournament.started; //controlador de botones
    const hasBracket = !!tournament?.bracket?.length;
    const rankingRows = hasBracket //usa el ranking real si hay cuadro. si no, lista a los inscritos con 0 puntos y sin puesto.
    ? tournament?.ranking ?? []
    : (tournament?.enrolled ?? []).map((id) => ({ id, points: 0, pointsEntered: false, pointsRound: null, rank: 0 }));

    return (
        <div className="bg-[url(../../public/xp.jpeg)] bg-cover flex flex-col min-h-screen font-mono text-black">
            <Header />
            <main className="w-full flex-1 p-2 min-[761px]:p-4">
                <div className="flex min-h-full w-full max-w-[1440px] flex-col mx-auto border-[#0059E4] border-4 rounded-lg bg-[#AFCEFA]">
                    {isValidId && isLoading ? (
                        <p className="m-auto p-8 text-center text-[#0059E4]" role="status">Cargando torneo...</p>
                    ) : visibleError || !tournament ? (
                        <p className="m-auto p-8 text-center text-red-500" role="alert">
                            {visibleError ?? 'No se encontró el torneo.'}
                        </p>
                    ) : (
                        <>
                            <section className="grid flex-1 grid-cols-1 border-b-4 border-[#0059E4] min-[761px]:[grid-template-columns:minmax(260px,0.8fr)_minmax(0,1.2fr)]">
                                <div className="tournament-details relative flex min-w-0 flex-col gap-[0.8rem] border-b-2 border-[#0059E4] p-4 min-[761px]:border-b-0 min-[761px]:border-r-2 min-[761px]:p-6">
                                    {!editingTournament ? (
                                        <h1 className="mb-2 break-words font-bold leading-[1.1] text-[#0059E4] text-shadow-[#0059E4]/30 text-shadow-lg [font-size:clamp(1.8rem,3vw,3rem)]">{tournament.name}</h1>
                                    ) : (
                                        <input
                                            type="text"
                                            value={editForm.name}
                                            onChange={(e) => setEditForm({ ...editForm, name: e.target.value })}
                                            className="w-full border border-black rounded bg-white p-2 text-black"
                                            placeholder="Nombre"
                                        />
                                    )}

                                    {!editingTournament ? (
                                        <p className="m-0 leading-[1.5]"><strong>Descripción:</strong> {tournament.description}</p>
                                    ) : (
                                        <textarea
                                            value={editForm.description}
                                            maxLength={250}
                                            onChange={(e) => setEditForm({ ...editForm, description: e.target.value })}
                                            className="w-full border border-black rounded bg-white p-2 text-black"
                                            placeholder="Descripción"
                                        />
                                    )}

                                    {!editingTournament ? (
                                        <p className="m-0 leading-[1.5]"><strong>Ubicación:</strong> {tournament.location}</p>
                                    ) : (
                                        <input
                                            type="text"
                                            value={editForm.location}
                                            maxLength={100}
                                            onChange={(e) => setEditForm({ ...editForm, location: e.target.value })}
                                            className="w-full border border-black rounded bg-white p-2 text-black"
                                            placeholder="Ubicación"
                                        />
                                    )}

                                    <p className="m-0 leading-[1.5]">
                                        <strong>Fecha Torneo:</strong>{' '}
                                        {!editingTournament ? (
                                            new Date(tournament.initTime).toLocaleDateString('es-ES')
                                        ) : (
                                            <input
                                                type="datetime-local"
                                                value={editForm.initEventTime}
                                                onChange={(e) => setEditForm({ ...editForm, initEventTime: e.target.value })}
                                                className="border border-black rounded bg-white p-2 text-black"
                                            />
                                        )}
                                    </p>
                                        
                                    <p className="m-0 leading-[1.5]">
                                        <strong>Inicio de inscripción:</strong>{' '}
                                        {new Date(tournament.creationTime).toLocaleDateString('es-ES')}
                                    </p>

                                    <p className="m-0 leading-[1.5]">
                                        <strong>Fin de inscripción:</strong>{' '}
                                        {!editingTournament ? (
                                            new Date(tournament.inscriptionFinalTime).toLocaleDateString('es-ES')
                                        ) : (
                                            <input
                                                type="datetime-local"
                                                value={editForm.inscriptionEventTime}
                                                onChange={(e) => setEditForm({ ...editForm, inscriptionEventTime: e.target.value })}
                                                className="border border-black rounded bg-white p-2 text-black"
                                            />
                                        )}
                                    </p>

                                    <div className="participant-count mt-2 flex w-fit min-w-36 flex-col gap-[0.35rem] border border-black rounded bg-white px-4 py-[0.7rem]">
                                        <span>Participants</span>
                                        <strong className="text-[1.25rem]">{tournament.enrolled.length} / {tournament.capacity}</strong>
                                    </div>
                                        
                                    {tournament.cancelled && (
                                        <p className="m-0 p-8 text-center leading-[1.5] text-red-500">
                                            Torneo cancelado: no se completó el cupo de participantes.
                                        </p>
                                    )}

                                    {inscriptionError && (
                                        <p className="text-sm text-red-700" role="alert">{inscriptionError}</p>
                                    )}
                                    <div className="mt-auto flex items-center justify-between gap-2 pt-4">
                                        <div className="flex gap-2">
                                            {!inscrit && (
                                                <button
                                                    onClick={handleInscrit}
                                                    type="button"
                                                    className="cursor-pointer rounded-sm bg-[#0059E4] p-2 text-sm md:text-lg font-semibold text-gray-200 [&:hover:not(:disabled)]:bg-lime-600 [&:hover:not(:disabled)]:text-neutral-800 disabled:cursor-not-allowed disabled:opacity-40"
                                                    disabled={loadingInscrit || !tournament.registrationOpen || tournament.status === 'FULL' || tournament.cancelled || tournament.enrolled.length >= tournament.capacity}
                                                >
                                                    Inscribirse
                                                </button>
                                            )} 
                                            {inscrit && (
                                                <button
                                                    onClick={handleUnsubscribe}
                                                    type="button"
                                                    className="cursor-pointer rounded-sm bg-red-600 p-2 text-sm md:text-lg font-semibold text-gray-200 hover:bg-red-800 disabled:cursor-not-allowed disabled:opacity-40"
                                                    disabled={loadingInscrit || (!tournament.registrationOpen && tournament.status !== 'FULL') || tournament.cancelled}
                                                >
                                                    Desuscribirse
                                                </button>
                                            )}
                                        </div>

                                        {isAdmin && (
                                        <div className="flex gap-2">
                                            <button
                                                type="button"
                                                onClick={handleBorrar}
                                                className="cursor-pointer rounded-sm bg-red-600 p-2 text-sm md:text-lg font-semibold text-gray-200 hover:bg-red-800"
                                            >
                                                Borrar
                                            </button>
                                            {editingTournament ? (
                                                <>
                                                    <button
                                                        type="button"
                                                        onClick={handleSaveEdition}
                                                        className="cursor-pointer rounded-sm bg-[#0059E4] p-2 text-sm md:text-lg font-semibold text-gray-200 hover:bg-lime-600 hover:text-neutral-800"
                                                    >
                                                        Guardar
                                                    </button>
                                                    <button
                                                        type="button"
                                                        onClick={() => setEditingTournament(false)}
                                                        className="cursor-pointer rounded-sm bg-neutral-600 p-2 text-sm md:text-lg font-semibold text-gray-200 hover:bg-neutral-500"
                                                    >
                                                        Cancelar
                                                    </button>
                                                </>
                                            ) : (
                                                <button
                                                    type="button"
                                                    onClick={loadTournamentConfig}
                                                    className="cursor-pointer rounded-sm bg-[#0059E4] p-2 text-sm md:text-lg font-semibold text-gray-200 hover:bg-lime-600 hover:text-neutral-800"
                                                >
                                                    Editar
                                                </button>
                                            )}
                                        </div>
                                        )}
                                    </div>
                                </div>

                                <section className="tournament-bracket-panel flex min-w-0 flex-col p-4 min-[761px]:p-5" aria-label="Cuadro de eliminatorias">
                                    <h2 className="mb-3 font-bold text-[#0059E4] [font-size:1rem]">
                                        Cuadro de eliminatorias
                                    </h2>
                                    {usernamesError && (
                                        <p className="mb-3 text-sm text-red-700" role="alert">
                                            {usernamesError}
                                        </p>
                                    )}
                                    <TournamentBracket tournament={tournament} usernames={usernames} />
                                </section>
                            </section>

                            <section className="ranking-panel m-3 border border-black rounded bg-white p-3 min-[761px]:m-4 min-[761px]:p-4">
                                <div className="ranking-header mb-3 flex items-center justify-between gap-4">
                                    <h2 className="m-0 font-bold text-[#0059E4] [font-size:1rem]">
                                        Ranking
                                    </h2>
                                    {isAdmin && canEdit && (
                                        <button
                                            type="button"
                                            className="cursor-pointer rounded-sm bg-[#0059E4] p-2 text-sm md:text-lg font-semibold text-gray-200 [&:hover:not(:disabled)]:bg-lime-600 [&:hover:not(:disabled)]:text-neutral-800 disabled:opacity-60"
                                            disabled={saving}
                                            onClick={editing ? handleSave : startEditing}
                                        >
                                            {saving ? 'Guardando…' : editing ? 'Guardar puntos' : 'Editar puntos'}
                                        </button>
                                    )}
                                </div>
                                
                                <div className="w-full overflow-x-auto">
                                    <table className="w-full border-collapse text-left">
                                        <tbody>
                                            {rankingRows.map((entry) => (
                                                <tr key={entry.id}>
                                                    <td className="w-[1%] whitespace-nowrap border-b border-black px-3 py-[0.6rem] text-center font-semibold">
                                                        {hasBracket ? entry.rank : '-'}
                                                    </td>
                                                    <td className="border-b border-black px-3 py-[0.6rem]">{usernames[Number(entry.id)] ?? entry.id}</td>
                                                    <td className="w-[1%] whitespace-nowrap border-b border-black px-3 py-[0.6rem]">
                                                      {editing && isAdmin && canEdit && activeParticipantIds.has(entry.id) ? (
                                                            <>
                                                                <input
                                                                    type="number"
                                                                    min="0"
                                                                    className="w-24 border border-black rounded bg-white px-[0.4rem] py-1 text-black [font:inherit]"
                                                                    value={drafts[entry.id] ?? (entry.pointsRound === tournament.openRound ? String(entry.points) : '')}
                                                                    placeholder="Puntos"
                                                                    disabled={saving}
                                                                    onChange={(event) =>
                                                                        setDrafts((prev) => ({
                                                                            ...prev,
                                                                            [entry.id]: event.target.value,
                                                                        }))
                                                                    }
                                                                />
                                                                {rowErrors[entry.id] && (
                                                                    <div className="mt-1 whitespace-normal text-[0.8rem] text-red-500">
                                                                        {rowErrors[entry.id]}
                                                                    </div>
                                                                )}
                                                            </>
                                                        ) : (
                                                            entry.pointsEntered ? entry.points : 'Puntos'
                                                        )}
                                                    </td>
                                                </tr>
                                            ))}
                                        </tbody>
                                    </table>
                                </div>
                                {isAdmin && canEdit && !editing && (
                                    <div className="mt-4 flex justify-center">
                                        <button
                                            type="button"
                                            className="cursor-pointer rounded-sm bg-[#0059E4] p-2 text-sm md:text-lg font-semibold text-gray-200 [&:hover:not(:disabled)]:bg-lime-600 [&:hover:not(:disabled)]:text-neutral-800 disabled:opacity-60"
                                            disabled={closing}
                                            onClick={handleCloseRound}
                                        >
                                            {closing ? 'Cerrando…' : `Cerrar fase (ronda ${tournament.openRound})`}
                                        </button>
                                    </div>
                                )}
                            </section>
                        </>
                    )}
                </div>
            </main>
            <Footer />
        </div>
    );
}