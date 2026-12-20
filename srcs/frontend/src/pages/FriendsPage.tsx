import { useState, useEffect, useCallback } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from 'react-i18next';
import Header from '../components/Header.tsx';
import Footer from '../components/Footer.tsx';
import type { User } from '../types/user';
import type { UserId } from '../types/user';
import type { UserProfile } from '../types/user';
import type { Friend } from '../types/friend';
import type { FriendId } from '../types/friend';

const BASE_AVATAR = '/user_image.jpeg';

function FriendsPage() {
    const { t } = useTranslation();
    const { token, logout } = useAuth();
    const [friends, setFriends] = useState<Friend[]>([]);
    const [isLoading, setIsLoading] = useState(true);
    const [errorMessage, setErrorMessage] = useState('');

    const [requestFriends, setRequestFriends] = useState<Set<number>>(() => new Set());
    const [addErrorMessage, setAddErrorMessage] = useState('');

    const [removeErrorMessage, setRemoveErrorMessage] = useState('');

    const [searchUsername, setSearchUsername] = useState('');
    const [searchResults, setSearchResults] = useState<UserProfile[]>([]);
    const [searchErrorMessage, setSearchErrorMessage] = useState('');

    //const avatarUrls: string[] = [];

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
                    if (response.status == 401) {
                        logout();
                        //throw new Error(errorData.message);
                        throw new Error('Unathorized, token invalid or expired.');
                    }
                    throw new Error(t('friendsPage.loadError'));
                }
                const ids: FriendId[] = await response.json();
                const friendProfile = await fetch('/user/batch', {
                    method: 'POST',
                    headers: {
                        Authorization: `Bearer ${token}`,
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify(ids.map(friend => friend.userId)),
                });
                if (!friendProfile.ok) {
                    const details = await friendProfile.text();
                    throw new Error(`/user/batch: HTTP ${friendProfile.status} — ${details}`);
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
    }, [token]);

    useEffect(() => {
        loadFriends();
    }, [loadFriends]);

    async function addFriend(userId: number) {
        if (!token) return;
        setIsLoading(true);
        setAddErrorMessage('');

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
            setRequestFriends(previous => new Set(previous).add(userId));
        }
        catch (error) {
            setAddErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    }

    async function removeFriend(friendId: number) {
        if (!token) return;
        setIsLoading(true);
        setRemoveErrorMessage('');

        try {
            const response = await fetch(`/social/friends/${friendId}`, {
                method: 'DELETE',
                headers: {
                    Authorization: `Bearer ${token}`
                },
            });
            if (!response.ok) {
                throw new Error(t('friendsPage.removeError'));
            }
            setFriends(currentFriends => currentFriends.filter(friend => friend.userId !== friendId));
        }
        catch (error) {
            setRemoveErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    }

    useEffect(() => {
        if (!token) {
            setIsLoading(false);
            setSearchResults([]);
            setSearchErrorMessage('');
            return;
        }
        const query = searchUsername.trim();
        //const avatarUrls: string[] = [];
        setIsLoading(true);
        setSearchErrorMessage('');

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
                setSearchErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                setIsLoading(false);
            }
        }, 300);
        return () => {
            window.clearTimeout(timeoutId);
        };
    }, [searchUsername, token, t]);



    return (
        <div className="bg-[url(../../public/xp.jpeg)] bg-cover flex flex-col h-dvh overflow-hidden">
            <Header />
            <main className="p-4 flex flex-1 min-h-0 items-center justify-center font-mono">

                <div className="p-2 m-2 w-full max-w-5xl max-h-full flex flex-col border-4 border-[#0059E4] rounded-lg bg-[#AFCEFA]">

                    <h1 className="m-2 shrink-0 text-center text-[#0059E4] text-2xl md:text-4xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('common.friends')}
                    </h1>

                    <div className="min-h-0 flex-1 overflow-y-auto p-2">

{/*FRIENDS LIST*/}
                        <div >

                            <h2 className="mb-3 text-center font-bold text-[#0059E4]">
                                {t('friendsPage.yourFriends')}
                            </h2>

                            {isLoading &&
                                <p className="text-center text-[#0059E4]">
                                    {t('common.loading')}
                                </p>
                            }

                            {errorMessage &&
                                <p role="alert" className="mb-3 text-center text-red-700">
                                    {errorMessage}
                                </p>
                            }

                            <ul className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3">
                            {!isLoading && !errorMessage && friends.length === 0 ? (
                                <p className="text-center text-[#0059E4]">
                                    {t('friendsPage.empty')}
                                </p>
                            ) : (
                                friends.map(friend => (
                                    <li
                                        key={friend.userId}
                                        className="flex items-center gap-3 rounded-lg border-2 border-[#0059E4] bg-white/80 p-3">

                                        <img
                                            src={friend.avatarUrl}
                                            className="h-14 w-14 shrink-0 rounded-full border-2 border-[#0059E4] object-cover"
                                        />

                                        <div className="min-w-0 flex-1">
                                            <p className="truncate font-bold text-[#0059E4]">
                                                {friend.name}
                                            </p>
                                            <p className="truncate text-sm text-slate-700">
                                                @{friend.username}
                                            </p>
                                        </div>

                                        <button
                                            type="button"
                                            onClick={() => removeFriend(friend.userId)}
                                            disabled={isLoading}
                                            className="shrink-0 rounded border border-red-600 px-2 py-1 text-sm text-red-700 hover:bg-red-100 disabled:opacity-50"
                                        >
                                            t('friendsPage.remove')
                                        </button>
                                    </li>
                                )
                            ))}
                            </ul>

                        </div>

{/*SEARCH FRIENDS*/}

                        <div className="m-2 rounded-lg border-1 border-[#0059E4] bg-white/70 p-3">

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

                            {searchErrorMessage &&
                                <p role="alert" className="mt-2 text-center text-red-700">{searchErrorMessage}</p>
                            }

                            {!isLoading && !searchErrorMessage && searchResults.length === 0 && (
                                <p className="mt-2 text-center text-[#0059E4]">{t('friendsPage.noResults')}</p>
                            )}

                            {searchResults.length > 0 && (
                                <ul className="mt-3 max-h-64 space-y-2 overflow-y-auto">
                                    {searchResults.map(user => {
                                        const isFriend = friends.some(friend => friend.userId === user.id);
                                        const requestSent = requestFriends.has(user.id);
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
                                                    {isFriend
                                                            ? t('friendsPage.alreadyFriend')
                                                        : requestSent
                                                            ? t('friendsPage.requestSent')
                                                            : t('friendsPage.add')}
                                                </button>
                                            </li>
                                        );
                                    })}
                                </ul>
                            )}
                        </div>
                    </div>
                </div>
            </main>

            <Footer />

        </div>
    );
}

export default FriendsPage;
