package de.redline.backend.service.generator;

import de.redline.backend.entity.auth.PermissionEntity;
import de.redline.backend.entity.booking.ExtraServiceEntity;
import de.redline.backend.entity.config.AppConfigBundleEntity;
import de.redline.backend.entity.config.AppConfigItemEntity;
import de.redline.backend.entity.customer.LoyaltyTierEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.fleet.VehicleEquipmentTypeEntity;
import de.redline.backend.repository.auth.PermissionRepository;
import de.redline.backend.repository.booking.ExtraServiceRepository;
import de.redline.backend.repository.config.AppConfigBundleRepository;
import de.redline.backend.repository.config.AppConfigItemRepository;
import de.redline.backend.repository.customer.LoyaltyTierRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRepository;
import de.redline.backend.repository.fleet.VehicleEquipmentTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GlobalReferenceDataGenerator {

  private final VehicleCategoryRepository vehicleCategoryRepository;
  private final VehicleEquipmentTypeRepository vehicleEquipmentTypeRepository;
  private final LoyaltyTierRepository loyaltyTierRepository;
  private final ExtraServiceRepository extraServiceRepository;
  private final PermissionRepository permissionRepository;
  private final AppConfigBundleRepository appConfigBundleRepository;
  private final AppConfigItemRepository appConfigItemRepository;

  public List<VehicleCategoryEntity> getOrCreateCategories() {
    if (vehicleCategoryRepository.count() > 0) {
      return vehicleCategoryRepository.findAll();
    }
    String[][] defs = {
        {"ECONOMY",  "Economy",  "1"}, {"COMPACT",  "Compact",  "2"},
        {"STANDARD", "Standard", "3"}, {"PREMIUM",  "Premium",  "4"},
        {"LUXURY",   "Luxury",   "5"}, {"SUV",      "SUV",      "6"},
        {"VAN",      "Van",      "7"}
    };
    List<VehicleCategoryEntity> result = new ArrayList<>();
    for (String[] d : defs) {
      result.add(vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
          .code(d[0]).name(d[1]).sortOrder(Integer.parseInt(d[2]))
          .minAgeYears(21).requiresDepositEur(new BigDecimal("200.00")).build()));
    }
    return result;
  }

  public List<VehicleEquipmentTypeEntity> getOrCreateEquipmentTypes() {
    if (vehicleEquipmentTypeRepository.count() > 0) {
      return vehicleEquipmentTypeRepository.findAll();
    }
    String[][] defs = {
        {"NAVIGATION",      "Navigation System",    "TECH"},
        {"SUNROOF",         "Sunroof",              "COMFORT"},
        {"REAR_CAMERA",     "Rear Camera",          "SAFETY"},
        {"CLIMATE",         "Climate Control",      "COMFORT"},
        {"BLIND_SPOT",      "Blind Spot Detection", "SAFETY"},
        {"PARKING_SENSORS", "Parking Sensors",      "SAFETY"},
        {"LEATHER_SEATS",   "Leather Seats",        "COMFORT"},
        {"HEATED_SEATS",    "Heated Seats",         "COMFORT"},
        {"KEYLESS_ENTRY",   "Keyless Entry",        "TECH"},
        {"DASH_CAM",        "Dashboard Camera",     "SAFETY"}
    };
    List<VehicleEquipmentTypeEntity> result = new ArrayList<>();
    for (int i = 0; i < defs.length; i++) {
      result.add(vehicleEquipmentTypeRepository.save(VehicleEquipmentTypeEntity.builder()
          .code(defs[i][0]).name(defs[i][1]).category(defs[i][2])
          .searchable(true).sortOrder(i + 1).build()));
    }
    return result;
  }

  public List<LoyaltyTierEntity> getOrCreateLoyaltyTiers() {
    if (loyaltyTierRepository.count() > 0) {
      return loyaltyTierRepository.findAll();
    }
    return List.of(
        loyaltyTierRepository.save(LoyaltyTierEntity.builder().name("BRONZE")
            .minBookings(1).minSpendingEur(BigDecimal.ZERO)
            .discountPct(new BigDecimal("2.00"))
            .prioritySupport(false).freeUpgrades(false).build()),
        loyaltyTierRepository.save(LoyaltyTierEntity.builder().name("SILVER")
            .minBookings(5).minSpendingEur(new BigDecimal("500.00"))
            .discountPct(new BigDecimal("5.00"))
            .prioritySupport(false).freeUpgrades(false).build()),
        loyaltyTierRepository.save(LoyaltyTierEntity.builder().name("GOLD")
            .minBookings(20).minSpendingEur(new BigDecimal("2000.00"))
            .discountPct(new BigDecimal("10.00"))
            .prioritySupport(true).freeUpgrades(false).build()),
        loyaltyTierRepository.save(LoyaltyTierEntity.builder().name("PLATINUM")
            .minBookings(50).minSpendingEur(new BigDecimal("5000.00"))
            .discountPct(new BigDecimal("15.00"))
            .prioritySupport(true).freeUpgrades(true).build())
    );
  }

  public List<ExtraServiceEntity> getOrCreateExtraServices() {
    if (extraServiceRepository.count() > 0) {
      return extraServiceRepository.findAll();
    }
    String[][] defs = {
        {"GPS",             "GPS Navigation",      "5.99",  "false"},
        {"CHILD_SEAT",      "Child Seat",          "3.50",  "false"},
        {"WIFI",            "Wi-Fi Hotspot",       "4.99",  "false"},
        {"ROOF_RACK",       "Roof Rack",           "7.00",  "false"},
        {"SKI_RACK",        "Ski Rack",            "8.00",  "false"},
        {"FULL_INSURANCE",  "Full Insurance",      "19.99", "true"},
        {"THEFT_PROTECT",   "Theft Protection",    "9.99",  "true"},
        {"ROADSIDE_ASSIST", "Roadside Assistance", "5.00",  "true"}
    };
    List<ExtraServiceEntity> result = new ArrayList<>();
    for (int i = 0; i < defs.length; i++) {
      result.add(extraServiceRepository.save(ExtraServiceEntity.builder()
          .code(defs[i][0]).name(defs[i][1])
          .pricePerDayEur(new BigDecimal(defs[i][2]))
          .insurance(Boolean.parseBoolean(defs[i][3]))
          .sortOrder(i + 1).build()));
    }
    return result;
  }

  public List<PermissionEntity> getOrCreatePermissions() {
    if (permissionRepository.count() > 0) {
      return permissionRepository.findAll();
    }
    String[][] defs = {
        {"BOOKING_READ",    "BOOKING"}, {"BOOKING_CREATE",   "BOOKING"},
        {"BOOKING_CANCEL",  "BOOKING"}, {"VEHICLE_READ",     "VEHICLE"},
        {"VEHICLE_MANAGE",  "VEHICLE"}, {"CUSTOMER_READ",    "CUSTOMER"},
        {"CUSTOMER_MANAGE", "CUSTOMER"}, {"REPORT_VIEW",     "REPORT"},
        {"ADMIN_USER",      "ADMIN"},   {"ADMIN_CONFIG",     "ADMIN"}
    };
    List<PermissionEntity> result = new ArrayList<>();
    for (String[] d : defs) {
      result.add(permissionRepository.save(PermissionEntity.builder()
          .name(d[0]).category(d[1]).build()));
    }
    return result;
  }

  public void initAppConfig() {
    if (appConfigBundleRepository.findByBundleKey("system.features").isPresent()) {
      return;
    }
    AppConfigBundleEntity bundle = appConfigBundleRepository.save(
        AppConfigBundleEntity.builder()
            .bundleKey("system.features")
            .description("System-wide feature flags")
            .build());
    appConfigItemRepository.save(AppConfigItemEntity.builder()
        .bundle(bundle).itemKey("generator.enabled").itemValue("true")
        .description("Is the data generator active").publiclyAccessible(false).build());
    appConfigItemRepository.save(AppConfigItemEntity.builder()
        .bundle(bundle).itemKey("app.version").itemValue("0.3.0")
        .description("Current application version").publiclyAccessible(true).build());
  }
}
