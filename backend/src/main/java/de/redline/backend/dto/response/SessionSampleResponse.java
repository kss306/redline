package de.redline.backend.dto.response;

public record SessionSampleResponse(
    int sessionIndex,
    long startMs,
    long durationMs,
    boolean success
) {}
