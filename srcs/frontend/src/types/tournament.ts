
export type Tournament = {
	id: number;
	name: string;
	description: string;
	inscriptionEventTime: string;
	initEventTime: string;
	capacity: number;
	maxCapacity: number;
};

export type TournamentEvent = {
	type: 'CREATE' | 'UPDATE' | 'DELETE';
	tournament: Tournament;
};
