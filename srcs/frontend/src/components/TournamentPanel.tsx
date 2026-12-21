import React, { useState, useEffect } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from "react-i18next";
import type { MyTournaments } from "../types/myTournaments.ts"
import { TfiLayoutLineSolid } from "react-icons/tfi";

function TournamentPanel(){
    const { t, i18n } = useTranslation();
    const { token, logout } = useAuth();
    const [tournaments, setTournaments] = useState<MyTournaments[]>([]);
    const [errorMessage, setErrorMessage] = useState<string>('');
    const [isLoading, setIsLoading] = useState<boolean>(true);

    useEffect(() => {
        async function loadTournaments() {
            try {
                if (token) {
                    const response = await fetch('/tournament/inscription/get-mine', {
                        method: 'GET',
                        headers: {
                            'Authorization': `Bearer ${token}`,
                        },
                    });
                    if (!response.ok) {
                        setIsLoading(false);
                        //const errorData = await response.json();
                        if (response.status == 401){
                            //throw new Error(errorData.message);
                            throw new Error('Unathorized, token invalid or expired.');
                            logout();
                            return;
                        }
                        else{
                            //throw new Error(errorData.message);
                            throw new Error('Loading error');
                        }
                    }
                    const data: MyTournaments[] = await response.json();
                    setTournaments(data);
                }
                else {
                    setIsLoading(false);
                    throw new Error('Unathorized');
                    logout();
                    return;
                }
            }
            catch (error) {
                setErrorMessage(error instanceof Error ? error.message : 'Connection error');
            }
            finally {
                setIsLoading(false);
            }
        }
        loadTournaments();
    }, [token, logout]);

    return (
        <div className="p-2 flex flex-1 flex-col items-center justify-center font-mono rounded-lg border-3 border-[#0059E4] bg-[#AFCEFA]/50">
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

            <ul className="w-full m-2 space-y-1 overflow-y-auto max-h-[50vh]">
                {tournaments.length === 0 ? (
                    <p className="m-2 text-sm text-[#0059E4] text-center">
                        {!isLoading && t('tournaments.blank')}
                    </p>
                ) : (
                    tournaments.map((tournament) => (
                        <li
                            key={tournament.id}
                            className="px-2 py-1 text-sm text-[#0059E4] hover:bg-white/40 rounded"
                        >
                            <span dir="auto" className="font-semibold">
                                {tournament.name} <TfiLayoutLineSolid className="m-2"/>
                            </span>
                            <span dir="auto" className="font-semibold">
                                {tournament.location} <TfiLayoutLineSolid className="m-2"/>
                            </span>
                            <span dir="ltr" className="text-xs ms-2 opacity-70">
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
