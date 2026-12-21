package fr._42.transcendence.tournamentservice.dto;

import java.util.Objects;

public record RankingEntryResponse(
        String participantId,
        String participantName,
        int indexPlace,
        int points,
        boolean pointsEntered,
        Integer pointsRound,
        int rank
) {
    public RankingEntryResponse {
        Objects.requireNonNull(participantId, "El identificador del participante es obligatorio");
    }
}
