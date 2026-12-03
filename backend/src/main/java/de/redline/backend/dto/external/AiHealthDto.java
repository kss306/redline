package de.redline.backend.dto.external;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AiHealthDto(
    String status,
    @JsonProperty("model_loaded") boolean modelLoaded,
    String version
) {}