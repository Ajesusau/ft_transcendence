package fr._42.transcendence.tournamentservice.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex)
	{
		String message = ex.getBindingResult().getFieldErrors().stream()
				.findFirst()
				.map(err -> err.getField() + ": " + err.getDefaultMessage())
				.orElse("Invalid data");

		return ResponseEntity.badRequest().body(Map.of(
				"error", "VALIDATION_ERROR",
				"message", message
		));
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<Map<String, String>> handleMissingParam(MissingServletRequestParameterException ex)
	{
		return ResponseEntity.badRequest().body(Map.of(
				"error", "MISSING_PARAMETER",
				"message", "Missing required parameter: " + ex.getParameterName()
		));
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, String>> handleUnreadableBody(HttpMessageNotReadableException ex)
	{
		return ResponseEntity.badRequest().body(Map.of(
				"error", "INVALID_REQUEST_BODY",
				"message", "Invalid or malformed request body"
		));
	}

	@ExceptionHandler(InscriptionNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleTournametNotFoundException(RuntimeException ex)
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
					"error", "TOURNAMENT_NOT_FOUND",
					"message", ex.getMessage()
					));
	}

	@ExceptionHandler({UserIsAlreadyJoinedException.class,
						CapacityIsFullException.class})
	public ResponseEntity<Map<String, String>> handleUserIsAlreadyJoinException(RuntimeException ex)
	{
		return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
					"error", "TOURNAMENT_JOIN_CONFLICT",
					"message", ex.getMessage()
					));
	}

	@ExceptionHandler({InscriptionAlreadyStartedException.class,
						InvalidData.class,
						InscriptionClosedException.class})
	public ResponseEntity<Map<String, String>>	handleTournamentAlreadyStartedException(RuntimeException ex)
	{
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
					"error", "INVALID_TOURNAMENT_DATA",
					"message", ex.getMessage()
					));
	}
}
