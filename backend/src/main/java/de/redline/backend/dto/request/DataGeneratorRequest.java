package de.redline.backend.dto.request;

public record DataGeneratorRequest(
        int vehiclesPerTenant,
        int customersPerTenant,
        int bookingsPerTenant,
        boolean resetFirst
) {

    public DataGeneratorRequest {
        if (vehiclesPerTenant < 1) throw new IllegalArgumentException("vehiclesPerTenant must be >= 1");
        if (customersPerTenant < 1) throw new IllegalArgumentException("customersPerTenant must be >= 1");
        if (bookingsPerTenant < 0) throw new IllegalArgumentException("bookingsPerTenant must be >= 0");
    }

    public static DataGeneratorRequest defaults() {
        return new DataGeneratorRequest(100, 100, 50, false);
    }
}
