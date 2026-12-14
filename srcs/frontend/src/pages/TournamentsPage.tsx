import { useState, useEffect } from 'react';
//import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from "react-i18next";
import Header from "../components/Header.tsx";
import Footer from "../components/Footer";

type Tournament = {
    id: number;
    name: string;
    description: string;
    inscriptionEventTime: string;
    initEventTime: string;
    capacity: number;
    maxCapacity: number;
};

function TournamentPanel(){
    const { t } = useTranslation();
    const { token, logout } = useAuth();
    const [tournaments, setTournaments] = useState<Tournament[]>([]);
    const [errorMessage, setErrorMessage] = useState<string>('');
    const [isLoading, setIsLoading] = useState<boolean>(true);

    useEffect(() => {
        async function loadTournaments() {
            try {
                if (token) {
                    const response = await fetch('/social/inscription/list', {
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
                    const data: Tournament[] = await response.json();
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
    }, [token]);

    return (
        <div className="bg-[url(../../public/xp.jpeg)] bg-cover flex flex-col min-h-screen">

            <Header />

            <div className="flex flex-1 items-center justify-center font-mono">

                <div className="p-2 m-2 w-full max-w-2xl items-center justify-center border border-[#0059E4] border-4 rounded-lg bg-[#AFCEFA] [zoom:0.9] [@media(min-height:950px)]:[zoom:1]">

                    {/* TITLE */}
                    <div className="m-2 items-center text-center text-[#0059E4] text-2xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('common.tournaments')}
                    </div>

                    {/* LIST */}
                    <div className="w-full overflow-y-auto max-h-[50vh] border border-black rounded bg-white">
                        <table className="w-full border-collapse text-left text-black">
                            <thead className="w-full sticky top-0 bg-lime-600/50 text-center text-sm text-neutral-800 text-semimbold border-b border-black">
                                <tr>
                                    <th className="p-2 border-r border-black">
                                        {t('common.name')}
                                    </th>
                                    <th className="p-2 border-r border-black">
                                        {t('tournaments.inscription-finish')}
                                    </th>
                                    <th className="p-2 border-r border-black">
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
                                        colSpan={4}
                                        className="px-2 py-6 text-center text-xs opacity-75"
                                    >
                                        {!isLoading && t('tournaments.blank')}
                                    </td>
                                </tr>
                            ) : (
                                tournaments.map((tournament) => (
                                    <tr
                                        key={tournament.id}
                                        className="border-t border-[#0059E4]/40 hover:bg-white/40"
                                    >
                                        <td className="px-2 py-1 font-semibold border-r border-[#0059E4]/40">
                                            {tournament.name}
                                        </td>
                                        <td className="px-2 py-1 text-xs border-r border-[#0059E4]/40">
                                            {tournament.inscriptionEventTime}
                                        </td>
                                        <td className="px-2 py-1 text-xs border-r border-[#0059E4]/40">
                                            {tournament.initEventTime}
                                        </td>
                                        <td className="px-2 py-1 text-xs">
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
                    <div className="m-2 flex items-center justify-center">
                        <button
                            type="submit"
                            className="p-2 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                            {t('tournaments.create')}
                        </button>
                    </div>

                </div>

            </div>

            <Footer />

        </div>
    );
}

export default TournamentPanel;