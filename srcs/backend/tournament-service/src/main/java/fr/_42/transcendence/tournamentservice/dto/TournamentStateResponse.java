package fr._42.transcendence.tournamentservice.dto;

import java.util.Objects;

public record TournamentStateResponse(
        int enrolledParticipants,
        int capacity,
        boolean registrationOpen,
        boolean readyForDraw,
        String status
) {
    public TournamentStateResponse {
        Objects.requireNonNull(status, "El estado del torneo es obligatorio");
    }
}
