package fr._42.transcendence.userservice.dto;

public record TournamentPositionExportDto(
        Long tournamentId,
        Integer indexPlace,
        Integer points,
        Integer pointsRound
) {
}
