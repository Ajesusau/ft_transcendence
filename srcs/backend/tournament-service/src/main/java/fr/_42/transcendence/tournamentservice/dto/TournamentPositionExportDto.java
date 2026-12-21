package fr._42.transcendence.tournamentservice.dto;

public record TournamentPositionExportDto(
        Long tournamentId,
        Integer indexPlace,
        Integer points,
        Integer pointsRound
) {
}
