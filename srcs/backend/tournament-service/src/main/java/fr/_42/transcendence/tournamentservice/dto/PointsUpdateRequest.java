package fr._42.transcendence.tournamentservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PointsUpdateRequest(
        @NotNull Integer round,
        @NotNull @Valid List<PointEntry> points
) {
    public PointsUpdateRequest {
        points = points == null ? List.of() : points;
    }
}
