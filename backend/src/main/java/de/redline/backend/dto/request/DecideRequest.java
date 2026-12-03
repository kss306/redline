package de.redline.backend.dto.request;

import java.util.Map;

public record DecideRequest(
    String state,
    Map<String, Object> questions
) {}