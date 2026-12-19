import { useState, useEffect, useCallback } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from "react-i18next";
import Header from "../components/Header.tsx";
import Footer from "../components/Footer";
import NewTournament from "../components/NewTournament.tsx";
import { useWebSocket, useSubscription } from '../hooks/useWebSocket';
import type { Tournament, TournamentEvent } from '../types/tournament';

function FriendsPage(){
    const { t } = useTranslation();

    return (
        <div className="bg-[url(../../public/xp.jpeg)] bg-cover flex flex-col h-dvh overflow-hidden">

            <Header />

            <div className="p-4 flex flex-1 min-h-0 items-center justify-center font-mono">

                <div className="p-2 m-2 w-full max-w-5xl max-h-full flex flex-col border border-[#0059E4] border-4 rounded-lg bg-[#AFCEFA]">

                    {/* TITLE */}
                    <div className="m-2 shrink-0 text-center text-[#0059E4] text-2xl md:text-4xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('common.friends')}
                    </div>

                </div>

            </div>

            <Footer />

        </div>
    );
}

export default FriendsPage;