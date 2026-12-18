package fr._42.transcendence.tournamentservice.domain;

public record ParticipantId(String value) {

    public ParticipantId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("El identificador del participante no puede estar vacío");
        }
    }
}
