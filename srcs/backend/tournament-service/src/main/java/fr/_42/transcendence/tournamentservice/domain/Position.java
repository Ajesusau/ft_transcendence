package fr._42.transcendence.tournamentservice.domain;

import java.util.Objects;

public record Position(
        long id,
        long tournamentId,
        ParticipantId participantId,
        int indexPlace,
        int points,
        boolean pointsEntered,
        Integer pointsRound
) {

    // Constructor corto: los puntos aún no se han introducido manualmente
    public Position(long id, long tournamentId, ParticipantId participantId, int indexPlace, int points) {
        this(id, tournamentId, participantId, indexPlace, points, false);
    }

    public Position(
        long id,
        long tournamentId,
        ParticipantId participantId,
        int indexPlace,
        int points,
        boolean pointsEntered
        ) {
            this(id, tournamentId, participantId, indexPlace, points, pointsEntered, null);
        }

    public Position {
        Objects.requireNonNull(participantId, "El participante es obligatorio");
        if (indexPlace < 1) {
            throw new IllegalArgumentException("La posición inicial debe ser positiva");
        }
        if (points < 0) {
            throw new IllegalArgumentException("Los puntos no pueden ser negativos");
        }
    }
}