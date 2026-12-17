package de.redline.backend.controller;

import de.redline.backend.dto.request.StartTestRunRequest;
import de.redline.backend.dto.response.TestRunResponse;
import de.redline.backend.service.LoadTestService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/testrun")
@RequiredArgsConstructor
public class TestRunController {

  private final LoadTestService loadTestService;

  @PostMapping
  @Operation(summary = "Load Test starten",
      description = "Öffnet N Sessions gleichzeitig und gibt Throughput-Metriken zurück")
  public ResponseEntity<TestRunResponse> startTestRun(
      @Valid @RequestBody StartTestRunRequest request) {
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(loadTestService.startTestRun(request));
  }

  @GetMapping
  @Operation(summary = "Letzte 20 Test-Runs abrufen")
  public ResponseEntity<List<TestRunResponse>> getRecentTestRuns() {
    return ResponseEntity.ok(loadTestService.getRecentTestRuns());
  }

  @GetMapping("/{id}")
  @Operation(summary = "Test-Run mit Session-Daten abrufen")
  public ResponseEntity<TestRunResponse> getTestRun(@PathVariable Long id) {
    return ResponseEntity.ok(loadTestService.getTestRun(id));
  }
}
