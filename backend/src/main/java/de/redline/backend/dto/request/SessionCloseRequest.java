package de.redline.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SessionCloseRequest(
    @NotBlank String sessionToken
) {}