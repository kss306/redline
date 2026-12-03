package de.redline.backend.dto.external;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public record AiDecisionResponseDto(
    Map<String, Object> answers,
    @JsonProperty("model_used") String modelUsed
) {}