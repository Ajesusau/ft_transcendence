import { useState, useEffect, useCallback } from 'react';
import { useTranslation } from 'react-i18next';
import { useWebSocket, useSubscription } from '../hooks/useWebSocket';
import type { FriendshipEvent } from '../types/friend.ts';
import Header from '../components/Header.tsx';
import Footer from '../components/Footer.tsx';
import FriendsList from '../components/FriendsList.tsx'
import RequestUsers from '../components/RequestUsers.tsx'
import SearchUsers from '../components/SearchUsers.tsx'

function FriendsPage() {
    const { t } = useTranslation();

    const [refreshVersion, setRefreshVersion] = useState(0);

    const refreshFriendshipData = useCallback(
       () => setRefreshVersion(version => version + 1),
       [],
    );

	const client = useWebSocket();
	useSubscription<FriendshipEvent>('/user/queue/friendships', () => {
		refreshFriendshipData();
	})
    const [friendIds, setFriendIds] = useState<Set<number>>(() => new Set());
    const handleFriendsLoaded = useCallback(
        (ids: number[]) => setFriendIds(new Set(ids)),
        [],
    );

    useEffect(() => {
			if (client) refreshFriendshipData();
    }, [client, refreshFriendshipData]);

    return (
        <div className="bg-[url(../../public/xp.jpeg)] bg-cover flex flex-col h-dvh overflow-hidden">
            <Header />
            <main className="p-8 flex flex-1 min-h-0 items-stretch justify-center font-mono">

                <div className="p-4 w-full min-h-0 flex flex-1 flex-col border-4 border-[#0059E4] rounded-lg bg-[#AFCEFA]">

                    <h1 className="m-2 shrink-0 text-center text-[#0059E4] text-2xl md:text-4xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('common.friends')}
                    </h1>

                    <div className="p-2 grid min-h-0 flex-1 grid-cols-1 gap-4 overflow-y-auto  lg:grid-cols-2 lg:overflow-hidden">

                        <FriendsList
                            refreshVersion={refreshVersion}
                            friendsLoaded={handleFriendsLoaded}
                        />

                        <div className="grid min-h-0 grid-cols-1 gap-4 lg:grid-rows-2">
                            <RequestUsers
                                refreshVersion={refreshVersion}
                                onFriendshipChanged={refreshFriendshipData}
                            />
                            <SearchUsers
                                friendIds={friendIds}
                                refreshVersion={refreshVersion}
                                onFriendshipChanged={refreshFriendshipData}
                            />
                        </div>
                    </div>
                </div>
            </main>

            <Footer />

        </div>
    );
}

export default FriendsPage;
