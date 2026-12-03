package de.redline.backend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "Anfrage zum Anlegen einer neuen Buchung")
public record CreateBookingRequest(
    @NotBlank
    @Schema(description = "Tenant-Slug", example = "redline-central")
    String tenantSlug,

    @NotNull
    @Schema(description = "Kunden-ID")
    Long customerId,

    @NotBlank
    @Schema(description = "Kategorie-Code", example = "PREMIUM")
    String categoryCode,

    @NotBlank
    @Schema(description = "Code der Abholstation", example = "MUC-AIRPORT")
    String pickupStationCode,

    @NotBlank
    @Schema(description = "Code der Rückgabestation", example = "MUC-AIRPORT")
    String returnStationCode,

    @NotNull
    @Schema(description = "Geplanter Abholzeitpunkt")
    LocalDateTime scheduledPickupAt,

    @Schema(description = "Geplanter Rückgabezeitpunkt (optional)")
    LocalDateTime scheduledReturnAt
) {}