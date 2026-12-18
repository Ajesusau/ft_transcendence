
import { createContext, useEffect, useState, type ReactNode } from 'react';
import { Client } from '@stomp/stompjs';
import { useAuth } from '../hooks/useAuth';

export const WebSocketContext = createContext<Client | null>(null);

export function WebSocketProvider({ children }: { children: ReactNode })
{
        const { token, logout } = useAuth();
        const [client, setClient] = useState<Client | null>(null);

        useEffect(() => {
                if (!token) return;

                const stomp = new Client({
                        brokerURL: `wss://${window.location.host}/websockets/ws`,
                        connectHeaders: { Authorization: `Bearer ${token}` },
                        reconnectDelay: 5000,
                        heartbeatIncoming: 10000,
                        heartbeatOutgoing: 10000,
                        onConnect: () => setClient(stomp),
                        onWebSocketClose: () => setClient((current) => (current === stomp ? null : current)),
                        onStompError: (frame) => {
                                console.error('STOMP error:', frame.headers['message']);
                                logout();
                        },
                });
                stomp.activate();

                return () => {
                        setClient(null);
                        void stomp.deactivate();
                };
        }, [token, logout]);

        return <WebSocketContext.Provider value={client}>{children}</WebSocketContext.Provider>;
}

