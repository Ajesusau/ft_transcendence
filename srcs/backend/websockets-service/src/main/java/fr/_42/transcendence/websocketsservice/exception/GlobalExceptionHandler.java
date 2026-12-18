package fr._42.transcendence.websocketsservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
class GlobalExceptionHandler {

	@ExceptionHandler(InvalidData.class)
	public ResponseEntity<Map<String, String>> handleInvalidData(InvalidData ex)
	{
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
					"error", "Invalid data",
					"message", ex.getMessage()
					));
	}

}
