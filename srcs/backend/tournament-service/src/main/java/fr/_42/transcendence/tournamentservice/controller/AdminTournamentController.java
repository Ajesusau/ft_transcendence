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
            case RECORDED -> ResponseEntity.ok(Map.<String, Object>of("message", "Resultado registrado"));
            case TOURNAMENT_NOT_FOUND -> error(HttpStatus.NOT_FOUND, "Tournament not found", "Torneo no encontrado");
            case MATCH_NOT_FOUND, NEXT_MATCH_NOT_FOUND ->
                    error(HttpStatus.NOT_FOUND, "Match not found", "Partido no encontrado");
            case ALREADY_PLAYED -> error(HttpStatus.CONFLICT, "Match error", "El partido ya se jugó");
            case NEXT_SLOT_OCCUPIED ->
                    error(HttpStatus.CONFLICT, "Match error", "El siguiente partido ya no admite cambios");
            case TIE -> error(HttpStatus.CONFLICT, "Match error",
                    "Empate de puntos: cambia los puntos antes de jugar el partido");
            case NOT_READY_TO_PLAY ->
                    error(HttpStatus.BAD_REQUEST, "Match error", "El partido aún no tiene los dos participantes");
            case TOURNAMENT_NOT_STARTED ->
                    error(HttpStatus.BAD_REQUEST, "Tournament error", "El torneo no ha empezado");
            case TOURNAMENT_CANCELLED -> error(HttpStatus.CONFLICT, "Tournament error", "El torneo está cancelado");
            case POINTS_PENDING -> error(HttpStatus.CONFLICT, "Match error",
                    "Puntos pendientes para uno o ambos participantes");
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
            case UPDATED -> ResponseEntity.ok(Map.<String, Object>of("message", "Puntos actualizados"));
            case TOURNAMENT_NOT_FOUND ->
                    throw new InscriptionNotFoundException("No existe el torneo con id " + tournamentId);
            case INVALID -> ResponseEntity.badRequest().body(Map.<String, Object>of(
                    "error", "VALIDATION_ERROR",
                    "message", "Datos no válidos",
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
            case TOURNAMENT_NOT_FOUND -> error(HttpStatus.NOT_FOUND, "Tournament not found", "Torneo no encontrado");
            case ROUND_NOT_FOUND -> error(HttpStatus.NOT_FOUND, "Round not found", "Ronda no encontrada");
            case TOURNAMENT_NOT_STARTED ->
                    error(HttpStatus.BAD_REQUEST, "Tournament error", "El torneo no ha empezado");
            case TOURNAMENT_CANCELLED -> error(HttpStatus.CONFLICT, "Tournament error", "El torneo está cancelado");
            case PREVIOUS_ROUND_OPEN ->
                    error(HttpStatus.CONFLICT, "Round error", "La ronda anterior aún no está cerrada");
            case ROUND_ALREADY_CLOSED -> error(HttpStatus.CONFLICT, "Round error", "La ronda ya está cerrada");
        };
    }

    private ResponseEntity<Map<String, Object>> closedRoundResponse(TournamentResultService.CloseRoundOutcome outcome) {
        Map<String, String> pending = new LinkedHashMap<>();
        outcome.pending().forEach((matchId, result) -> pending.put(String.valueOf(matchId), result.name()));

        if (outcome.resolved().isEmpty() && !pending.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.<String, Object>of(
                    "error", "Round error",
                    "message", "No se pudo cerrar la fase: todos los partidos siguen pendientes "
                            + "(empate o puntos sin introducir)",
                    "resolved", outcome.resolved(),
                    "pending", pending));
        }
        String message = pending.isEmpty() ? "Fase cerrada" : "Fase cerrada parcialmente: hay partidos pendientes";
        return ResponseEntity.ok(Map.<String, Object>of(
                "message", message,
                "resolved", outcome.resolved(),
                "pending", pending));
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status).body(Map.<String, Object>of("error", error, "message", message));
    }
}
