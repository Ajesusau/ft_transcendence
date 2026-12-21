package fr._42.transcendence.tournamentservice.dto;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record TournamentDetailsResponse(
        long id,
        String name,
        String description,
        String location,
        Instant creationTime,
        Instant initTime,
        Instant inscriptionFinalTime,
        int capacity,
        List<ParticipantResponse> participants
) {
    public TournamentDetailsResponse {
        participants = List.copyOf(Objects.requireNonNull(
                participants,
                "La lista de participantes es obligatoria"
        ));
    }
}
