package fr._42.transcendence.tournamentservice.dto;

import java.util.Objects;

public record ParticipantResponse(String id, String name) {
    public ParticipantResponse {
        Objects.requireNonNull(id, "The participant identifier is required");
        Objects.requireNonNull(name, "The participant name is required");
    }
}
