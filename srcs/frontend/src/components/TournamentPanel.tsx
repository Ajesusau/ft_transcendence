import { useState, useEffect } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from "react-i18next";
import type { Tournament } from "../types/tournament.ts"
import { TfiLayoutLineSolid } from "react-icons/tfi";

function TournamentPanel(){
    const { t, i18n } = useTranslation();
    const { token, logout } = useAuth();
    const [tournaments, setTournaments] = useState<Tournament[]>([]);
    const [errorMessage, setErrorMessage] = useState<string>('');
    const [isLoading, setIsLoading] = useState<boolean>(true);

    useEffect(() => {
        async function loadTournaments() {
            try {
                if (token) {
                    const response = await fetch('/tournament/inscription/me', {
                        method: 'GET',
                        headers: {
                            'Authorization': `Bearer ${token}`,
                        },
                    });
                    if (!response.ok) {
                        setIsLoading(false);
                        //const errorData = await response.json();
                        if (response.status == 401){
                            logout();
                            //throw new Error(errorData.message);
                            throw new Error(t('errors.sessionExpired'));
                        }
                        else{
                            //throw new Error(errorData.message);
                            throw new Error(t('errors.loadingError'));
                        }
                    }
                    const data: Tournament[] = await response.json();
                    setTournaments(data);
                }
                else {
                    setIsLoading(false);
                    logout();
                    return;
                }
            }
            catch (error) {
                setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                setIsLoading(false);
            }
        }
        loadTournaments();
    }, [token, logout, t]);

    return (
        <div className="p-2 min-w-0 flex flex-1 flex-col items-center justify-center font-mono rounded-lg border-3 border-[#0059E4] bg-[#AFCEFA]/50">
            <div className="m-2 items-center text-center text-[#0059E4] text-xl font-bold text-shadow-[#0059E4]/40 text-shadow-lg">
                {t('tournaments.registered')}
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

            <ul className="m-2 w-full min-w-0 space-y-1 overflow-y-auto max-h-[50vh]">
                {tournaments.length === 0 ? (
                    <p className="m-2 text-sm text-[#0059E4] text-center">
                        {!isLoading && t('tournaments.blank')}
                    </p>
                ) : (
                    tournaments.map((tournament) => (
                        <li
                            key={tournament.id}
                            className="px-2 py-1 flex w-full min-w-0 flex-wrap items-center text-sm text-[#0059E4] hover:bg-white/40 rounded"
                        >
                            <span className="min-w-0 max-w-full wrap-anywhere font-semibold">
                                · <bdi>{tournament.name}</bdi>
                            </span>
                            <TfiLayoutLineSolid className="m-2 shrink-0"/>
                            <span className="min-w-0 max-w-full wrap-anywhere font-semibold">
                                <bdi>{tournament.location}</bdi>
                            </span>
                            <TfiLayoutLineSolid className="m-2 shrink-0"/>
                            <span className="text-xs ms-2 opacity-70 shrink-0">
                                {new Date(tournament.initEventTime).toLocaleDateString(i18n.language)}
                            </span>
                        </li>
                    ))
                )}
            </ul>

        </div>
    );
}

export default TournamentPanel;
