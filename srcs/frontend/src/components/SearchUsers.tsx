import { useState, useEffect } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from 'react-i18next';
import type { Friend, FriendId } from "../types/friend.ts";
import type { UserProfile } from "../types/user.ts";

const BASE_AVATAR = '/user_image.jpeg';

export default function SearchUsers() {
    const { t } = useTranslation();
    const { token, logout } = useAuth();
    const [friends, setFriends] = useState<Friend[]>([]);
    const [isLoading, setIsLoading] = useState(true);
    const [isAdding, setIsAdding] = useState(true);
    const [errorMessage, setErrorMessage] = useState('');
    const [addErrorMessage, setAddErrorMessage] = useState('');
    const [searchResults, setSearchResults] = useState<UserProfile[]>([]);
    const [searchUsername, setSearchUsername] = useState('');
    const [addFriends, setAddFriends] = useState<Set<number>>(() => new Set());

    async function convertImage(imageUrl: string): Promise<string> {
        const path = imageUrl.startsWith('/') ? imageUrl : `/${imageUrl}`;
        const response = await fetch(path, {
            headers: {
                'Authorization': `Bearer ${token}`,
            },
        })
        if (!response.ok) {
            throw new Error('Failed to load avatar');
        }
        const blob = await response.blob();
        return URL.createObjectURL(blob);
    }

    useEffect(() => {
        if (!token) {
            setIsLoading(false);
            setSearchResults([]);
            setErrorMessage('');
            return;
        }
        const query = searchUsername.trim();
        setIsLoading(true);
        setErrorMessage('');

        const timeoutId = window.setTimeout(async () => {
            try {
                const response = await fetch(`/user/search?username=${encodeURIComponent(query)}`, {
                    headers: { Authorization: `Bearer ${token}` },
                });
                if (!response.ok) {
                    throw new Error(t('friendsPage.searchError'));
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

    async function addFriend(userId: number) {
        setIsAdding(true);
        setAddErrorMessage('');

        if (token) {
            try {
                const response = await fetch(`/social/friends/request/${userId}`, {
                    method: 'POST',
                    headers: {
                        Authorization: `Bearer ${token}`
                    },
                });
                if (!response.ok) {
                    throw new Error(t('friendsPage.sendError'));
                }
                setAddFriends(previous => new Set(previous).add(userId));
            }
            catch (error) {
                setAddErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                setIsAdding(false);
            }
        }
        else {
            setIsAdding(false);
            logout();
            throw new Error('Unathorized');
        }
    }

    return (
        <div className="p-3 min-h-0 overflow-y-auto rounded-lg border-2 border-[#0059E4] bg-white/70">

            <label htmlFor="friend-search" className="mb-2 block font-bold text-[#0059E4]">
                {t('friendsPage.searchUsers')}
            </label>

            <input
                id="friend-search"
                type="search"
                value={searchUsername}
                onChange={event => setSearchUsername(event.target.value)}
                placeholder={t('friendsPage.searchPlaceholder')}
                className="p-2 w-full rounded border border-[#0059E4] bg-white outline-none focus:ring-2 focus:ring-[#0059E4]"
            />

            {isLoading &&
                <p className="mt-2 text-center text-[#0059E4]">{t('common.loading')}</p>
            }

            {errorMessage &&
                <p role="alert" className="mt-2 text-center text-red-700">{errorMessage}</p>
            }

            {!isLoading && !errorMessage && searchResults.length === 0 && (
                <p className="mt-2 text-center text-[#0059E4]">{t('friendsPage.noResults')}</p>
            )}

            {searchResults.length > 0 && (
                <ul className="mt-3 max-h-64 space-y-2 overflow-y-auto">
                    {searchResults.map(user => {
                        const isFriend = friends.some(friend => friend.userId === user.id);
                        const requestSent = addFriends.has(user.id);
                        return (
                            <li key={user.id} className="flex items-center gap-3 rounded border border-[#0059E4]/50 bg-white p-2">

                                <img
                                    src={user.avatarUrl}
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
                                    onClick={() => addFriend(user.id)}
                                    disabled={isLoading || isFriend || requestSent}
                                    className="shrink-0 rounded border border-[#0059E4] px-2 py-1 text-sm text-[#0059E4] hover:bg-blue-50 disabled:opacity-50"
                                >
                                    {isAdding
                                        ? t('common.loading')
                                        : {isFriend
                                            ? t('friendsPage.alreadyFriend')
                                            : requestSent
                                                ? t('friendsPage.requestSent')
                                                : t('friendsPage.add')
                                        }
                                    }
                                </button>

                                {addErrorMessage &&
                                    <p role="alert" className="mt-2 text-center text-red-700">{addErrorMessage}</p>
                                }

                            </li>
                        );
                    })}
                </ul>
            )}
        </div>
    )
}