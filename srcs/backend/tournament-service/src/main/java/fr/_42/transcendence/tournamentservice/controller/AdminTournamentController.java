package fr._42.transcendence.tournamentservice.controller;

import fr._42.transcendence.tournamentservice.dto.PointsUpdateRequest;
import fr._42.transcendence.tournamentservice.exception.InscriptionNotFoundException;
import fr._42.transcendence.tournamentservice.service.TournamentPointsEditService;
import fr._42.transcendence.tournamentservice.service.TournamentPointsService;
import fr._42.transcendence.tournamentservice.service.TournamentResultService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/tournament/admin")
public class AdminTournamentController {

    private final TournamentPointsService tournamentPointsService;
    private final TournamentPointsEditService pointsEditService;
    private final TournamentResultService tournamentResultService;

    public AdminTournamentController(
            TournamentPointsService tournamentPointsService,
            TournamentPointsEditService pointsEditService,
            TournamentResultService tournamentResultService
    ) {
        this.tournamentPointsService = Objects.requireNonNull(tournamentPointsService);
        this.pointsEditService = Objects.requireNonNull(pointsEditService);
        this.tournamentResultService = Objects.requireNonNull(tournamentResultService);
    }

    @PostMapping("/{id}/matches/{matchId}/result")
    public ResponseEntity<Map<String, Object>> registerResult(
            @PathVariable("id") long tournamentId,
            @PathVariable("matchId") long matchId
    ) {
        return switch (tournamentPointsService.registerResult(tournamentId, matchId)) {
            case RECORDED -> ResponseEntity.ok(Map.<String, Object>of("message", "Result recorded"));
            case TOURNAMENT_NOT_FOUND -> error(HttpStatus.NOT_FOUND, "TOURNAMENT_NOT_FOUND", "Tournament not found");
            case MATCH_NOT_FOUND, NEXT_MATCH_NOT_FOUND ->
                    error(HttpStatus.NOT_FOUND, "MATCH_NOT_FOUND", "Match not found");
            case ALREADY_PLAYED -> error(HttpStatus.CONFLICT, "MATCH_ERROR", "The match has already been played");
            case NEXT_SLOT_OCCUPIED ->
                    error(HttpStatus.CONFLICT, "MATCH_ERROR", "The next match no longer accepts changes");
            case TIE -> error(HttpStatus.CONFLICT, "MATCH_ERROR",
                    "Points tie: change the points before playing the match");
            case NOT_READY_TO_PLAY ->
                    error(HttpStatus.BAD_REQUEST, "MATCH_ERROR", "The match does not have both participants yet");
            case TOURNAMENT_NOT_STARTED ->
                    error(HttpStatus.BAD_REQUEST, "TOURNAMENT_ERROR", "The tournament has not started");
            case TOURNAMENT_CANCELLED -> error(HttpStatus.CONFLICT, "TOURNAMENT_ERROR", "The tournament is cancelled");
            case POINTS_PENDING -> error(HttpStatus.CONFLICT, "MATCH_ERROR",
                    "Points pending for one or both participants");
        };
    }

    @PutMapping("/{id}/points")
    public ResponseEntity<Map<String, Object>> updatePoints(
            @PathVariable("id") long tournamentId,
            @Valid @RequestBody PointsUpdateRequest request
    ) {
        TournamentPointsEditService.Outcome outcome =
                pointsEditService.updatePoints(tournamentId, request.round(), request.points());
        return switch (outcome.status()) {
            case UPDATED -> ResponseEntity.ok(Map.<String, Object>of("message", "Points updated"));
            case TOURNAMENT_NOT_FOUND ->
                    throw new InscriptionNotFoundException("Tournament not found with id " + tournamentId);
            case INVALID -> ResponseEntity.badRequest().body(Map.<String, Object>of(
                    "error", "VALIDATION_ERROR",
                    "message", "Invalid data",
                    "errors", outcome.errors()));
        };
    }

    @PostMapping("/{id}/rounds/{round}/close")
    public ResponseEntity<Map<String, Object>> closeRound(
            @PathVariable("id") long tournamentId,
            @PathVariable("round") int round
    ) {
        TournamentResultService.CloseRoundOutcome outcome =
                tournamentResultService.closeRound(tournamentId, round);
        return switch (outcome.status()) {
            case OK -> closedRoundResponse(outcome);
            case TOURNAMENT_NOT_FOUND -> error(HttpStatus.NOT_FOUND, "TOURNAMENT_NOT_FOUND", "Tournament not found");
            case ROUND_NOT_FOUND -> error(HttpStatus.NOT_FOUND, "ROUND_NOT_FOUND", "Round not found");
            case TOURNAMENT_NOT_STARTED ->
                    error(HttpStatus.BAD_REQUEST, "TOURNAMENT_ERROR", "The tournament has not started");
            case TOURNAMENT_CANCELLED -> error(HttpStatus.CONFLICT, "TOURNAMENT_ERROR", "The tournament is cancelled");
            case PREVIOUS_ROUND_OPEN ->
                    error(HttpStatus.CONFLICT, "ROUND_ERROR", "The previous round is not closed yet");
            case ROUND_ALREADY_CLOSED -> error(HttpStatus.CONFLICT, "ROUND_ERROR", "The round is already closed");
        };
    }

    private ResponseEntity<Map<String, Object>> closedRoundResponse(TournamentResultService.CloseRoundOutcome outcome) {
        Map<String, String> pending = new LinkedHashMap<>();
        outcome.pending().forEach((matchId, result) -> pending.put(String.valueOf(matchId), result.name()));

        if (outcome.resolved().isEmpty() && !pending.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.<String, Object>of(
                    "error", "ROUND_ERROR",
                    "message", "Could not close the round: all matches are still pending "
                            + "(tie or points not entered)",
                    "resolved", outcome.resolved(),
                    "pending", pending));
        }
        String message = pending.isEmpty() ? "Round closed" : "Round partially closed: there are pending matches";
        return ResponseEntity.ok(Map.<String, Object>of(
                "message", message,
                "resolved", outcome.resolved(),
                "pending", pending));
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status).body(Map.<String, Object>of("error", error, "message", message));
    }
}
