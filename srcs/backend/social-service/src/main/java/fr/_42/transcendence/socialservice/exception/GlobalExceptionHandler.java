package fr._42.transcendence.socialservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCredentialsException(InvalidCredentialsException ex) {
        return  ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "error", "INVALID_CREDENTIALS",
                "message", ex.getMessage()
        ));
    }

	@ExceptionHandler(TournamentNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleTournametNotFoundException(RuntimeException ex)
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
					"error", "Tournament error",
					"message", ex.getMessage()
					));
	}

	@ExceptionHandler({UserIsAlreadyJoinedException.class,
						CapacityIsFullException.class})
	public ResponseEntity<Map<String, String>> handleUserIsAlreadyJoinException(RuntimeException ex)
	{
		return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
					"error", "Join tournament error",
					"message", ex.getMessage()
					));
	}

	@ExceptionHandler({TournamentAlreadyStartedException.class,
						InvalidData.class,
						InscriptionClosedException.class})
	public ResponseEntity<Map<String, String>>	handleTournamentAlreadyStartedException(RuntimeException ex)
	{
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
					"error","Tournament data error",
					"message", ex.getMessage()
					));
	}

}
