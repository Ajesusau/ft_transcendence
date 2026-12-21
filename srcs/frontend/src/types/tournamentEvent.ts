import type { Tournament } from "./tournament.ts";

export type TournamentEvent = {
    type: 'CREATE' | 'UPDATE' | 'DELETE';
    tournament: Tournament;
};