import { useEffect, useState } from 'react';
import { useAuth } from './useAuth';
import { useWebSocket, useSubscription } from './useWebSocket';
import type { PresenceEvent } from '../types/presence';

export function usePresence(usersIds: number[])
{
	const { token } = useAuth();
	const client = useWebSocket();
	const [presence, setPresence] = useState<Record<number, PresenceEvent>>({});

	const idsKey = [... usersIds].sort((a,b) => a - b).join(',');

	useEffect(() => {
		if (!token || !client || !idsKey)
			return ;
		
		let cancelled = false;

		const MAX_IDS = 100;
		const ids = idsKey.split(',');
		const chunks: string[]=[];
		
		for (let i = 0; i < ids.length; i += MAX_IDS)
			chunks.push(ids.slice(i, i + MAX_IDS).join(','));
		
		Promise.all(chunks.map(chunk =>
			fetch(`/websockets/presence?ids=${chunk}`, {
			headers: { Authorization: `Bearer ${token}` },
			})
			.then(response => (response.ok ? response.json() : []))
			.catch(() => [])
		))
		.then((results: PresenceEvent[][]) => {
			if (cancelled)
				return ;

			const list = results.flat();
			setPresence(previous => {
			const next = {... previous};
			list.forEach(item => {next[item.userId] = item; });
			return next;
			});
		});	
	return () => { cancelled = true; };
	},[token, client, idsKey]);

	useSubscription<PresenceEvent>('/topic/presence', event => {
		setPresence(previous => ({ ... previous, [event.userId]: event}));
	});
	return presence;
}

