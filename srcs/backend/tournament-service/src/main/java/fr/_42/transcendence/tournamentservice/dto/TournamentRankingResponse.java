package fr._42.transcendence.tournamentservice.dto;

import java.util.List;
import java.util.Objects;

public record TournamentRankingResponse(List<RankingEntryResponse> entries) {
    public TournamentRankingResponse {
        entries = List.copyOf(Objects.requireNonNull(entries, "La lista del ranking es obligatoria"));
    }
}
