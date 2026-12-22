import { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../hooks/useAuth';
import type { Friend } from '../types/friend.ts';
import type { UserProfile } from '../types/user.ts';
import { useWebSocket, useSubscription } from '../hooks/useWebSocket';

const BASE_AVATAR = '/user_image.jpeg';

type ChatMessage = {
    id: number;
    senderId: number;
    recipientId: number;
    content: string;
    createdAt: string;
};

type ChatConversation = {
    otherUserId: number;
    lastMessage: string;
    lastMessageAt: string;
};

type ChatItem = Friend & {
    lastMessage: string;
    lastMessageAt: string;
};

function formatMessageDate(isoDate: string, locale: string): string {
    const date = new Date(isoDate);
    if (Number.isNaN(date.getTime())) return '';
    return date.toLocaleString(locale, {
        day: '2-digit',
        month: '2-digit',
        year: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
    });
}

function ChatPanel() {
    const { t, i18n } = useTranslation();
    const navigate = useNavigate();
    const { token, logout } = useAuth();
    const client = useWebSocket();
    const [friends, setFriends] = useState<ChatItem[]>([]);
    const [reloadCount, setReloadCount] = useState(0);
    const [isLoading, setIsLoading] = useState(true);
    const [errorMessage, setErrorMessage] = useState('');

    const convertImage = useCallback(async (imageUrl: string): Promise<string> => {
        if (!token) throw new Error('No hay sesión activa');
        const path = imageUrl.startsWith('/') ? imageUrl : `/${imageUrl}`;
        const response = await fetch(path, {
            headers: { Authorization: `Bearer ${token}` },
        });
        if (!response.ok) throw new Error('Failed to load avatar');
        return URL.createObjectURL(await response.blob());
    }, [token]);

    useEffect(() => {
        let cancelled = false;

        async function loadFriends() {
            setIsLoading(true);
            setErrorMessage('');
            try {
                if (!token) {
                    logout();
                    throw new Error('Unauthorized');
                }
                const response = await fetch('/social/chat/conversations', {
                    headers: { Authorization: `Bearer ${token}` },
                });
                if (!response.ok) {
                    if (response.status === 401) logout();
                    throw new Error(t('friends.errors.loadError'));
                }
                const conversations: ChatConversation[] = await response.json();
                if (conversations.length === 0) {
                    if (!cancelled) setFriends([]);
                    return;
                }
                const friendProfile = await fetch('/user/batch', {
                    method: 'POST',
                    headers: {
                        Authorization: `Bearer ${token}`,
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify(conversations.map(c => c.otherUserId)),
                });
                if (!friendProfile.ok) throw new Error(t('chat.errors.loadProfiles', 'Error al cargar perfiles'));
                const profiles: UserProfile[] = await friendProfile.json();
                const profilesById = new Map(profiles.map(profile => [profile.id, profile]));

                const withAvatars = (await Promise.all(
                    conversations.map(async ({ otherUserId, lastMessage, lastMessageAt }) => {
                        const profile = profilesById.get(otherUserId);
                        if (!profile) return null;

                        let image = BASE_AVATAR;
                        if (profile.avatarUrl) {
                            try {
                                image = await convertImage(profile.avatarUrl);
                            } catch {
                                image = BASE_AVATAR;
                            }
                        }
                        return {
                            userId: profile.id,
                            name: profile.name,
                            username: profile.username,
                            avatarUrl: image,
                            lastMessage,
                            lastMessageAt,
                        };
                    }),
                )).filter((item): item is ChatItem => item !== null);

                if (!cancelled) setFriends(withAvatars);
            } catch (error) {
                if (!cancelled) {
                    setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
                }
            } finally {
                if (!cancelled) setIsLoading(false);
            }
        }
        loadFriends();
        return () => {
            cancelled = true;
        };
    }, [token, logout, t, convertImage, client, reloadCount]);

    useSubscription<ChatMessage>('/user/queue/messages', (msg) => {
        const existing = friends.find(
            f => f.userId === msg.senderId || f.userId === msg.recipientId
        );
        if (!existing) {
            setReloadCount(c => c + 1);
            return;
        }
        setFriends(prev => {
            const target = prev.find(f => f.userId === existing.userId);
            if (!target) return prev;
            return [
                { ...target, lastMessage: msg.content, lastMessageAt: msg.createdAt },
                ...prev.filter(f => f.userId !== existing.userId),
            ];
        });
    });
    return (
        <div className="p-2 min-w-0 flex flex-1 flex-col font-mono rounded-lg border-3 border-[#0059E4] bg-[#AFCEFA]/50">
            <div className="m-2 text-center text-[#0059E4] text-xl font-bold text-shadow-[#0059E4]/40 text-shadow-lg">
                {t('common.chat', 'Chat')}
            </div>

            {isLoading && (
                <p className="m-2 text-sm text-[#0059E4] text-center">
                    {t('common.loading')}
                </p>
            )}

            {errorMessage && (
                <p className="m-2 text-sm text-red-500 text-center">
                    {errorMessage}
                </p>
            )}

            {!isLoading && !errorMessage && (
                friends.length === 0 ? (
                    <p className="m-2 text-sm text-[#0059E4] text-center">
                        {t('chat.noConversations', 'No tienes conversaciones')}
                    </p>
                ) : (
                    <ul className="w-full px-3 pb-3 space-y-2 overflow-y-auto max-h-[50vh]">
                        {friends.map(friend => (
                            <li
                                key={friend.userId}
                                onClick={() => navigate(`/chat/${encodeURIComponent(friend.username)}`)}
                                className="flex items-center gap-3 rounded-lg border-2 border-[#0059E4] bg-white/80 p-2 cursor-pointer hover:bg-white/40"
                            >
                                <img
                                    src={friend.avatarUrl}
                                    alt=""
                                    className="h-10 w-10 shrink-0 rounded-full border-2 border-[#0059E4] object-cover"
                                />
                                <div className="min-w-0 flex-1 flex flex-col">
                                    <p dir="auto" className="truncate font-bold text-[#0059E4] text-sm">
                                        {friend.name}
                                    </p>
                                    <p dir="auto" className="truncate text-xs text-slate-700">
                                        @{friend.username}
                                    </p>
                                    <div className="mt-1 flex min-w-0 items-end justify-between gap-2">
                                        <p dir="auto" className="truncate text-xs text-slate-600">
                                            {friend.lastMessage}
                                        </p>
                                        <span dir="ltr" className="shrink-0 text-[10px] text-slate-500">
                                            {formatMessageDate(friend.lastMessageAt, i18n.language)}
                                        </span>
                                    </div>
                                </div>
                            </li>
                        ))}
                    </ul>
                )
            )}
        </div>
    );
}

export default ChatPanel;