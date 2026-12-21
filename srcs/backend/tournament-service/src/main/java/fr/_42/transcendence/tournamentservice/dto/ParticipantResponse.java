package fr._42.transcendence.tournamentservice.dto;

import java.util.Objects;

public record ParticipantResponse(String id, String name) {
    public ParticipantResponse {
        Objects.requireNonNull(id, "El identificador del participante es obligatorio");
        Objects.requireNonNull(name, "El nombre del participante es obligatorio");
    }
}
