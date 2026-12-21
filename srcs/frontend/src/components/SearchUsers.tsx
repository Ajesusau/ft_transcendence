import { useState, useEffect, useCallback } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from 'react-i18next';
import type { UserProfile } from "../types/user.ts";

const BASE_AVATAR = '/user_image.jpeg';

type SearchUsersProps = {
    friendIds: ReadonlySet<number>;
    refreshVersion: number;
    onFriendshipChanged: () => void;
};

export default function SearchUsers({ friendIds, refreshVersion, onFriendshipChanged }: SearchUsersProps) {
    const { t } = useTranslation();
    const { token, logout } = useAuth();
    const [isLoading, setIsLoading] = useState(true);
    //const [isAdding, setIsAdding] = useState(false);
    //const [isRemoving, setIsRemoving] = useState(false);
    const [pendindUsersIds, setPendindUsersIds] = useState<Set<number>>(() => new Set());
    const [errorMessage, setErrorMessage] = useState('');
    const [addErrorMessage, setAddErrorMessage] = useState('');
    const [removeErrorMessage, setRemoveErrorMessage] = useState('');
    const [searchResults, setSearchResults] = useState<UserProfile[]>([]);
    const [searchUsername, setSearchUsername] = useState('');
    const [addFriends, setAddFriends] = useState<Set<number>>(() => new Set());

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

    useEffect(() => {
        if (!token) {
            setIsLoading(false);
            setSearchResults([]);
            setErrorMessage('');
            return;
        }
        const query = searchUsername.trim();
        if (!query) {
            setIsLoading(false);
            setSearchResults([]);
            setErrorMessage('');
            return;
        }

        setIsLoading(true);
        setErrorMessage('');

        const timeoutId = window.setTimeout(async () => {
            try {
                const response = await fetch(`/user/search?username=${encodeURIComponent(query)}`, {
                    headers: { Authorization: `Bearer ${token}` },
                });
                if (!response.ok) {
                    throw new Error(t('friends.errors.searchError'));
                }
                const users: UserProfile[] = await response.json();
                const usersWithAvatars = await Promise.all(
                    users.map(async user => {
                        if (!user.avatarUrl) {
                            return { ...user, avatarUrl: BASE_AVATAR };
                        }
                        try {
                            return {
                                ...user,
                                avatarUrl: await convertImage(user.avatarUrl),
                            };
                        }
                        catch {
                            return { ...user, avatarUrl: BASE_AVATAR };
                        }
                    }),
                );
                setSearchResults(usersWithAvatars);
            }
            catch (error) {
                setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                setIsLoading(false);
            }
        }, 300);
        return () => {
            window.clearTimeout(timeoutId);
        };
    }, [searchUsername, token, t, convertImage]);

    useEffect(() => {
        if (!token) {
            setAddFriends(new Set());
            return;
        }

        async function loadSentRequests() {
            try {
                const response = await fetch('/social/friends/requests/send', {
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                });
                if (!response.ok) {
                    throw new Error(t('friends.errors.loadError'));
                }
                const requests: { userId: number }[] = await response.json();
                setAddFriends(new Set(requests.map(request => request.userId)));
            }
            catch (error) {
                setAddErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
        }
        loadSentRequests();
    }, [token, t, refreshVersion]);

    async function addFriend(userId: number) {
        if (!token) {
            logout();
            return;
        }

        setPendindUsersIds(prev => new Set(prev).add(userId));
        setAddErrorMessage('');

        try {
            const response = await fetch(`/social/friends/request/${userId}`, {
                method: 'POST',
                headers: {
                    Authorization: `Bearer ${token}`
                },
            });
            if (!response.ok) {
                throw new Error(t('friends.errors.sendError'));
            }
            setAddFriends(previous => new Set(previous).add(userId));
            onFriendshipChanged();
        }
        catch (error) {
            setAddErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setPendindUsersIds(prev => {
                const next = new Set(prev);
                next.delete(userId);
                return next;
            });
        }
    }

    async function removeRequest(userId: number) {
        if (!token) {
            logout();
            return;
        }

        setPendindUsersIds(prev => new Set(prev).add(userId));
        setRemoveErrorMessage('');

        try {
            const response = await fetch(`/social/friends/request/${userId}`, {
                method: 'DELETE',
                headers: {
                    Authorization: `Bearer ${token}`
                },
            });
            if (!response.ok) {
                throw new Error(t('friends.errors.sendError'));
            }
            setAddFriends(previous => {
            const next = new Set(previous);
                next.delete(userId);
                return next;
            });
            onFriendshipChanged();
        }
        catch (error) {
            setRemoveErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setPendindUsersIds(prev => {
                const next = new Set(prev);
                next.delete(userId);
                return next;
            });
        }
    }

    return (
        <div className="p-3 min-h-0 overflow-y-auto rounded-lg border-2 border-[#0059E4] bg-white/70">

            <label htmlFor="friend-search" className="m-2 block text-center font-bold text-[#0059E4]">
                {t('friends.searchUsers')}
            </label>

            <input
                id="friend-search"
                type="search"
                dir="auto"
                value={searchUsername}
                onChange={event => setSearchUsername(event.target.value)}
                placeholder={t('friends.searchPlaceholder')}
                className="p-2 w-full rounded border border-[#0059E4] bg-white outline-none focus:ring-2 focus:ring-[#0059E4]"
            />

            {isLoading &&
                <p className="m-2 text-center text-[#0059E4]">{t('common.loading')}</p>
            }

            {errorMessage &&
                <p role="alert" className="m-2 text-center text-red-700">{errorMessage}</p>
            }

            {searchUsername.trim() && !isLoading && !errorMessage && searchResults.length === 0 && (
                <p className="m-2 text-center text-[#0059E4]">{t('friends.noUsers')}</p>
            )}

            {addErrorMessage &&
                <p role="alert" className="m-2 text-center text-red-700">{addErrorMessage}</p>
            }

            {removeErrorMessage &&
                <p role="alert" className="m-2 text-center text-red-700">{removeErrorMessage}</p>
            }

            {searchResults.length > 0 && (
                <ul className="mt-3 max-h-64 space-y-2 overflow-y-auto">
                    {searchResults.map(user => {
                        const isFriend = friendIds.has(user.id);
                        const requestSent = addFriends.has(user.id);
                        const isPending = pendindUsersIds.has(user.id);



                        return (
                            <li key={user.id} className="flex items-center gap-3 rounded border border-[#0059E4]/50 bg-white p-2">

                                <img
                                    src={user.avatarUrl}
                                    alt=''
                                    className="h-10 w-10 shrink-0 rounded-full object-cover"
                                />

                                <div className="min-w-0 flex-1">
                                    <p dir="auto" className="truncate font-bold text-[#0059E4]">
                                        {user.name}
                                    </p>
                                    <p dir="auto" className="truncate text-sm text-slate-700">
                                        @{user.username}
                                    </p>
                                </div>

                                <button
                                    type="button"
                                    onClick={() => {
                                        if(requestSent) {
                                            void removeRequest(user.id)
                                        }
                                        else {
                                            void addFriend(user.id)
                                        }
                                    }}
                                    disabled={isFriend || isPending}
                                    className="shrink-0 rounded border border-[#0059E4] px-2 py-1 text-sm text-[#0059E4] hover:bg-blue-50 disabled:opacity-50"
                                >
                                    {isFriend ? t('friends.alreadyFriend')
                                        : isPending ? t('common.loading')
                                        : requestSent ? t('friends.deleteRequest')
                                            : t('friends.add')
                                    }
                                </button>

                            </li>
                        );
                    })}
                </ul>
            )}
        </div>
    )
}