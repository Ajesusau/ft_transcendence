package fr._42.transcendence.socialservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex)
	{
		String message = ex.getBindingResult().getFieldErrors().stream()
				.findFirst()
				.map(err -> err.getField() + ": " + err.getDefaultMessage())
				.orElse("Datos inválidos");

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
				"message", "Falta el parámetro obligatorio: " + ex.getParameterName()
		));
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, String>> handleUnreadableBody(HttpMessageNotReadableException ex)
	{
		return ResponseEntity.badRequest().body(Map.of(
				"error", "INVALID_REQUEST_BODY",
				"message", "Cuerpo de la petición inválido o mal formado"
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

	@ExceptionHandler(FriendshipNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleFriendshipNotFoundException(FriendshipNotFoundException ex)
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
					"error", "FRIENDSHIP_NOT_FOUND",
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

	@ExceptionHandler(FriendshipAlreadyExistsException.class)
	public ResponseEntity<Map<String, String>> handleFriendshipAlreadyExists(FriendshipAlreadyExistsException ex)
	{
		return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
					"error", "FRIENDSHIP_ALREADY_EXISTS",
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
