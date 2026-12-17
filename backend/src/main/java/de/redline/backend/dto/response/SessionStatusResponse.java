package de.redline.backend.dto.response;

import java.time.LocalDateTime;

public record SessionStatusResponse(
    Long sessionId,
    String sessionToken,
    Long customerId,
    String tenantSlug,
    String status,
    LocalDateTime connectedAt,
    LocalDateTime disconnectedAt
) {}