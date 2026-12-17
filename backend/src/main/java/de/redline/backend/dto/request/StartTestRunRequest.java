package de.redline.backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record StartTestRunRequest(
    @NotBlank String tenantSlug,
    @Min(1) @Max(5000) int sessionCount,
    @Min(1) @Max(500) int concurrency
) {}