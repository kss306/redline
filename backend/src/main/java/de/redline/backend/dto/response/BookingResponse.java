package de.redline.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Buchungsdetails")
public record BookingResponse(
    @Schema(description = "Interne ID") Long id,
    @Schema(description = "Buchungsreferenz", example = "RL-2026-A1B2C3D4") String bookingRef,
    @Schema(description = "Buchungsstatus", example = "CONFIRMED") String bookingStatus,
    @Schema(description = "Kunden-ID") Long customerId,
    @Schema(description = "Kundenname", example = "Max Mustermann") String customerName,
    @Schema(description = "Kategorie-Code", example = "PREMIUM") String categoryCode,
    @Schema(description = "Abholstation", example = "MUC-AIRPORT") String pickupStationCode,
    @Schema(description = "Rückgabestation", example = "MUC-AIRPORT") String returnStationCode,
    @Schema(description = "Geplante Abholung") LocalDateTime scheduledPickupAt,
    @Schema(description = "Geplante Rückgabe") LocalDateTime scheduledReturnAt,
    @Schema(description = "Gesamtbetrag in EUR") BigDecimal totalAmountEur
) {}