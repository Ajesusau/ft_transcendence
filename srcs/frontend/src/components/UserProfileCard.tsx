import { useEffect, useState } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import type { Friend } from '../types/friend';
import { usePresence } from '../hooks/usePresence';
import type { PresenceStatus } from '../types/presence';
import type {Tournament} from "../types/tournament.ts";

const STATUS_COLOR: Record<PresenceStatus, string> = {
    ONLINE: 'bg-green-500',
    AFK: 'bg-yellow-400',
    OFFLINE: 'bg-gray-400',
};

const STATUS_LABEL: Record<PresenceStatus, string> = {
    ONLINE: 'presence.online',
    AFK: 'presence.afk',
    OFFLINE: 'presence.offline',
};

type UserProfileProps = {
    profile: Friend | null;
    onClose: () => void;
};

const BASE_AVATAR = '/user_image.jpeg';

function UserProfileCard({ profile, onClose }: UserProfileProps) {
    const { t } = useTranslation();
    const { token, logout } = useAuth();
    const navigate = useNavigate();
    const [isLoading, setIsLoading] = useState<boolean>(true);
    const [tournaments, setTournaments] = useState<Tournament[]>([]);
    const [errorMessage, setErrorMessage] = useState<string>('');
    const presence = usePresence(profile ? [profile.userId] : []);

    useEffect(() => {
        if (!profile) return;

        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === 'Escape') onClose();
        }

        document.addEventListener('keydown', handleKeyDown);
        return () => document.removeEventListener('keydown', handleKeyDown);
    }, [profile, onClose]);

    useEffect(() => {
        async function loadTournaments() {
            if(!token){
                setTournaments([]);
                setIsLoading(false);
                logout();
                return;
            }
            if(!profile){
                setTournaments([]);
                setIsLoading(false);
                return;
            }
            const userId = profile?.userId;
            setIsLoading(true);
            setErrorMessage('');
            try {
                const response = await fetch(`/tournament/inscription/${userId}/tournaments`, {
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
            catch (error) {
                setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                setIsLoading(false);
            }
        }
        loadTournaments();
    }, [token, logout, profile, t]);

    if (!profile) return null;

    const status: PresenceStatus = presence[profile.userId]?.status ?? 'OFFLINE';

    return (
        <div
            className="fixed inset-0 z-9999 flex items-center justify-center bg-black/60 p-4 font-mono"
            onClick={onClose}
        >
            <section
                role="dialog"
                aria-modal="true"
                aria-labelledby="user-profile-title"
                className="relative w-full max-w-lg rounded-xl border-2 border-[#0059E4] bg-[#AFCEFA]/90 p-6 text-neutral-800 shadow-2xl shadow-black/60"
                onClick={event => event.stopPropagation()}
            >
                <button
                    type="button"
                    onClick={onClose}
                    className="absolute end-3 top-2 cursor-pointer text-xl hover:text-white"
                >
                    ✕
                </button>

                <div className="flex flex-col items-center text-center">

                    <div className="mb-3 relative shrink-0">
                        <img
                            src={profile.avatarUrl || BASE_AVATAR}
                            alt=''
                            className=" h-24 w-24 rounded-full border-2 border-[#0059E4] object-cover"
                        />
                        <span
                            className={`absolute bottom-0 end-0 h-4 w-4 rounded-full border-2 border-white ${STATUS_COLOR[status]}`}
                            title={t(STATUS_LABEL[status])}
                            aria-label={t(STATUS_LABEL[status])}
                        />
                    </div>

                    <h2 dir="auto" className="m-2 max-w-full wrap-anywhere text-xl font-bold text-[#0059E4]">
                        {profile.name}
                    </h2>
                    <p dir="ltr" className="max-w-full break-all text-sm text-slate-700">
                        @{profile.username}
                    </p>
                    <button
                        type="button"
                        onClick={() => {
                            onClose();
                            navigate(`/chat/${encodeURIComponent(profile.username)}`);
                        }}
                        className="m-4 px-4 py-2 shrink-0 rounded border border-lime-700 bg-lime-600/50  text-sm font-semibold text-neutral-200 hover:bg-lime-600 hover:text-black hover:border-black cursor-pointer"
                    >
                        {t('common.chat')}
                    </button>
                    <h2 className="m-2 text-xl font-bold text-[#0059E4]">
                        {t('common.tournaments')}
                    </h2>
                    <p className="text-sm text-slate-700">
                        {t('friends.userProfile.tournaments')}
                    </p>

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
                                    className="px-2 py-1 text-sm text-[#0059E4] hover:bg-white/40 rounded wrap-anywhere"
                                >
                                    <span className="font-semibold">
                                        · <bdi>{tournament.name}</bdi>
                                    </span>
                                </li>
                            ))
                        )}
                    </ul>
                </div>
            </section>
        </div>
    );
}

export default UserProfileCard;
