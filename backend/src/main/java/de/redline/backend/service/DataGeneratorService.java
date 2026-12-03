package de.redline.backend.service;

import de.redline.backend.dto.request.DataGeneratorRequest;
import de.redline.backend.dto.response.DataGeneratorResponse;
import de.redline.backend.entity.auth.PermissionEntity;
import de.redline.backend.entity.auth.RoleEntity;
import de.redline.backend.entity.booking.ExtraServiceEntity;
import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.customer.LoyaltyTierEntity;
import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.service.generator.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataGeneratorService {

  private final GeneratorResetService resetService;
  private final GlobalReferenceDataGenerator globalReferenceData;
  private final TenantSetupGenerator tenantSetup;
  private final AuthDataGenerator authData;
  private final CustomerDataGenerator customerData;
  private final VehicleFleetDataGenerator vehicleFleet;
  private final BookingDataGenerator bookingData;

  @Transactional
  public DataGeneratorResponse generate(DataGeneratorRequest request) {
    long start = System.currentTimeMillis();
    log.info("Starting data generation: {}", request);

    if (request.resetFirst()) {
      resetService.resetAll();
    }

    // Global (tenant-independent) seed data
    globalReferenceData.initAppConfig();
    List<LoyaltyTierEntity> loyaltyTiers   = globalReferenceData.getOrCreateLoyaltyTiers();
    List<ExtraServiceEntity> extraServices = globalReferenceData.getOrCreateExtraServices();
    List<PermissionEntity> permissions     = globalReferenceData.getOrCreatePermissions();
    List<VehicleCategoryEntity> categories = globalReferenceData.getOrCreateCategories();
    globalReferenceData.getOrCreateEquipmentTypes();

    // Per-tenant data
    List<TenantEntity> tenants = tenantSetup.getOrCreateTenants();
    int totalCustomers = 0, totalVehicles = 0, totalBookings = 0;

    for (TenantEntity tenant : tenants) {
      tenantSetup.setupTenantReferenceData(tenant, categories);

      List<RoleEntity> roles = authData.getOrCreateRoles(tenant, permissions);
      authData.getOrCreateUsers(tenant, roles);

      List<CustomerEntity> customers = customerData.getOrCreateCustomers(
          tenant, loyaltyTiers, request.customersPerTenant());
      totalCustomers += customers.size();

      List<FleetVehicleEntity> vehicles = vehicleFleet.getOrCreateVehicles(
          tenant, request.vehiclesPerTenant());
      totalVehicles += vehicles.size();

      int bookings = bookingData.createBookings(
          tenant, customers, vehicles, extraServices, request.bookingsPerTenant());
      totalBookings += bookings;
    }

    long duration = System.currentTimeMillis() - start;
    log.info("Data generation complete in {}ms", duration);

    return DataGeneratorResponse.of(
        tenants.size(),
        tenants.size() * 5,
        tenants.size() * 20,
        categories.size(),
        tenants.size() * 10,
        tenants.size() * 4,
        totalCustomers,
        totalVehicles,
        totalBookings,
        duration
    );
  }
}
