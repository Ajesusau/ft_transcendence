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

		fetch(`/websockets/presence?ids=${idsKey}`,{
			headers: { Authorization: `Bearer ${token}` },
		})
		.then(response => (response.ok ? response.json() : []))
		.then((list: PresenceEvent[]) => {
			if (cancelled)
				return ;

			setPresence(previous => {
				const next = {... previous};
				list.forEach(item => {next[item.userId] = item; });
				return next;
			});
		})
		.catch(() => {});
	
	return () => { cancelled = true; };
	},[token, client, idsKey]);

	useSubscription<PresenceEvent>('/topic/presence', event => {
		setPresence(previous => ({ ... previous, [event.userId]: event}));
	});
	return presence;
}

