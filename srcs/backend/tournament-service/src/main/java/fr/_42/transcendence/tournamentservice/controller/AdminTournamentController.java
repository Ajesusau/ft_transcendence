package fr._42.transcendence.tournamentservice.controller;

import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.PointsUpdateRequest;
import fr._42.transcendence.tournamentservice.service.TournamentPointsEditService;
import fr._42.transcendence.tournamentservice.service.TournamentPointsService;
import fr._42.transcendence.tournamentservice.service.TournamentResultService;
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

    public TournamentResultController(
            TournamentPointsService tournamentPointsService,
            TournamentPointsEditService pointsEditService,
            TournamentResultService tournamentResultService
    ) {
        this.tournamentPointsService = Objects.requireNonNull(tournamentPointsService);
        this.pointsEditService = Objects.requireNonNull(pointsEditService);
        this.tournamentResultService = Objects.requireNonNull(tournamentResultService);
    }

    @PostMapping("/{id}/matches/{matchId}/result")
    public ResponseEntity<Map<String, String>> registerResult(
            @PathVariable("id") long tournamentId,
            @PathVariable("matchId") long matchId
    ) {
        return switch (tournamentPointsService.registerResult(tournamentId, matchId)) {
            case RECORDED -> ResponseEntity.ok(Map.of("mensaje", "Resultado registrado"));
            case TOURNAMENT_NOT_FOUND -> error(HttpStatus.NOT_FOUND, "Torneo no encontrado");
            case MATCH_NOT_FOUND, NEXT_MATCH_NOT_FOUND -> error(HttpStatus.NOT_FOUND, "Partido no encontrado");
            case ALREADY_PLAYED -> error(HttpStatus.CONFLICT, "El partido ya se jugó");
            case NEXT_SLOT_OCCUPIED -> error(HttpStatus.CONFLICT, "El siguiente partido ya no admite cambios");
            case TIE -> error(HttpStatus.CONFLICT,
                    "Empate de puntos: cambia los puntos antes de jugar el partido");
            case NOT_READY_TO_PLAY -> error(HttpStatus.BAD_REQUEST, "El partido aún no tiene los dos participantes");
            case TOURNAMENT_NOT_STARTED -> error(HttpStatus.BAD_REQUEST, "El torneo no ha empezado");
            case TOURNAMENT_CANCELLED -> error(HttpStatus.CONFLICT, "El torneo está cancelado");
            case POINTS_PENDING -> error(HttpStatus.CONFLICT, "Puntos pendientes para uno o ambos participantes");
        };
    }

    @PutMapping("/{id}/points")
    public ResponseEntity<Map<String, Object>> updatePoints(
            @PathVariable("id") long tournamentId,
            @RequestBody PointsUpdateRequest request
    ) {
        TournamentPointsEditService.Outcome outcome =
                pointsEditService.updatePoints(tournamentId, request.round(), request.points());
        return switch (outcome.status()) {
            case UPDATED -> ResponseEntity.ok(Map.<String, Object>of("mensaje", "Puntos actualizados"));
            case TOURNAMENT_NOT_FOUND -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.<String, Object>of("error", "Torneo no encontrado"));
            case INVALID -> ResponseEntity.badRequest().body(Map.<String, Object>of(
                    "error", "Datos no válidos",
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
            case OK -> {
                Map<String, String> pending = new LinkedHashMap<>();
                outcome.pending().forEach((matchId, result) -> pending.put(String.valueOf(matchId), result.name()));
                yield ResponseEntity.ok(Map.<String, Object>of(
                        "mensaje", "Fase cerrada",
                        "resolved", outcome.resolved(),
                        "pending", pending));
            }
            case TOURNAMENT_NOT_FOUND -> errorBody(HttpStatus.NOT_FOUND, "Torneo no encontrado");
            case ROUND_NOT_FOUND -> errorBody(HttpStatus.NOT_FOUND, "Ronda no encontrada");
            case TOURNAMENT_NOT_STARTED -> errorBody(HttpStatus.BAD_REQUEST, "El torneo no ha empezado");
            case TOURNAMENT_CANCELLED -> errorBody(HttpStatus.CONFLICT, "El torneo está cancelado");
            case PREVIOUS_ROUND_OPEN -> errorBody(HttpStatus.CONFLICT, "La ronda anterior aún no está cerrada");
            case ROUND_ALREADY_CLOSED -> errorBody(HttpStatus.CONFLICT, "La ronda ya está cerrada");
        };
    }

    private ResponseEntity<Map<String, Object>> errorBody(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.<String, Object>of("error", message));
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}
