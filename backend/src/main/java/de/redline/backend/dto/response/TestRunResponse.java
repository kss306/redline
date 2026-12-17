package de.redline.backend.dto.response;

import java.time.LocalDateTime;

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
    LocalDateTime completedAt
) {}