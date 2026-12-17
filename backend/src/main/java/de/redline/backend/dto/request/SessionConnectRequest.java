package de.redline.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SessionConnectRequest(
    @NotNull Long customerId,
    @NotBlank String tenantSlug,
    String clientInfo
) {}