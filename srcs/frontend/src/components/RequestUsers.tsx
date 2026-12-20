import { useState, useEffect, useCallback } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from 'react-i18next';
import type { UserId, UserProfile } from "../types/user.ts";

const BASE_AVATAR = '/user_image.jpeg';

type RequestUsersProps = {
    refreshVersion: number;
    onFriendshipChanged: () => void;
};

export default function RequestUsers({ refreshVersion, onFriendshipChanged }: RequestUsersProps) {
    const {t} = useTranslation();
    const {token, logout} = useAuth();
    const [isLoading, setIsLoading] = useState(true);
    const [isAccepting, setIsAccepting] = useState(false);
    const [isDeclining, setIsDeclining] = useState(false);
    const [errorMessage, setErrorMessage] = useState('');
    const [acceptErrorMessage, setAcceptErrorMessage] = useState('');
    const [declineErrorMessage, setDeclineErrorMessage] = useState('');
    const [requests, setRequests] = useState<UserProfile[]>([]);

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

    const loadRequests = useCallback(async () => {
        if (!token) {
            setIsLoading(false);
            return;
        }

        setIsLoading(true);
        setErrorMessage('');

        if (token) {
            try {
                const response = await fetch('/social/friends/requests', {
                    headers: {
                        Authorization: `Bearer ${token}`
                    },
                });
                if (!response.ok) {
                    throw new Error('No se pudieron cargar las solicitudes');
                }
                const ids: UserId[] = await response.json();
                if (ids.length === 0) {
                    setRequests([]);
                    return;
                }
                const profilesResponse = await fetch('/user/batch', {
                    method: 'POST',
                    headers: {
                        Authorization: `Bearer ${token}`,
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify(ids.map(request => request.userId)),
                });
                if (!profilesResponse.ok) {
                    throw new Error('No se pudieron cargar los perfiles');
                }
                const profiles: UserProfile[] = await profilesResponse.json();
                const requestsIds = await Promise.all(profiles.map(async profile => {
                    let avatarUrl = BASE_AVATAR;
                    if (profile.avatarUrl) {
                        try {
                            avatarUrl = await convertImage(profile.avatarUrl);
                        } catch {
                            avatarUrl = BASE_AVATAR;
                        }
                    }
                    return {
                        id: profile.id,
                        name: profile.name,
                        username: profile.username,
                        avatarUrl,
                    };
                }));
                setRequests(requestsIds);
            }
            catch (error) {
                setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                setIsLoading(false);
            }
        }
        else {
            setIsLoading(false);
            logout();
            throw new Error('Unathorized');
        }
    }, [token, logout, t, convertImage]);

    useEffect(() => {
        loadRequests();
    }, [loadRequests, refreshVersion]);

    async function acceptRequest(userId: number) {
        setIsAccepting(true);
        setAcceptErrorMessage('');

        if (token) {
            try {
                const response = await fetch(`/social/friends/accept/${userId}`, {
                    method: 'POST',
                    headers: {
                        Authorization: `Bearer ${token}`
                    },
                });
                if (!response.ok) {
                    throw new Error(t('friends.errors.sendError'));
                }
                setRequests(current => current.filter(request => request.id !== userId));
                onFriendshipChanged();
            }
            catch (error) {
                setAcceptErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                setIsAccepting(false);
            }
        }
        else {
            setIsAccepting(false);
            logout();
            throw new Error('Unathorized');
        }
    }

    async function declineRequest(userId: number) {
        setIsDeclining(true);
        setDeclineErrorMessage('');

        if (token) {
            try {
                const response = await fetch(`/social/friends/reject/${userId}`, {
                    method: 'POST',
                    headers: {
                        Authorization: `Bearer ${token}`
                    },
                });
                if (!response.ok) {
                    throw new Error(t('friends.errors.sendError'));
                }
                setRequests(current => current.filter(request => request.id !== userId));
                onFriendshipChanged();
            }
            catch (error) {
                setDeclineErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                setIsDeclining(false);
            }
        }
        else {
            setIsDeclining(false);
            logout();
            throw new Error('Unathorized');
        }
    }

    return (
        <div className="p-3 min-h-0 overflow-y-auto rounded-lg border-2 border-[#0059E4] bg-white/70">

            <h2 className="m-2 text-center font-bold text-[#0059E4]">
                {t('friends.yourRequests')}
            </h2>

            {isLoading &&
                <p className="m-2 text-center text-[#0059E4]">{t('common.loading')}</p>
            }

            {errorMessage &&
                <p role="alert" className="mt-2 text-center text-red-700">{errorMessage}</p>
            }

            {acceptErrorMessage &&
                <p role="alert" className="mt-2 text-center text-red-700">{acceptErrorMessage}</p>
            }

            {declineErrorMessage &&
                <p role="alert" className="mt-2 text-center text-red-700">{declineErrorMessage}</p>
            }

            {!isLoading && !errorMessage && requests.length === 0 ? (
                    <p className="text-center text-[#0059E4]">
                        {t('friends.noRequests')}
                    </p>
            ) : (

                <ul className="m-2 max-h-64 space-y-2 overflow-y-auto">
                    {requests.map(user => {
                        return (
                            <li key={user.id} className="flex items-center gap-4 rounded border border-[#0059E4]/50 bg-white p-2">

                                <img
                                    src={user.avatarUrl}
                                    alt=''
                                    className="h-10 w-10 shrink-0 rounded-full object-cover"
                                />

                                <div className="min-w-0 flex-1">
                                    <p className="truncate font-bold text-[#0059E4]">
                                        {user.name}
                                    </p>
                                    <p className="truncate text-sm text-slate-700">
                                        @{user.username}
                                    </p>
                                </div>

                                <button
                                    type="button"
                                    onClick={() => acceptRequest(user.id)}
                                    disabled={isAccepting}
                                    className="shrink-0 rounded border border-[#0059E4] px-2 py-1 text-sm text-[#0059E4] hover:bg-blue-50 disabled:opacity-50"
                                >
                                    {isAccepting ? t('common.loading') : t('friends.accept')}
                                </button>

                                <button
                                    type="button"
                                    onClick={() => declineRequest(user.id)}
                                    disabled={isDeclining}
                                    className="shrink-0 rounded border border-[#0059E4] px-2 py-1 text-sm text-[#0059E4] hover:bg-blue-50 disabled:opacity-50"
                                >
                                    {isDeclining ? t('common.loading') : t('friends.decline')}
                                </button>

                            </li>
                        );
                    })}
                </ul>
            )}
        </div>
    )
}