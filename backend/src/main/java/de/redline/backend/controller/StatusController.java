package de.redline.backend.controller;

import de.redline.backend.dto.external.AiHealthDto;
import de.redline.backend.service.StatusService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StatusController {

  private final StatusService statusService;

  @Operation(summary = "System Status", description = "Gibt den Health-Status des AI-Service zurück")
  @GetMapping("/status")
  public ResponseEntity<AiHealthDto> status() {
    return ResponseEntity.ok(statusService.getAiServiceHealth());
  }
}
