import { useEffect } from 'react';
import { useWebSocket } from './useWebSocket';

const ACTIVITY_THROTTLE_MS = 30_000;
const ACTIVITY_EVENTS = ['mousemove', 'mousedown', 'keydown', 'scroll', 'touchstart'] as const; 

export function usePresenceReporter(){
	const client = useWebSocket();

	useEffect(() => {
		if (!client) return ;

		let lastSent = Date.now();

		const report = () => {
			const now = Date.now();
			if (now - lastSent < ACTIVITY_THROTTLE_MS)
				return ;
			if (!client.connected)
				return ;
			lastSent = now;
			client.publish({ destination: '/app/presence/activity' });
		};

		ACTIVITY_EVENTS.forEach(name => window.addEventListener(name, report, { passive: true}));

		return () => {
			ACTIVITY_EVENTS.forEach(name => window.removeEventListener(name, report));
		}
	}, [client]);
}
