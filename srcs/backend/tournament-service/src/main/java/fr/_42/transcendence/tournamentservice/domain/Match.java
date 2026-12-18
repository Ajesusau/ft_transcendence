package fr._42.transcendence.tournamentservice.domain;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;

public record Match(
        long id,
        long tournamentId,
        int roundNumber,
        int positionInRound,
        Optional<ParticipantId> participant1Id,
        Optional<ParticipantId> participant2Id,
        Optional<ParticipantId> winner,
        OptionalLong nextMatchId
) {

    public Match {
        if (roundNumber < 1 || positionInRound < 1) {
            throw new IllegalArgumentException("La ronda y la posición del partido deben ser positivas");
        }
        Objects.requireNonNull(participant1Id, "El primer participante debe indicarse explícitamente");
        Objects.requireNonNull(participant2Id, "El segundo participante debe indicarse explícitamente");
        Objects.requireNonNull(winner, "El ganador debe indicarse explícitamente");
        Objects.requireNonNull(nextMatchId, "El siguiente partido debe indicarse explícitamente");

        if (participant1Id.isPresent()
                && participant2Id.isPresent()
                && participant1Id.get().equals(participant2Id.get())) {
            throw new IllegalArgumentException("Un participante no puede jugar contra sí mismo");
        }
        if (winner.isPresent()) {
            if (participant1Id.isEmpty() || participant2Id.isEmpty()) {
                throw new IllegalArgumentException("No se puede registrar un resultado sin ambos participantes");
            }
            if (!winner.get().equals(participant1Id.get()) && !winner.get().equals(participant2Id.get())) {
                throw new IllegalArgumentException("El ganador debe ser uno de los dos participantes");
            }
        }
        if (nextMatchId.isPresent() && nextMatchId.getAsLong() == id) {
            throw new IllegalArgumentException("Un partido no puede avanzar a sí mismo");
        }
    }
}