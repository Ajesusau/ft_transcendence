package fr._42.transcendence.userservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.util.Map;

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleUserAlreadyExists(UserAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "error", "Conflicto de registro",
                "mensaje", ex.getMessage()
        ));
    }

    @ExceptionHandler(FileUploadFailedException.class)
    public ResponseEntity<Map<String, String>> handleUserAlreadyExists(FileUploadFailedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "error", "Can not upload that file",
                "message", ex.getMessage()
        ));
    }

	@ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleUserAlreadyExists(FileNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "error", "File Not found",
                "message", ex.getMessage()
        ));
    }


    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCredentialsException(InvalidCredentialsException ex) {
        return  ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "error", "Error de logueo",
                "mensaje", ex.getMessage()
        ));
    }

}
