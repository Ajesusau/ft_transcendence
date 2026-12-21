import { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from 'react-i18next';
import UserProfileCard from "./UserProfileCard.tsx";
import type { Friend, FriendId } from "../types/friend.ts";
import type { UserProfile } from "../types/user.ts";
import { usePresence } from '../hooks/usePresence';
import type { PresenceStatus } from '../types/presence';

const BASE_AVATAR = '/user_image.jpeg';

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

type FriendsListProps = {
    refreshVersion: number;
    friendsLoaded: (ids: number[]) => void;
};

export default function FriendsList({ refreshVersion, friendsLoaded }: FriendsListProps) {
    const { t } = useTranslation();
    const navigate = useNavigate();
    const { token, logout } = useAuth();
    const [friends, setFriends] = useState<Friend[]>([]);
    const [selectedProfile, setSelectedProfile] = useState<Friend | null>(null);
    const [isLoading, setIsLoading] = useState(true);
    const [isRemoving, setIsRemoving] = useState(false);
    const [errorMessage, setErrorMessage] = useState('');
    const [removeErrorMessage, setRemoveErrorMessage] = useState('');
	const presence = usePresence(friends.map(friend => friend.userId));

    const convertImage = useCallback(async (imageUrl: string): Promise<string> => {
        if (!token) throw new Error('No hay sesión activa');
        const path = imageUrl.startsWith('/') ? imageUrl : `/${imageUrl}`;
        const response = await fetch(path, {
            headers: {
                'Authorization': `Bearer ${token}`,
            },
        })
        if (!response.ok) {
            throw new Error('Failed to load avatar');
        }
        return URL.createObjectURL(await response.blob());
    }, [token]);

    const loadFriends = useCallback(async () => {
        setIsLoading(true);
        setErrorMessage('');

        try {
            if (token) {
                const response = await fetch('/social/friends/list', {
                    method: 'GET',
                    headers: {
                        'Authorization': `Bearer ${token}`,
                    },
                });
                if (!response.ok) {
                    setIsLoading(false);
                    //const errorData = await response.json();
                    if (response.status === 401) {
                        logout();
                        //throw new Error(errorData.message);
                        throw new Error('Unathorized, token invalid or expired.');
                    }
                    throw new Error(t('friends.errors.loadError'));
                }
                const ids: FriendId[] = await response.json();
                if (ids.length === 0) {
                    setFriends([]);
                    friendsLoaded([]);
                    return;
                }
                const friendProfile = await fetch('/user/batch', {
                    method: 'POST',
                    headers: {
                        Authorization: `Bearer ${token}`,
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify(ids.map(friend => friend.userId)),
                });
                if (!friendProfile.ok) {
                    throw new Error('/user/batch no devolvió una lista de perfiles');
                }
                const profiles: UserProfile[] = await friendProfile.json();
                if (!Array.isArray(profiles)) {
                    throw new Error('/user/batch no devolvió una lista de perfiles');
                }
                const friendsWithAvatars = await Promise.all(
                    profiles.map(async ({ id, name, username, avatarUrl }) => {
                        let image = BASE_AVATAR;
                        if (avatarUrl) {
                            try {
                                image = await convertImage(avatarUrl);
                            }
                            catch {
                                image = BASE_AVATAR;
                            }
                        }
                        return { userId: id, name, username, avatarUrl: image };
                    }),
                );
                setFriends(friendsWithAvatars);
                friendsLoaded(friendsWithAvatars.map(friend => friend.userId));
            }
            else {
                setIsLoading(false);
                logout();
                throw new Error('Unathorized');
            }
        }
        catch (error) {
            setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    }, [token, logout, t, convertImage, friendsLoaded ]);

    useEffect(() => {
        loadFriends();
    }, [loadFriends, refreshVersion]);

    async function removeFriend(friendId: number) {
        if (!token) return;
        setIsRemoving(true);
        setRemoveErrorMessage('');

        try {
            const response = await fetch(`/social/friends/${friendId}`, {
                method: 'DELETE',
                headers: {
                    Authorization: `Bearer ${token}`
                },
            });
            if (!response.ok) {
                throw new Error(t('friends.errors.removeError'));
            }
            const remainingFriends = friends.filter(friend => friend.userId !== friendId);
            setFriends(remainingFriends);
            friendsLoaded(remainingFriends.map(friend => friend.userId));
        }
        catch (error) {
            setRemoveErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsRemoving(false);
        }
    }

    return (
        <div className="p-3 min-h-0 overflow-y-auto rounded-lg border-2 border-[#0059E4] bg-white/70">

            <h2 className="m-2 text-center font-bold text-[#0059E4]">
                {t('friends.yourFriends')}
            </h2>

            {isLoading &&
                <p className="text-center text-[#0059E4]">
                    {t('common.loading')}
                </p>
            }

            {errorMessage &&
                <p role="alert" className="m-2 text-center text-red-700">
                    {errorMessage}
                </p>
            }

            {removeErrorMessage &&
                <p role="alert" className="mb-3 text-center text-red-700">
                    {removeErrorMessage}
                </p>
            }

            {!isLoading && !errorMessage && friends.length === 0 ? (
                <p className="text-center text-[#0059E4]">
                    {t('friends.noFriends')}
                </p>
            ) : (

                <ul className="grid grid-cols-1 gap-3">

                    {friends.map(friend => {
						const status: PresenceStatus = presence[friend.userId]?.status ?? 'OFFLINE';
						return(
                            <li
                                key={friend.userId}
                                className="flex flex-col md:flex-row items-center gap-3 rounded-lg border-2 border-[#0059E4] bg-white/80 p-3">

                                <button
                                    type="button"
                                    onClick={() => setSelectedProfile(friend)}
                                    className="relative shrink-0 cursor-pointer rounded-full object-cover focus:outline-2 focus:outline-offset-2 focus:outline-[#0059E4]"
                                >
                                    <img
                                        src={friend.avatarUrl}
                                        alt=""
                                        className="h-14 w-14 rounded-full border-2 border-[#0059E4] object-cover"
                                    />
                                    <span
                                        className={`absolute bottom-0 right-0 h-4 w-4 rounded-full border-2 border-white ${STATUS_COLOR[status]}`}
                                        title={t(STATUS_LABEL[status])}
                                        aria-label={t(STATUS_LABEL[status])}
                                    />
                                </button>

                                <div className="min-w-0 flex-1 text-center md:text-start">
                                    <p dir="auto" className="truncate font-bold text-[#0059E4]">
                                        {friend.name}
                                    </p>
                                    <p dir="auto" className="truncate text-sm text-slate-700">
                                        @{friend.username}
                                    </p>
                                    <p className="truncate text-xs text-slate-600">
                                        {t(STATUS_LABEL[status])}
                                    </p>
                                </div>

                                <div className="flex shrink-0 items-center gap-2">
                                    <button
                                        type="button"
                                        onClick={() => removeFriend(friend.userId)}
                                        disabled={isRemoving}
                                        className="shrink-0 rounded border border-red-600 px-2 py-1 text-sm text-red-700 hover:bg-red-100 disabled:opacity-50"
                                    >
                                        {isRemoving ? t('common.loading') : t('friends.remove')}
                                    </button>
                                </div>

                            </li>
						);
                    })}
                </ul>
            )}

            <UserProfileCard
                profile={selectedProfile}
                onClose={() => setSelectedProfile(null)}
            />

        </div>
    )
}