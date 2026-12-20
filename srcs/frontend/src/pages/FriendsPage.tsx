import { useState, useEffect, useCallback } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from 'react-i18next';
import Header from '../components/Header.tsx';
import Footer from '../components/Footer.tsx';
import FriendsList from '../components/FriendsList.tsx'
import SearchUsers from '../components/SearchUsers.tsx'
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


    const [requests, setRequests] = useState<Friend[]>([]);
    const [requestsError, setRequestsError] = useState('');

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

    const loadRequests = useCallback(async () => {
        if (!token) {
            setIsLoading(false);
            return;
        }

        setIsLoading(true);
        setRequestsError('');

        try {
            const response = await fetch('/social/friends/requests', {
                headers: {
                    Authorization: `Bearer ${token}`
                },
            });
            if (!response.ok) {
                throw new Error('No se pudieron cargar las solicitudes');
            }
            const ids: FriendId[] = await response.json();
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
            const requests = await Promise.all(profiles.map(async profile => {
                let avatarUrl = BASE_AVATAR;
                if (profile.avatarUrl) {
                    try {
                        avatarUrl = await convertImage(profile.avatarUrl);
                    } catch {
                        avatarUrl = BASE_AVATAR;
                    }
                }
                return {
                    userId: profile.id,
                    name: profile.name,
                    username: profile.username,
                    avatarUrl,
                };
            }));
            setRequests(requests);
        }
        catch (error) {
            setRequestsError(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    }, [token, t, convertImage]);

    useEffect(() => {
        loadRequests();
    }, [loadRequests]);


    return (
        <div className="bg-[url(../../public/xp.jpeg)] bg-cover flex flex-col h-dvh overflow-hidden">
            <Header />
            <main className="p-4 flex flex-1 min-h-0 items-center justify-center font-mono">

                <div className="p-2 m-2 w-full max-w-5xl max-h-full flex flex-col border-4 border-[#0059E4] rounded-lg bg-[#AFCEFA]">

                    <h1 className="m-2 shrink-0 text-center text-[#0059E4] text-2xl md:text-4xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('common.friends')}
                    </h1>

                    <div className="p-2 grid min-h-0 flex-1 grid-cols-1 gap-4 overflow-y-auto  lg:grid-cols-2 lg:overflow-hidden">

{/*FRIENDS LIST*/}
                        <FriendsList />

{/*FRIENDS REQUESTS*/}

                        <div className="grid min-h-0 grid-cols-1 gap-4 lg:grid-rows-2">
                            <section className="p-3 min-h-0 overflow-y-auto rounded-lg border-2 border-[#0059E4] bg-white/70">
                                {/* Aquí van las solicitudes recibidas */}
                            </section>

{/*SEARCH FRIENDS*/}
                            <SearchUsers />

                        </div>
                    </div>
                </div>
            </main>

            <Footer />

        </div>
    );
}

export default FriendsPage;
