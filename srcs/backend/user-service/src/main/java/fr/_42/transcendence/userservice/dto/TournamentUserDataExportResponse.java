package fr._42.transcendence.userservice.dto;

import java.util.List;

public record TournamentUserDataExportResponse(
        List<TournamentExportDto> tournaments,
        List<TournamentPositionExportDto> positions
) {
}
