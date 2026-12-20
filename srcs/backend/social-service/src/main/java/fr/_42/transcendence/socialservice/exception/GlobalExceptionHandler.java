package fr._42.transcendence.socialservice.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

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


	@ExceptionHandler(FriendshipNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleFriendshipNotFoundException(FriendshipNotFoundException ex)
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
					"error", "FRIENDSHIP_NOT_FOUND",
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

	@ExceptionHandler(InvalidData.class)
	public ResponseEntity<Map<String, String>> handleInvalidData(InvalidData ex)
	{
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
					"error", "INVALID_DATA",
					"message", ex.getMessage()
					));
	}

	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleUserNotFound(UserNotFoundException ex)
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
					"error", "USER_NOT_FOUND",
					"message", ex.getMessage()
					));
	}

	@ExceptionHandler(NotFriendsException.class)
	public ResponseEntity<Map<String, String>> handleNotFriends(NotFriendsException ex)
	{
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
				"error", "NOT_FRIENDS",
				"message", ex.getMessage()
		));
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<Map<String, String>> handleTypeMismatch(MethodArgumentTypeMismatchException ex)
	{
		return ResponseEntity.badRequest().body(Map.of(
				"error", "INVALID_PARAMETER",
				"message", "Valor inválido para el parámetro: " + ex.getName()
		));
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, String>> handleDataIntegrity(DataIntegrityViolationException ex)
	{
		return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
				"error", "DATA_CONFLICT",
				"message", "La operación entra en conflicto con datos existentes"
		));
	}

	@ExceptionHandler(RestClientException.class)
	public ResponseEntity<Map<String, String>> handleServiceUnavailable(RestClientException ex)
	{
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
					"error", "SERVICE_UNAVAILABLE",
					"message", "No se pudo verificar el usuario"
					));
	}

}
