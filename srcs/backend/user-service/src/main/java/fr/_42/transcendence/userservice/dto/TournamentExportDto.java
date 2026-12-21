package fr._42.transcendence.userservice.dto;

import java.time.Instant;

public record TournamentExportDto(
        Long id,
        String name,
        String description,
        String location,
        Instant inscriptionEventTime,
        Instant initEventTime,
        int capacity,
        int maxCapacity
) {
}
