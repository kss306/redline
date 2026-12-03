package de.redline.backend.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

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
}
