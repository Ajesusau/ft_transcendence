export interface TournamentMatch {
	id: string;
	participant1Id: string;
	participant2Id: string;
	winnerId?: string;
}

export interface TournamentRound {
	name: string;
	matches: TournamentMatch[];
}

export interface ApiParticipant {
	id: string;
	name: string;
}

export interface ApiDetails {
	name: string;
	description: string;
	location: string;
	creationTime: string;
	initTime: string;
	inscriptionFinalTime: string;
	capacity: number;
	participants: ApiParticipant[];
}

export interface ApiBracket {
	rounds: {
		roundNumber: number;
		matches: {
			id: number;
			participant1: ApiParticipant | null;
			participant2: ApiParticipant | null;
			winnerId?: string | null;
		}[];
	}[];
}

export interface ApiRanking {
	entries: ApiRankingEntry[];
}

export interface ApiRankingEntry {
	participantId: string;
	points: number;
	pointsEntered: boolean;
	pointsRound: number | null;
	rank: number;
}

export interface ApiState {
	status: 'NOT_OPEN_YET' | 'OPEN' | 'FULL' | 'READY_FOR_DRAW' | 'CANCELLED' | 'STARTED';
	registrationOpen: boolean;
}

export interface TournamentRankingEntry {
	id: string;
	points: number;
	pointsEntered: boolean;
	pointsRound: number | null;
	rank: number;
}

export interface TournamentView {
	name: string;
	description: string;
	location: string;
	creationTime: string;
	initTime: string;
	inscriptionFinalTime: string;
	capacity: number;
	enrolled: string[];
	ranking: TournamentRankingEntry[];
	bracket: TournamentRound[] | null;
	status: ApiState['status'];
	registrationOpen: boolean;
	cancelled: boolean;
	started: boolean;
	openRound: number | null;
}

export interface PointsChange {
	participantId: string;
	points: number;
}

export interface CloseRoundOutcome {
	message: string;
	resolved: number[];
	pending: Record<string, string>;
}

export interface TournamentEditForm {
	name: string;
	description: string;
	location: string;
	inscriptionEventTime: string;
	initEventTime: string;
}

export interface ApiUserBatchProfile {
	id: number;
	username: string;
}
