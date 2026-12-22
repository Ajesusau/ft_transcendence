import { useContext, useEffect, useRef } from 'react';
import { WebSocketContext } from '../context/WebSocketContext';

export function useWebSocket()
{
	return useContext(WebSocketContext);
}

export function useSubscription<T>(destination: string, callback: (body: T) => void)
{
	const client = useWebSocket();
	const callbackRef = useRef(callback);

	useEffect(() => {
		callbackRef.current = callback;
	});

	useEffect(() => {
		if (!client) return;

		const subscription = client.subscribe(destination, (message) =>
		callbackRef.current(JSON.parse(message.body) as T)
	);

	return () => {
		if (client.connected) subscription.unsubscribe();
	};
	}, [client, destination]);
}
