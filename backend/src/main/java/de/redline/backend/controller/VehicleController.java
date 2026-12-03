package de.redline.backend.controller;

import de.redline.backend.dto.response.VehicleResponse;
import de.redline.backend.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

  private final VehicleService vehicleService;

  @Operation(
      summary = "Fahrzeuge suchen",
      description = "Gibt Fahrzeuge eines Tenants zurück, optional gefiltert nach Status und Kategorie"
  )
  @ApiResponse(responseCode = "200", description = "Ergebnisliste (kann leer sein)")
  @ApiResponse(responseCode = "400", description = "tenantSlug fehlt")
  @ApiResponse(responseCode = "404", description = "Tenant oder Kategorie nicht gefunden")
  @GetMapping
  public ResponseEntity<List<VehicleResponse>> searchVehicles(
      @Parameter(description = "Tenant-Slug", required = true, example = "redline-central")
      @RequestParam String tenantSlug,

      @Parameter(description = "Status-Filter", example = "AVAILABLE")
      @RequestParam(required = false) String status,

      @Parameter(description = "Kategorie-Code-Filter", example = "PREMIUM")
      @RequestParam(required = false) String category
  ) {
    return ResponseEntity.ok(vehicleService.searchVehicles(tenantSlug, status, category));
  }
}