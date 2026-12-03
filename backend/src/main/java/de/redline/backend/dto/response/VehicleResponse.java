package de.redline.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Fahrzeug aus der Flotte")
public record VehicleResponse(
    @Schema(description = "Interne ID") Long id,
    @Schema(description = "Vehicle Identification Number") String vin,
    @Schema(description = "Markenname", example = "Nexon Motors") String make,
    @Schema(description = "Modellname", example = "Cruiser") String model,
    @Schema(description = "Kategoriename", example = "Premium") String category,
    @Schema(description = "Kategorie-Code", example = "PREMIUM") String categoryCode,
    @Schema(description = "Aktueller Status", example = "AVAILABLE") String currentStatus,
    @Schema(description = "Kennzeichen", example = "M-RL-1234") String registrationPlate,
    @Schema(description = "Modelljahr", example = "2024") Integer modelYear,
    @Schema(description = "Farbe", example = "Pearl White") String colorName,
    @Schema(description = "Kraftstoffart", example = "PETROL") String fuelType,
    @Schema(description = "Getriebe", example = "AUTOMATIC") String transmission,
    @Schema(description = "Sitzplätze", example = "5") Short seatCount
) {}