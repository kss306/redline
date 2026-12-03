package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.fleet.VehicleEquipmentAssignmentEntity;
import de.redline.backend.entity.fleet.VehicleEquipmentTypeEntity;
import de.redline.backend.entity.fleet.VehicleMakeEntity;
import de.redline.backend.entity.fleet.VehicleModelEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.booking.RentalStationRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class VehicleEquipmentAssignmentRepositoryTest extends AbstractRepositoryTest {

    @Autowired private VehicleEquipmentAssignmentRepository vehicleEquipmentAssignmentRepository;
    @Autowired private FleetVehicleRepository fleetVehicleRepository;
    @Autowired private VehicleEquipmentTypeRepository vehicleEquipmentTypeRepository;
    @Autowired private TenantRepository tenantRepository;
    @Autowired private VehicleMakeRepository vehicleMakeRepository;
    @Autowired private VehicleModelRepository vehicleModelRepository;
    @Autowired private VehicleCategoryRepository vehicleCategoryRepository;
    @Autowired private RentalStationRepository rentalStationRepository;

    private TenantEntity tenant;
    private FleetVehicleEntity vehicleA;
    private FleetVehicleEntity vehicleB;
    private VehicleEquipmentTypeEntity navigation;
    private VehicleEquipmentTypeEntity sunroof;
    private VehicleEquipmentTypeEntity rearCamera;

    @BeforeEach
    void setUp() {
        tenant = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());

        VehicleMakeEntity make = vehicleMakeRepository.save(VehicleMakeEntity.builder()
                .tenant(tenant).code("NEXON").name("Nexon Motors").build());
        VehicleModelEntity model = vehicleModelRepository.save(VehicleModelEntity.builder()
                .make(make).code("CRUISER").name("Cruiser").bodyStyle("SEDAN").modelYearFrom(2022).build());
        VehicleCategoryEntity category = vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
                .code("PREMIUM").name("Premium").sortOrder(3).build());
        RentalStationEntity station = rentalStationRepository.save(RentalStationEntity.builder()
                .tenant(tenant).code("MUC").name("Munich").city("Munich").countryCode("DEU").airport(false).build());

        vehicleA = fleetVehicleRepository.save(FleetVehicleEntity.builder()
                .tenant(tenant).vin("TESTCAR0000000001").make(make).model(model)
                .category(category).homeStation(station).currentStatus("AVAILABLE").build());
        vehicleB = fleetVehicleRepository.save(FleetVehicleEntity.builder()
                .tenant(tenant).vin("TESTCAR0000000002").make(make).model(model)
                .category(category).homeStation(station).currentStatus("AVAILABLE").build());

        navigation = vehicleEquipmentTypeRepository.save(VehicleEquipmentTypeEntity.builder()
                .code("NAVIGATION").name("Navigation System").category("TECH").sortOrder(1).build());
        sunroof = vehicleEquipmentTypeRepository.save(VehicleEquipmentTypeEntity.builder()
                .code("SUNROOF").name("Sunroof").category("COMFORT").sortOrder(2).build());
        rearCamera = vehicleEquipmentTypeRepository.save(VehicleEquipmentTypeEntity.builder()
                .code("REAR_CAMERA").name("Rear Camera").category("SAFETY").sortOrder(1).build());
    }

    @Test
    void shouldAssignEquipmentToVehicle() {
        VehicleEquipmentAssignmentEntity assignment = VehicleEquipmentAssignmentEntity.builder()
                .vehicle(vehicleA)
                .equipmentType(navigation)
                .tenant(tenant)
                .installedAt(LocalDate.of(2022, 6, 1))
                .originalEquipment(true)
                .build();

        VehicleEquipmentAssignmentEntity saved = vehicleEquipmentAssignmentRepository.save(assignment);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getVehicle().getVin()).isEqualTo("TESTCAR0000000001");
        assertThat(saved.getEquipmentType().getCode()).isEqualTo("NAVIGATION");
        assertThat(saved.isOriginalEquipment()).isTrue();
    }

    @Test
    void shouldFindByVehicle() {
        vehicleEquipmentAssignmentRepository.save(VehicleEquipmentAssignmentEntity.builder()
                .vehicle(vehicleA).equipmentType(navigation).tenant(tenant).originalEquipment(true).build());
        vehicleEquipmentAssignmentRepository.save(VehicleEquipmentAssignmentEntity.builder()
                .vehicle(vehicleA).equipmentType(sunroof).tenant(tenant).originalEquipment(true).build());
        vehicleEquipmentAssignmentRepository.save(VehicleEquipmentAssignmentEntity.builder()
                .vehicle(vehicleB).equipmentType(rearCamera).tenant(tenant).originalEquipment(false).build());

        assertThat(vehicleEquipmentAssignmentRepository.findByVehicle(vehicleA)).hasSize(2);
        assertThat(vehicleEquipmentAssignmentRepository.findByVehicle(vehicleB)).hasSize(1);
    }

    @Test
    void shouldFindByEquipmentType() {
        vehicleEquipmentAssignmentRepository.save(VehicleEquipmentAssignmentEntity.builder()
                .vehicle(vehicleA).equipmentType(navigation).tenant(tenant).originalEquipment(true).build());
        vehicleEquipmentAssignmentRepository.save(VehicleEquipmentAssignmentEntity.builder()
                .vehicle(vehicleB).equipmentType(navigation).tenant(tenant).originalEquipment(true).build());

        assertThat(vehicleEquipmentAssignmentRepository.findByEquipmentType(navigation)).hasSize(2);
        assertThat(vehicleEquipmentAssignmentRepository.findByEquipmentType(sunroof)).isEmpty();
    }

    @Test
    void shouldEnforceUniqueVehicleEquipmentCombination() {
        vehicleEquipmentAssignmentRepository.save(VehicleEquipmentAssignmentEntity.builder()
                .vehicle(vehicleA).equipmentType(sunroof).tenant(tenant).originalEquipment(true).build());

        assertThatThrownBy(() -> vehicleEquipmentAssignmentRepository.saveAndFlush(
                VehicleEquipmentAssignmentEntity.builder()
                        .vehicle(vehicleA).equipmentType(sunroof).tenant(tenant).originalEquipment(false).build()
        )).isInstanceOf(DataIntegrityViolationException.class);
    }
}
