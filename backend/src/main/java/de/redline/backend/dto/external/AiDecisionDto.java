package de.redline.backend.dto.external;

import java.util.Map;

public record AiDecisionDto(
    String state,
    Map<String, Object> questions
) {}