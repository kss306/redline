package de.redline.backend.dto.external;

public record AiHealthDto(
    String status,
    boolean modelLoaded,
    String version
) {}