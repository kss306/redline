package de.redline.backend.controller;

import de.redline.backend.dto.request.DataGeneratorRequest;
import de.redline.backend.dto.response.DataGeneratorResponse;
import de.redline.backend.service.DataGeneratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/generator")
@RequiredArgsConstructor
@Tag(name = "Data Generator", description = "Testdaten für Last-Tests generieren")
public class DataGeneratorController {

  private final DataGeneratorService dataGeneratorService;

  @PostMapping("/run")
  @Operation(
      summary = "Testdaten generieren",
      description = "Generiert eine konfigurierbare Menge Testdaten über alle Tenants. "
          + "Mit resetFirst=true werden alle vorhandenen Daten vorher gelöscht."
  )
  public ResponseEntity<DataGeneratorResponse> run(
      @Valid @RequestBody DataGeneratorRequest request) {
    DataGeneratorResponse response = dataGeneratorService.generate(request);
    return ResponseEntity.ok(response);
  }
}
