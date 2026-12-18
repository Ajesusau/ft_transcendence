package fr._42.transcendence.tournamentservice.domain;

import java.util.Objects;

public record Participant(ParticipantId id, String name, String email) {

    public Participant {
        Objects.requireNonNull(id, "El identificador del participante es obligatorio");
        if (name != null && name.isBlank()) {
            throw new IllegalArgumentException("El nombre del participante no puede estar vacío");
        }
        if (email != null && email.isBlank()) {
            throw new IllegalArgumentException("El email del participante no puede estar vacío");
        }
    }
}
