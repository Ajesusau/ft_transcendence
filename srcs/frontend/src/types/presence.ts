export type PresenceStatus = 'ONLINE' | 'AFK' | 'OFFLINE';

export type PresenceEvent = {
	userId: number;
	status: PresenceStatus;
	lastSeen: number | null;
}
