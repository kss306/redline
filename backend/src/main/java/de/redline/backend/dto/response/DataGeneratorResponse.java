package de.redline.backend.dto.response;

public record DataGeneratorResponse(
        int tenantsCreated,
        int makesCreated,
        int modelsCreated,
        int categoriesCreated,
        int stationsCreated,
        int usersCreated,
        int customersCreated,
        int vehiclesCreated,
        int bookingsCreated,
        int totalRecordsCreated,
        long durationMs
) {

    public static DataGeneratorResponse of(
            int tenants, int makes, int models, int categories,
            int stations, int users, int customers, int vehicles,
            int bookings, long durationMs
    ) {
        int total = tenants + makes + models + categories + stations
                + users + customers + vehicles + bookings;
        return new DataGeneratorResponse(
                tenants, makes, models, categories, stations,
                users, customers, vehicles, bookings, total, durationMs
        );
    }
}
