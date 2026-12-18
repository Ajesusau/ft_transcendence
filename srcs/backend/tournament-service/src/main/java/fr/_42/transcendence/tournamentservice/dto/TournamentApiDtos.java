package fr._42.transcendence.tournamentservice.dto;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public final class TournamentApiDtos {

    private TournamentApiDtos() {
    }

    public record ParticipantResponse(String id, String name) {
        public ParticipantResponse {
            Objects.requireNonNull(id, "El identificador del participante es obligatorio");
            Objects.requireNonNull(name, "El nombre del participante es obligatorio");
        }
    }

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

    public record TournamentBracketResponse(List<BracketRoundResponse> rounds) {
        public TournamentBracketResponse {
            rounds = List.copyOf(Objects.requireNonNull(rounds, "La lista de rondas es obligatoria"));
        }
    }

    public record BracketRoundResponse(int roundNumber, List<BracketMatchResponse> matches) {
        public BracketRoundResponse {
            matches = List.copyOf(Objects.requireNonNull(matches, "La lista de partidos es obligatoria"));
        }
    }

    public record BracketMatchResponse(
            long id,
            int positionInRound,
            ParticipantResponse participant1,
            ParticipantResponse participant2,
            String winnerId
    ) {
    }

    public record TournamentRankingResponse(List<RankingEntryResponse> entries) {
        public TournamentRankingResponse {
            entries = List.copyOf(Objects.requireNonNull(entries, "La lista del ranking es obligatoria"));
        }
    }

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

    public record PointsUpdateRequest(Integer round, List<PointEntry> points) {
        public PointsUpdateRequest {
            points = points == null ? List.of() : points;
        }
    }

    public record PointEntry(String participantId, Integer points) {
    }
}
