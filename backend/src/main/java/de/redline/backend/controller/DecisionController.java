package de.redline.backend.controller;

import de.redline.backend.dto.request.DecideRequest;
import de.redline.backend.dto.response.DecideResponse;
import de.redline.backend.service.DecisionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DecisionController {

  private final DecisionService decisionService;

  @Operation(
      summary = "Laya Decision",
      description = "Sendet einen State mit Fragen an den AI-Service und gibt strukturierte Laya-Entscheidungen zurück"
  )
  @ApiResponse(responseCode = "200", description = "Entscheidung erfolgreich")
  @ApiResponse(responseCode = "503", description = "AI-Service nicht erreichbar")
  @PostMapping("/decide")
  public ResponseEntity<DecideResponse> decide(@RequestBody DecideRequest request) {
    return ResponseEntity.ok(decisionService.decide(request));
  }
}
