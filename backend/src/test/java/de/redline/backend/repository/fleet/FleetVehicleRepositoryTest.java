package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.fleet.VehicleMakeEntity;
import de.redline.backend.entity.fleet.VehicleModelEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.booking.RentalStationRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class FleetVehicleRepositoryTest extends AbstractRepositoryTest {

  @Autowired private FleetVehicleRepository fleetVehicleRepository;
  @Autowired private TenantRepository tenantRepository;
  @Autowired private VehicleMakeRepository vehicleMakeRepository;
  @Autowired private VehicleModelRepository vehicleModelRepository;
  @Autowired private VehicleCategoryRepository vehicleCategoryRepository;
  @Autowired private RentalStationRepository rentalStationRepository;

  private TenantEntity tenant;
  private VehicleMakeEntity make;
  private VehicleModelEntity model;
  private VehicleCategoryEntity categoryPremium;
  private VehicleCategoryEntity categoryEconomy;
  private RentalStationEntity station;

  @BeforeEach
  void setUp() {
    tenant = tenantRepository.save(TenantEntity.builder()
        .name("Redline Germany GmbH").slug("redline-de").build());
    make = vehicleMakeRepository.save(VehicleMakeEntity.builder()
        .tenant(tenant).code("NEXON").name("Nexon Motors").build());
    model = vehicleModelRepository.save(VehicleModelEntity.builder()
        .make(make).code("CRUISER").name("Cruiser").bodyStyle("SEDAN").modelYearFrom(2022).build());
    categoryPremium = vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
        .code("PREMIUM").name("Premium").sortOrder(3).build());
    categoryEconomy = vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
        .code("ECONOMY").name("Economy").sortOrder(1).build());
    station = rentalStationRepository.save(RentalStationEntity.builder()
        .tenant(tenant).code("MUC-AIRPORT").name("Munich Airport")
        .city("Munich").countryCode("DEU").airport(true).build());
  }

  @Test
  void shouldPersistAndRetrieveFleetVehicle() {
    FleetVehicleEntity vehicle = FleetVehicleEntity.builder()
        .tenant(tenant)
        .vin("TESTCAR0000012345")
        .make(make)
        .model(model)
        .category(categoryPremium)
        .homeStation(station)
        .registrationPlate("T-RL-1234")
        .registrationCountry("DEU")
        .registrationDate(LocalDate.of(2022, 6, 1))
        .modelYear(2022)
        .colorCode("W01")
        .colorName("Pearl White")
        .fuelType("PETROL")
        .transmission("AUTOMATIC")
        .driveType("RWD")
        .enginePowerKw((short) 190)
        .doorCount((short) 4)
        .seatCount((short) 5)
        .currentStatus("AVAILABLE")
        .currentMileageKm(15000)
        .fuelLevelPct((short) 80)
        .damageGrade('A')
        .acquisitionPriceEur(new BigDecimal("58000.00"))
        .build();

    FleetVehicleEntity saved = fleetVehicleRepository.save(vehicle);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getVin()).isEqualTo("TESTCAR0000012345");
    assertThat(saved.getCurrentStatus()).isEqualTo("AVAILABLE");
    assertThat(saved.getMake().getCode()).isEqualTo("NEXON");
    assertThat(saved.getCategory().getCode()).isEqualTo("PREMIUM");
  }

  @Test
  void shouldFindByTenantAndVin() {
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("TESTCAR00000ABCDE").make(make).model(model)
        .category(categoryPremium).homeStation(station)
        .currentStatus("AVAILABLE").build());

    assertThat(fleetVehicleRepository.findByTenantAndVin(tenant, "TESTCAR00000ABCDE")).isPresent();
    assertThat(fleetVehicleRepository.findByTenantAndVin(tenant, "UNKNOWN_VIN_12345")).isEmpty();
  }

  @Test
  void shouldFindByTenantAndCurrentStatus() {
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000001").make(make).model(model)
        .category(categoryPremium).homeStation(station).currentStatus("AVAILABLE").build());
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000002").make(make).model(model)
        .category(categoryPremium).homeStation(station).currentStatus("AVAILABLE").build());
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000003").make(make).model(model)
        .category(categoryPremium).homeStation(station).currentStatus("IN_USE").build());

    assertThat(fleetVehicleRepository.findByTenantAndCurrentStatus(tenant, "AVAILABLE")).hasSize(2);
    assertThat(fleetVehicleRepository.findByTenantAndCurrentStatus(tenant, "IN_USE")).hasSize(1);
    assertThat(fleetVehicleRepository.findByTenantAndCurrentStatus(tenant, "MAINTENANCE")).isEmpty();
  }

  @Test
  void shouldFindByTenantAndCategory() {
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000004").make(make).model(model)
        .category(categoryPremium).homeStation(station).currentStatus("AVAILABLE").build());
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000005").make(make).model(model)
        .category(categoryEconomy).homeStation(station).currentStatus("AVAILABLE").build());

    assertThat(fleetVehicleRepository.findByTenantAndCategory(tenant, categoryPremium)).hasSize(1);
    assertThat(fleetVehicleRepository.findByTenantAndCategory(tenant, categoryEconomy)).hasSize(1);
  }

  @Test
  void shouldFindByTenantWithFilters_allFilters() {
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000010").make(make).model(model)
        .category(categoryPremium).homeStation(station).currentStatus("AVAILABLE").build());
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000011").make(make).model(model)
        .category(categoryEconomy).homeStation(station).currentStatus("AVAILABLE").build());
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000012").make(make).model(model)
        .category(categoryPremium).homeStation(station).currentStatus("IN_USE").build());

    var result = fleetVehicleRepository.findByTenantWithFilters(tenant, "AVAILABLE", categoryPremium);

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().getVin()).isEqualTo("VIN0000000000010");
  }

  @Test
  void shouldFindByTenantWithFilters_statusOnly() {
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000013").make(make).model(model)
        .category(categoryPremium).homeStation(station).currentStatus("AVAILABLE").build());
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000014").make(make).model(model)
        .category(categoryEconomy).homeStation(station).currentStatus("AVAILABLE").build());
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000015").make(make).model(model)
        .category(categoryPremium).homeStation(station).currentStatus("MAINTENANCE").build());

    var result = fleetVehicleRepository.findByTenantWithFilters(tenant, "AVAILABLE", null);

    assertThat(result).hasSize(2);
  }

  @Test
  void shouldFindByTenantWithFilters_noFilters() {
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000016").make(make).model(model)
        .category(categoryPremium).homeStation(station).currentStatus("AVAILABLE").build());
    fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000017").make(make).model(model)
        .category(categoryEconomy).homeStation(station).currentStatus("IN_USE").build());

    var result = fleetVehicleRepository.findByTenantWithFilters(tenant, null, null);

    assertThat(result).hasSize(2);
  }


  @Test
  void shouldUpdateStatus() {
    FleetVehicleEntity vehicle = fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("VIN0000000000006").make(make).model(model)
        .category(categoryPremium).homeStation(station).currentStatus("AVAILABLE").build());

    vehicle.setCurrentStatus("IN_USE");
    FleetVehicleEntity updated = fleetVehicleRepository.save(vehicle);

    assertThat(updated.getCurrentStatus()).isEqualTo("IN_USE");

    updated.setCurrentStatus("AVAILABLE");
    FleetVehicleEntity restored = fleetVehicleRepository.save(updated);
    assertThat(restored.getCurrentStatus()).isEqualTo("AVAILABLE");
  }
}