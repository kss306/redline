package de.redline.backend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

public record DecideRequest(
    @Schema(description = "Freitext-Beschreibung des Sachverhalts", example = "3 Personen, 2 Koffer, 500 km")
    String state,

    @Schema(description = "Laya-Fragen: type=choice|score|noul, instructions, criteria",
        example = """
                        {"kategorie": {"type": "choice", "instructions": "Welche Kategorie?",
                        "criteria": {"suv": "viel Platz", "kombi": "Familie"}}}
                        """)
    Map<String, Object> questions
) {}