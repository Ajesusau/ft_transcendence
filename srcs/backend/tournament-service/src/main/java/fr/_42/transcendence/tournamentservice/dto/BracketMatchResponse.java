package fr._42.transcendence.tournamentservice.dto;

public record BracketMatchResponse(
        long id,
        int positionInRound,
        ParticipantResponse participant1,
        ParticipantResponse participant2,
        String winnerId
) {
}
