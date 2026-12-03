package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.fleet.MaintenanceScheduleEntity;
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

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class MaintenanceScheduleRepositoryTest extends AbstractRepositoryTest {

    @Autowired private MaintenanceScheduleRepository maintenanceScheduleRepository;
    @Autowired private FleetVehicleRepository fleetVehicleRepository;
    @Autowired private TenantRepository tenantRepository;
    @Autowired private VehicleCategoryRepository vehicleCategoryRepository;
    @Autowired private RentalStationRepository rentalStationRepository;
    @Autowired private VehicleMakeRepository vehicleMakeRepository;
    @Autowired private VehicleModelRepository vehicleModelRepository;

    private TenantEntity tenant;
    private FleetVehicleEntity vehicle;
    private RentalStationEntity station;

    @BeforeEach
    void setUp() {
        tenant = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());
        VehicleCategoryEntity category = vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
                .code("ECONOMY").name("Economy").sortOrder(1).build());
        station = rentalStationRepository.save(RentalStationEntity.builder()
                .tenant(tenant).code("MUC").name("Munich").city("Munich").countryCode("DEU").airport(false).build());
        VehicleMakeEntity make = vehicleMakeRepository.save(VehicleMakeEntity.builder()
                .tenant(tenant).code("NEXON").name("Nexon Motors").build());
        VehicleModelEntity model = vehicleModelRepository.save(VehicleModelEntity.builder()
                .make(make).code("APEX").name("Apex").bodyStyle("SEDAN").modelYearFrom(2022).build());
        vehicle = fleetVehicleRepository.save(FleetVehicleEntity.builder()
                .tenant(tenant).vin("TESTCAR0000086752").make(make).model(model)
                .category(category).homeStation(station).currentStatus("MAINTENANCE").build());
    }

    @Test
    void shouldPersistMaintenanceSchedule() {
        MaintenanceScheduleEntity schedule = MaintenanceScheduleEntity.builder()
                .vehicle(vehicle)
                .tenant(tenant)
                .maintenanceType("OIL_CHANGE")
                .scheduledDate(LocalDate.now().plusDays(7))
                .scheduledMileageKm(30000)
                .assignedStation(station)
                .status("SCHEDULED")
                .notes("Regular oil change at 30k km")
                .build();

        MaintenanceScheduleEntity saved = maintenanceScheduleRepository.save(schedule);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getMaintenanceType()).isEqualTo("OIL_CHANGE");
        assertThat(saved.getStatus()).isEqualTo("SCHEDULED");
        assertThat(saved.getAssignedStation()).isNotNull();
    }

    @Test
    void shouldPersistWithoutStation() {
        MaintenanceScheduleEntity saved = maintenanceScheduleRepository.save(
                MaintenanceScheduleEntity.builder()
                        .vehicle(vehicle).tenant(tenant)
                        .maintenanceType("TIRE_ROTATION")
                        .scheduledDate(LocalDate.now().plusDays(14))
                        .status("SCHEDULED").build());

        assertThat(saved.getAssignedStation()).isNull();
    }

    @Test
    void shouldFindByVehicle() {
        maintenanceScheduleRepository.save(MaintenanceScheduleEntity.builder()
                .vehicle(vehicle).tenant(tenant).maintenanceType("OIL_CHANGE")
                .scheduledDate(LocalDate.now().plusDays(7)).status("SCHEDULED").build());
        maintenanceScheduleRepository.save(MaintenanceScheduleEntity.builder()
                .vehicle(vehicle).tenant(tenant).maintenanceType("TIRE_ROTATION")
                .scheduledDate(LocalDate.now().plusDays(14)).status("SCHEDULED").build());

        assertThat(maintenanceScheduleRepository.findByVehicle(vehicle)).hasSize(2);
    }

    @Test
    void shouldFindByTenantAndStatus() {
        maintenanceScheduleRepository.save(MaintenanceScheduleEntity.builder()
                .vehicle(vehicle).tenant(tenant).maintenanceType("OIL_CHANGE")
                .scheduledDate(LocalDate.now().plusDays(7)).status("SCHEDULED").build());
        maintenanceScheduleRepository.save(MaintenanceScheduleEntity.builder()
                .vehicle(vehicle).tenant(tenant).maintenanceType("ANNUAL_INSPECTION")
                .scheduledDate(LocalDate.now().minusDays(1)).status("COMPLETED").build());

        assertThat(maintenanceScheduleRepository.findByTenantAndStatus(tenant, "SCHEDULED")).hasSize(1);
        assertThat(maintenanceScheduleRepository.findByTenantAndStatus(tenant, "COMPLETED")).hasSize(1);
        assertThat(maintenanceScheduleRepository.findByTenantAndStatus(tenant, "CANCELLED")).isEmpty();
    }

    @Test
    void shouldFindByTenantAndMaintenanceType() {
        maintenanceScheduleRepository.save(MaintenanceScheduleEntity.builder()
                .vehicle(vehicle).tenant(tenant).maintenanceType("OIL_CHANGE")
                .scheduledDate(LocalDate.now().plusDays(7)).status("SCHEDULED").build());
        maintenanceScheduleRepository.save(MaintenanceScheduleEntity.builder()
                .vehicle(vehicle).tenant(tenant).maintenanceType("OIL_CHANGE")
                .scheduledDate(LocalDate.now().plusMonths(6)).status("SCHEDULED").build());

        assertThat(maintenanceScheduleRepository.findByTenantAndMaintenanceType(tenant, "OIL_CHANGE")).hasSize(2);
        assertThat(maintenanceScheduleRepository.findByTenantAndMaintenanceType(tenant, "TIRE_ROTATION")).isEmpty();
    }
}
