package fr._42.transcendence.tournamentservice.dto;

import java.util.List;

public record TournamentUserDataExportResponse(
        List<InscriptionDto> tournaments,
        List<TournamentPositionExportDto> positions
) {
}
