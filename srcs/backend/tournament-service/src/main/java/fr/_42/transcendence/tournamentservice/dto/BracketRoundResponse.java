package fr._42.transcendence.tournamentservice.dto;

import java.util.List;
import java.util.Objects;

public record BracketRoundResponse(int roundNumber, List<BracketMatchResponse> matches) {
    public BracketRoundResponse {
        matches = List.copyOf(Objects.requireNonNull(matches, "The list of matches is required"));
    }
}
