package de.redline.backend.dto.request;

import jakarta.validation.constraints.Min;

public record DataGeneratorRequest(
    @Min(value = 1, message = "vehiclesPerTenant muss mindestens 1 sein")
    int vehiclesPerTenant,
    @Min(value = 1, message = "customersPerTenant muss mindestens 1 sein")
    int customersPerTenant,
    @Min(value = 0, message = "bookingsPerTenant darf nicht negativ sein")
    int bookingsPerTenant,
    boolean resetFirst
) {

  public static DataGeneratorRequest defaults() {
    return new DataGeneratorRequest(100, 100, 50, false);
  }
}
