package de.redline.backend.service.generator;

import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.fleet.VehicleEquipmentAssignmentEntity;
import de.redline.backend.entity.fleet.VehicleEquipmentTypeEntity;
import de.redline.backend.entity.fleet.VehicleMakeEntity;
import de.redline.backend.entity.fleet.VehicleModelEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.booking.RentalStationRepository;
import de.redline.backend.repository.fleet.FleetVehicleRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRepository;
import de.redline.backend.repository.fleet.VehicleEquipmentAssignmentRepository;
import de.redline.backend.repository.fleet.VehicleEquipmentTypeRepository;
import de.redline.backend.repository.fleet.VehicleMakeRepository;
import de.redline.backend.repository.fleet.VehicleModelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static de.redline.backend.service.generator.GeneratorConstants.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleFleetDataGenerator {

  private final FleetVehicleRepository fleetVehicleRepository;
  private final VehicleMakeRepository vehicleMakeRepository;
  private final VehicleModelRepository vehicleModelRepository;
  private final VehicleCategoryRepository vehicleCategoryRepository;
  private final RentalStationRepository rentalStationRepository;
  private final VehicleEquipmentTypeRepository vehicleEquipmentTypeRepository;
  private final VehicleEquipmentAssignmentRepository vehicleEquipmentAssignmentRepository;

  public List<FleetVehicleEntity> getOrCreateVehicles(TenantEntity tenant, int count) {
    boolean hasVehicles =
        !fleetVehicleRepository.findByTenantAndCurrentStatus(tenant, "AVAILABLE").isEmpty()
            || !fleetVehicleRepository.findByTenantAndCurrentStatus(tenant, "IN_USE").isEmpty();
    if (hasVehicles) {
      return List.of();
    }
    List<VehicleMakeEntity> makes          = vehicleMakeRepository.findByTenant(tenant);
    List<VehicleCategoryEntity> categories = vehicleCategoryRepository.findAll();
    List<RentalStationEntity> stations     = rentalStationRepository.findByTenant(tenant);
    List<VehicleEquipmentTypeEntity> types = vehicleEquipmentTypeRepository.findAll();

    List<FleetVehicleEntity> vehicles = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      VehicleMakeEntity make        = makes.get(RNG.nextInt(makes.size()));
      List<VehicleModelEntity> models = vehicleModelRepository.findByMake(make);
      VehicleModelEntity model      = models.get(RNG.nextInt(models.size()));
      int colorIdx = RNG.nextInt(COLORS.length);

      FleetVehicleEntity vehicle = fleetVehicleRepository.save(FleetVehicleEntity.builder()
          .tenant(tenant)
          .vin(String.format("RL%s%013d", tenantPrefix(tenant), (long) i + 1))
          .make(make).model(model)
          .category(categories.get(RNG.nextInt(categories.size())))
          .homeStation(stations.get(RNG.nextInt(stations.size())))
          .registrationPlate(tenantPrefix(tenant) + "-RL-" + String.format("%04d", i + 1))
          .registrationCountry(tenant.getCountryCode())
          .registrationDate(LocalDate.of(
              2020 + RNG.nextInt(5), 1 + RNG.nextInt(12), 1 + RNG.nextInt(28)))
          .modelYear(2020 + RNG.nextInt(5))
          .colorCode(COLOR_CODES[colorIdx]).colorName(COLORS[colorIdx])
          .fuelType(FUEL_TYPES[RNG.nextInt(FUEL_TYPES.length)])
          .transmission(TRANSMISSIONS[RNG.nextInt(TRANSMISSIONS.length)])
          .driveType(DRIVE_TYPES[RNG.nextInt(DRIVE_TYPES.length)])
          .enginePowerKw((short) (100 + RNG.nextInt(200)))
          .doorCount((short) 4).seatCount((short) 5)
          .currentStatus(VEHICLE_STATUSES[RNG.nextInt(VEHICLE_STATUSES.length)])
          .currentMileageKm(RNG.nextInt(100_000))
          .fuelLevelPct((short) (20 + RNG.nextInt(80)))
          .damageGrade('A')
          .acquisitionPriceEur(new BigDecimal(25_000 + RNG.nextInt(75_000)))
          .build());

      assignEquipment(vehicle, types, tenant);
      vehicles.add(vehicle);
    }
    log.info("Created {} vehicles for tenant {}", vehicles.size(), tenant.getSlug());
    return vehicles;
  }

  private void assignEquipment(FleetVehicleEntity vehicle,
      List<VehicleEquipmentTypeEntity> allTypes, TenantEntity tenant) {
    int count = 3 + RNG.nextInt(5);
    List<VehicleEquipmentTypeEntity> shuffled = new ArrayList<>(allTypes);
    Collections.shuffle(shuffled, RNG);
    for (int e = 0; e < Math.min(count, shuffled.size()); e++) {
      vehicleEquipmentAssignmentRepository.save(VehicleEquipmentAssignmentEntity.builder()
          .vehicle(vehicle).equipmentType(shuffled.get(e)).tenant(tenant)
          .installedAt(vehicle.getRegistrationDate()).originalEquipment(true).build());
    }
  }
}
