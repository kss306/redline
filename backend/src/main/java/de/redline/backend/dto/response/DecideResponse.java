package de.redline.backend.dto.response;

import java.util.Map;

public record DecideResponse(
    Map<String, Object> answers,
    String modelUsed
) {}