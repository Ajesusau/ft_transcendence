package fr._42.transcendence.tournamentservice.dto;

import java.util.List;
import java.util.Objects;

public record TournamentBracketResponse(List<BracketRoundResponse> rounds) {
    public TournamentBracketResponse {
        rounds = List.copyOf(Objects.requireNonNull(rounds, "La lista de rondas es obligatoria"));
    }
}
