package fr._42.transcendence.tournamentservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PointEntry(
        @NotBlank String participantId,
        @NotNull @Min(0) Integer points
) {
}
