import { useState, useEffect, useCallback } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useNavigate } from "react-router-dom";
import { useTranslation } from "react-i18next";
import Header from "../components/Header.tsx";
import Footer from "../components/Footer";
import NewTournament from "../components/NewTournament.tsx";
import { useWebSocket, useSubscription } from '../hooks/useWebSocket';
import type { Tournament } from '../types/tournament';
import type { TournamentEvent } from '../types/tournamentEvent';

function TournamentPanel(){
    const { t, i18n } = useTranslation();
    const { token, logout, isAdmin } = useAuth();
    const navigate = useNavigate();
	const client = useWebSocket();
    const [tournaments, setTournaments] = useState<Tournament[]>([]);
    const [errorMessage, setErrorMessage] = useState<string>('');
    const [isLoading, setIsLoading] = useState<boolean>(true);
    const [NewTourOpen, setNewTourOpen] = useState(false);

    const loadTournaments = useCallback(async () => {
        setIsLoading(true);
        setErrorMessage('');
        try {
            if (token) {
                const response = await fetch('/tournament/inscription/list', {
                    method: 'GET',
                    headers: {
                        'Authorization': `Bearer ${token}`,
                    },
                });
                if (!response.ok) {
                    setIsLoading(false);
                    //const errorData = await response.json();
                    if (response.status == 401) {
                        logout();
                        //throw new Error(errorData.message);
                        throw new Error(t('errors.sessionExpired'));
                    }
                    throw new Error(t('errors.loadingError'));
                }
                const data: Tournament[] = await response.json();
                setTournaments(data);
            }
            else {
                setIsLoading(false);
                logout();
                throw new Error(t('errors.unauthorized'));
            }
        }
        catch (error) {
            setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    }, [token, logout, t]);

	useSubscription<TournamentEvent>('/topic/tournaments', ({type, tournament}) => {
		setTournaments((prev) => {
			if (type === 'DELETE')
				return prev.filter((item) => item.id !== tournament.id);
			if(prev.some((item) => item.id === tournament.id))
				return prev.map((item) => (item.id === tournament.id ? tournament : item));
			return [...prev, tournament];
		})
	});

    useEffect(() => {
        loadTournaments();
    }, [loadTournaments, client]);

    return (
        <div className="bg-[url(/xp.jpeg)] bg-cover flex flex-col h-dvh overflow-hidden">

            <Header />

            <div className="p-4 flex flex-1 min-h-0 items-center justify-center font-mono">

                <div className="p-2 m-2 w-full max-w-5xl max-h-full flex flex-col border-4 border-[#0059E4] rounded-lg bg-[#AFCEFA]">

                    {/* TITLE */}
                    <div className="m-2 shrink-0 text-center text-[#0059E4] text-2xl md:text-4xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('common.tournaments')}
                    </div>

                    {/* LIST */}
                    <div className="m-4 flex-1 min-h-0 overflow-auto border border-black rounded bg-white">
                        <table className="w-full border-collapse text-start text-black">
                            <thead className="w-full sticky top-0 bg-lime-600/50 text-center text-sm md:text-lg text-neutral-800 text-bold border-b border-black">
                                <tr>
                                    <th className="p-2 border-e border-black">
                                        {t('common.name')}
                                    </th>
                                    <th className="p-2 border-e border-black">
                                        {t('tournaments.location')}
                                    </th>
                                    <th className="p-2 border-e border-black">
                                        {t('tournaments.inscription-end')}
                                    </th>
                                    <th className="p-2 border-e border-black">
                                        {t('tournaments.date')}
                                    </th>
                                    <th className="p-2">
                                        {t('tournaments.players')}
                                    </th>
                                </tr>
                            </thead>
                            <tbody className="text-sm">
                            {tournaments.length === 0 ? (
                                <tr>
                                    <td
                                        colSpan={5}
                                        className="px-2 py-6 text-center text-xs md:text-sm opacity-75"
                                    >
                                        {!isLoading && t('tournaments.blank')}
                                    </td>
                                </tr>
                            ) : (
                                tournaments.map((tournament) => (
                                    <tr
                                        key={tournament.id}
                                        className="border-t border-black hover:bg-white/40"
                                    >
                                        <td className="max-w-xs px-2 py-1 text-center text-xs md:text-lg font-semibold border-e border-black wrap-anywhere">

                                            <button
                                                type="button"
                                                dir="auto"
                                                onClick={() => navigate(`/tournament-ranking/${tournament.id}`)}
                                                className="max-w-full wrap-anywhere hover:text-lime-600">
                                                {tournament.name}
                                            </button>

                                        </td>
                                        <td dir="auto" className="max-w-xs px-2 py-1 text-center text-xs md:text-lg border-e border-black wrap-anywhere">
                                            {tournament.location}
                                        </td>
                                        <td className="px-2 py-1 text-center text-xs md:text-lg border-e border-black">
                                            {new Date(tournament.inscriptionEventTime).toLocaleDateString(i18n.language)}
                                        </td>
                                        <td className="px-2 py-1 text-center text-xs md:text-lg border-e border-black">
                                            {new Date(tournament.initEventTime).toLocaleDateString(i18n.language)}
                                        </td>
                                        <td dir="ltr" className="px-2 py-1 text-center text-xs md:text-lg">
                                            {tournament.capacity} / {tournament.maxCapacity}
                                        </td>
                                    </tr>
                                ))
                            )}
                            </tbody>
                        </table>
                    </div>

                    {isLoading &&
                        <p className="m-2 text-sm text-[#0059E4] text-center">
                            {t('common.loading')}
                        </p>
                    }

                    {errorMessage && (
                        <p className="m-2 text-sm text-red-500 text-center">
                            {errorMessage}
                        </p>
                    )}

                    {/* BUTTON */}
                    {isAdmin && (
                        <div className="m-2 flex items-center justify-center">
                            <button
                                type="button"
                                onClick={() => setNewTourOpen(true)}
                                className="p-2 rounded-sm bg-[#0059E4] text-sm md:text-lg font-semibold text-gray-200 hover:bg-lime-600 hover:text-neutral-800">
                                {t('tournaments.new')}
                            </button>
                        </div>
                    )}

                </div>

            </div>

            {/* NEW TOURNAMENT WINDOW */}
            {isAdmin && (
                <NewTournament
                    isOpen={NewTourOpen}
                    onClose={() => setNewTourOpen(false)}
                    onSuccess={() => {
                        setNewTourOpen(false);
                        loadTournaments();
                    }}
                />
            )}

            <Footer />

        </div>
    );
}

export default TournamentPanel;
