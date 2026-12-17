package de.redline.backend.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(AiServiceException.class)
  public ResponseEntity<Map<String, Object>> handleAiServiceException(AiServiceException ex) {
    log.error("AI-Service Fehler: {}", ex.getMessage(), ex);
    return ResponseEntity
        .status(HttpStatus.SERVICE_UNAVAILABLE)
        .body(Map.of(
            "status", 503,
            "error", "AI_SERVICE_UNAVAILABLE",
            "message", ex.getMessage(),
            "timestamp", Instant.now().toString()
        ));
  }

  @ExceptionHandler({
      TenantNotFoundException.class,
      VehicleCategoryNotFoundException.class,
      CustomerNotFoundException.class,
      RentalStationNotFoundException.class,
      SessionNotFoundException.class,
      TestRunNotFoundException.class
  })
  public ResponseEntity<Map<String, Object>> handleNotFoundException(RuntimeException ex) {
    log.warn("Ressource nicht gefunden: {}", ex.getMessage());
    return ResponseEntity
        .status(HttpStatus.NOT_FOUND)
        .body(Map.of(
            "status", 404,
            "error", "NOT_FOUND",
            "message", ex.getMessage(),
            "timestamp", Instant.now().toString()
        ));
  }


  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleValidationException(
      MethodArgumentNotValidException ex) {
    String errors = ex.getBindingResult().getFieldErrors().stream()
        .map(e -> e.getField() + ": " + e.getDefaultMessage())
        .collect(Collectors.joining(", "));
    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(Map.of(
            "status", 400,
            "error", "VALIDATION_FAILED",
            "message", errors,
            "timestamp", Instant.now().toString()
        ));
  }
}
