package fr._42.transcendence.tournamentservice.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.HttpStatus;

import fr._42.transcendence.tournamentservice.service.TournamentReadService.TournamentNotFoundException;

import java.util.Map;

@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(TournamentNotFoundException.class)
        public ResponseEntity<Map<String, String>> handleTournamentNotFoundException(TournamentNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "Torneo no encontrado",
                    "mensaje", ex.getMessage()
            ));
        }
}
