import { useState, useEffect, useCallback, useRef } from 'react';
import type { FormEvent } from 'react';
import { useParams } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../hooks/useAuth';
import Header from '../components/Header.tsx';
import Footer from '../components/Footer.tsx';
import type { User, UserProfile } from '../types/user.ts';
import { useWebSocket, useSubscription } from "../hooks/useWebSocket.ts";

const BASE_AVATAR = '/user_image.jpeg';

type ChatMessage = {
    id: number;
    senderId: number;
    recipientId: number;
    content: string;
    createdAt: string;
};

type ChatMessageItem = {
    id: number;
    username: string;
    content: string;
    createdAt: string;
    isOwn: boolean;
};

function formatMessageTime(isoDate: string, locale: string): string {
    const date = new Date(isoDate);
    if (Number.isNaN(date.getTime())) return '';
    return date.toLocaleTimeString(locale, {
        hour: '2-digit',
        minute: '2-digit',
    });
}

function ChatPage() {
    const { t, i18n } = useTranslation();
    const { username } = useParams<{ username: string }>();
    const { token, logout } = useAuth();
    const client = useWebSocket();
    const [messages, setMessages] = useState<ChatMessageItem[]>([]);
    const [otherAvatar, setOtherAvatar] = useState<string>(BASE_AVATAR);
    const [otherUserId, setOtherUserId] = useState<number | null>(null);
    const [myUserId, setMyUserId] = useState<number | null>(null);
    const [myUsername, setMyUsername] = useState<string>('');
    const [newMessage, setNewMessage] = useState<string>('');
    const [isSending, setIsSending] = useState<boolean>(false);
    const [sendErrorMessage, setSendErrorMessage] = useState<string>('');
    const [isLoading, setIsLoading] = useState(true);
    const [errorMessage, setErrorMessage] = useState('');
    const messagesListRef = useRef<HTMLUListElement | null>(null);

    const convertImage = useCallback(async (imageUrl: string): Promise<string> => {
        if (!token) throw new Error(t('errors.unauthorized'));
        const path = imageUrl.startsWith('/') ? imageUrl : `/${imageUrl}`;
        const response = await fetch(path, {
            headers: { Authorization: `Bearer ${token}` },
        });
        if (!response.ok) throw new Error(t('errors.loadAvatarFailed'));
        return URL.createObjectURL(await response.blob());
    }, [token, t]);

    useEffect(() => {
        let cancelled = false;

        async function loadChatHistory() {
            setIsLoading(true);
            setErrorMessage('');
            try {
                if (!token) {
                    logout();
                    throw new Error(t('errors.unauthorized'));
                }
                if (!username) {
                    throw new Error(t('chat.errors.missingUser'));
                }

                const [meResponse, searchResponse] = await Promise.all([
                    fetch('/user/me', {
                        headers: { Authorization: `Bearer ${token}` },
                    }),
                    fetch(`/user/search?username=${encodeURIComponent(username)}`, {
                        headers: { Authorization: `Bearer ${token}` },
                    }),
                ]);

                if (meResponse.status === 401 || searchResponse.status === 401) {
                    logout();
                    throw new Error(t('errors.unauthorized'));
                }
                if (!meResponse.ok || !searchResponse.ok) {
                    throw new Error(t('errors.connectionError'));
                }

                const me: User = await meResponse.json();
                const profiles: UserProfile[] = await searchResponse.json();
                const otherUser =
                    profiles.find(profile => profile.username === username) ??
                    profiles.find(profile => profile.username.toLowerCase() === username.toLowerCase());

                if (!otherUser) {
                    throw new Error(t('chat.errors.userNotFound'));
                }

                const avatarPromise = otherUser.avatarUrl
                    ? convertImage(otherUser.avatarUrl).catch(() => BASE_AVATAR)
                    : Promise.resolve(BASE_AVATAR);

                const [messagesResponse, resolvedAvatar] = await Promise.all([
                    fetch(`/social/chat/messages/${otherUser.id}`, {
                        headers: { Authorization: `Bearer ${token}` },
                    }),
                    avatarPromise,
                ]);

                if (messagesResponse.status === 401) {
                    logout();
                    throw new Error(t('errors.unauthorized'));
                }
                if (messagesResponse.status === 403) {
                    throw new Error(t('chat.errors.notFriends'));
                }
                if (!messagesResponse.ok) {
                    throw new Error(t('errors.connectionError'));
                }

                const history: ChatMessage[] = await messagesResponse.json();
                const items: ChatMessageItem[] = history.map(msg => ({
                    id: msg.id,
                    username: msg.senderId === me.id ? me.username : otherUser.username,
                    content: msg.content,
                    createdAt: msg.createdAt,
                    isOwn: msg.senderId === me.id,
                }));

                if (!cancelled) {
                    setOtherUserId(otherUser.id);
                    setMyUserId(me.id);
                    setMyUsername(me.username);
                    setOtherAvatar(resolvedAvatar);
                    setMessages(items);
                }
            }
            catch (error) {
                if (!cancelled) {
                    setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
                }
            }
            finally {
                if (!cancelled) setIsLoading(false);
            }
        }

        loadChatHistory();
        return () => {
            cancelled = true;
        };
    }, [token, username, logout, t, convertImage, client]);

    useSubscription<ChatMessage>('/user/queue/messages', (msg) => {
        if (otherUserId === null) return;
        if (msg.senderId !== otherUserId && msg.recipientId !== otherUserId) return;

        const isOwn = msg.senderId === myUserId;
        setMessages(prev =>
            prev.some(m => m.id === msg.id)
                ? prev
                : [
                      ...prev,
                      {
                          id: msg.id,
                          username: isOwn ? (myUsername || t('chat.me')) : (username || ''),
                          content: msg.content,
                          createdAt: msg.createdAt,
                          isOwn,
                      },
                  ],
        );
    });

    useEffect(() => {
        if (messagesListRef.current) {
            messagesListRef.current.scrollTop = messagesListRef.current.scrollHeight;
        }
    }, [messages]);

    async function handleSendMessage(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();
        const trimmed = newMessage.trim();
        if (!trimmed || otherUserId === null || isSending) return;

        if (!token) {
            logout();
            return;
        }

        setIsSending(true);
        setSendErrorMessage('');
        try {
            const response = await fetch('/social/chat/messages', {
                method: 'POST',
                headers: {
                    Authorization: `Bearer ${token}`,
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    recipientId: otherUserId,
                    content: trimmed,
                }),
            });

            if (response.status === 401) {
                logout();
                throw new Error(t('errors.unauthorized'));
            }
            if (response.status === 403) {
                throw new Error(t('chat.errors.notFriends'));
            }
            if (!response.ok) {
                throw new Error(t('errors.connectionError'));
            }

            const saved: ChatMessage = await response.json();
            setMessages(prev =>
                prev.some(m => m.id === saved.id)
                    ? prev
                    : [
                          ...prev,
                          {
                              id: saved.id,
                              username: myUsername || t('chat.me'),
                              content: saved.content,
                              createdAt: saved.createdAt,
                              isOwn: true,
                          },
                      ],
            );
            setNewMessage('');
        }
        catch (error) {
            setSendErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsSending(false);
        }
    }

    return (
        <div className="bg-[url(/xp.jpeg)] bg-cover flex flex-col h-dvh overflow-hidden">
            <Header />
            <main className="p-8 flex flex-1 min-h-0 items-stretch justify-center font-mono">
                <div className="p-4 w-full md:w-1/2 min-h-0 flex flex-col border-4 border-[#0059E4] rounded-lg bg-[#AFCEFA]">
                    <h1 className="m-2 shrink-0 text-center text-[#0059E4] text-2xl md:text-4xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('common.chat')}
                    </h1>

                    <div className="p-2 flex min-w-0 min-h-0 flex-1">
                        <div className="p-3 w-full min-w-0 min-h-0 flex flex-1 flex-col rounded-lg border-2 border-[#0059E4] bg-white/70">
                            {username && (
                                <div className="m-2 min-w-0 max-w-full shrink-0 flex items-center justify-center gap-2 min-h-10">
                                    <img
                                        src={otherAvatar}
                                        alt=""
                                        className="h-10 w-10 shrink-0 rounded-full border-2 border-[#0059E4] object-cover"
                                    />
                                    <h2 dir="ltr" className="truncate font-bold text-[#0059E4]">
                                        @{username}
                                    </h2>
                                </div>
                            )}

                            {isLoading && (
                                <p className="m-2 text-sm text-[#0059E4] text-center">
                                    {t('common.loading')}
                                </p>
                            )}

                            {errorMessage && (
                                <p role="alert" className="m-2 text-sm text-red-700 text-center">
                                    {errorMessage}
                                </p>
                            )}

                            {!isLoading && !errorMessage && (
                                messages.length === 0 ? (
                                    <p className="m-2 flex-1 flex items-center justify-center text-sm text-[#0059E4] text-center">
                                        {t('chat.noMessages')}
                                    </p>
                                ) : (
                                    <ul
                                        ref={messagesListRef}
                                        className="w-full flex-1 min-h-0 flex flex-col gap-2 overflow-y-auto overflow-x-hidden pe-1"
                                    >
                                        {messages.map(msg => (
                                            <li
                                                key={msg.id}
                                                className={`w-fit min-w-0 max-w-[75%] rounded-lg border-2 p-2 ${
                                                    msg.isOwn
                                                        ? 'self-end border-[#0059E4] bg-white/80'
                                                        : 'self-start border-lime-600 bg-lime-100/80'
                                                }`}
                                            >
                                                <div className="min-w-0 flex flex-col">
                                                    <p className={`truncate font-bold text-sm ${
                                                        msg.isOwn ? 'text-[#0059E4]' : 'text-lime-700'
                                                    }`}>
                                                        <bdi dir="ltr">@{msg.username}</bdi>
                                                    </p>
                                                    <div className="mt-1 flex min-w-0 items-end justify-between gap-3">
                                                        <p dir="auto" className="min-w-0 text-xs text-slate-700 wrap-anywhere">
                                                            {msg.content}
                                                        </p>
                                                        <span className="shrink-0 text-[10px] text-slate-500">
                                                            {formatMessageTime(msg.createdAt, i18n.language)}
                                                        </span>
                                                    </div>
                                                </div>
                                            </li>
                                        ))}
                                    </ul>
                                )
                            )}

                            {sendErrorMessage && (
                                <p role="alert" className="mt-2 text-xs text-red-700 text-center">
                                    {sendErrorMessage}
                                </p>
                            )}

                            <form onSubmit={handleSendMessage} className="mt-auto pt-3 shrink-0 flex items-center gap-2">
                                <input
                                    type="text"
                                    dir={newMessage ? 'auto' : i18n.dir()}
                                    value={newMessage}
                                    onChange={event => setNewMessage(event.target.value)}
                                    maxLength={255}
                                    placeholder={t('chat.placeholder')}
                                    className="p-2 flex-1 min-w-0 rounded border border-[#0059E4] bg-white outline-none focus:ring-2 focus:ring-[#0059E4]"
                                />
                                <button
                                    type="submit"
                                    disabled={isSending || !newMessage.trim() || otherUserId === null}
                                    className="shrink-0 rounded border border-[#0059E4] bg-white px-4 py-2 text-sm font-bold text-[#0059E4] hover:bg-blue-50 disabled:opacity-50 cursor-pointer"
                                >
                                    {isSending ? t('common.loading') : t('chat.send')}
                                </button>
                            </form>
                        </div>
                    </div>
                </div>
            </main>
            <Footer />
        </div>
    );
}

export default ChatPage;
