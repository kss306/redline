package de.redline.backend.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record TestRunResponse(
    Long testRunId,
    String tenantSlug,
    String status,
    int requestedSessions,
    int concurrency,
    int successCount,
    int errorCount,
    Long durationMs,
    Double throughputPerSecond,
    LocalDateTime startedAt,
    LocalDateTime completedAt,
    Long p50Ms,
    Long p95Ms,
    Long p99Ms,
    Long p999Ms,
    Long minMs,
    Long maxMs,
    Double avgMs,
    Double stdDevMs,
    List<SessionSampleResponse> sessionSamples
) {}
