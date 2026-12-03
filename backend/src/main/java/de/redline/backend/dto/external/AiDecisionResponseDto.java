package de.redline.backend.dto.external;

import java.util.Map;

public record AiDecisionResponseDto(
    Map<String, Object> answers,
    String modelUsed
) {}