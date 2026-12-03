package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.fleet.InspectionRecordEntity;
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
class InspectionRecordRepositoryTest extends AbstractRepositoryTest {

    @Autowired private InspectionRecordRepository inspectionRecordRepository;
    @Autowired private FleetVehicleRepository fleetVehicleRepository;
    @Autowired private TenantRepository tenantRepository;
    @Autowired private VehicleCategoryRepository vehicleCategoryRepository;
    @Autowired private RentalStationRepository rentalStationRepository;
    @Autowired private VehicleMakeRepository vehicleMakeRepository;
    @Autowired private VehicleModelRepository vehicleModelRepository;

    private TenantEntity tenant;
    private FleetVehicleEntity vehicle;

    @BeforeEach
    void setUp() {
        tenant = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());
        VehicleCategoryEntity category = vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
                .code("ECONOMY").name("Economy").sortOrder(1).build());
        RentalStationEntity station = rentalStationRepository.save(RentalStationEntity.builder()
                .tenant(tenant).code("MUC").name("Munich").city("Munich").countryCode("DEU").airport(false).build());
        VehicleMakeEntity make = vehicleMakeRepository.save(VehicleMakeEntity.builder()
                .tenant(tenant).code("NEXON").name("Nexon Motors").build());
        VehicleModelEntity model = vehicleModelRepository.save(VehicleModelEntity.builder()
                .make(make).code("APEX").name("Apex").bodyStyle("SEDAN").modelYearFrom(2022).build());
        vehicle = fleetVehicleRepository.save(FleetVehicleEntity.builder()
                .tenant(tenant).vin("TESTCAR0000086752").make(make).model(model)
                .category(category).homeStation(station).currentStatus("AVAILABLE").build());
    }

    @Test
    void shouldPersistInspectionRecord() {
        InspectionRecordEntity record = InspectionRecordEntity.builder()
                .vehicle(vehicle)
                .tenant(tenant)
                .inspectionType("ANNUAL")
                .inspectedAt(LocalDate.of(2026, 3, 15))
                .validUntil(LocalDate.of(2028, 3, 14))
                .result("PASSED")
                .inspectorName("TÜV Süd GmbH")
                .certificateRef("TUV-2026-00123456")
                .nextDueDate(LocalDate.of(2028, 3, 14))
                .build();

        InspectionRecordEntity saved = inspectionRecordRepository.save(record);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getInspectionType()).isEqualTo("ANNUAL");
        assertThat(saved.getResult()).isEqualTo("PASSED");
        assertThat(saved.getCertificateRef()).isEqualTo("TUV-2026-00123456");
    }

    @Test
    void shouldFindByVehicle() {
        inspectionRecordRepository.save(InspectionRecordEntity.builder()
                .vehicle(vehicle).tenant(tenant).inspectionType("ANNUAL")
                .inspectedAt(LocalDate.of(2024, 3, 15)).result("PASSED").build());
        inspectionRecordRepository.save(InspectionRecordEntity.builder()
                .vehicle(vehicle).tenant(tenant).inspectionType("EMISSION")
                .inspectedAt(LocalDate.of(2025, 6, 10)).result("PASSED").build());

        assertThat(inspectionRecordRepository.findByVehicle(vehicle)).hasSize(2);
    }

    @Test
    void shouldFindByTenantAndResult() {
        inspectionRecordRepository.save(InspectionRecordEntity.builder()
                .vehicle(vehicle).tenant(tenant).inspectionType("ANNUAL")
                .inspectedAt(LocalDate.now()).result("PASSED").build());
        inspectionRecordRepository.save(InspectionRecordEntity.builder()
                .vehicle(vehicle).tenant(tenant).inspectionType("SAFETY")
                .inspectedAt(LocalDate.now().minusDays(5)).result("FAILED").build());

        assertThat(inspectionRecordRepository.findByTenantAndResult(tenant, "PASSED")).hasSize(1);
        assertThat(inspectionRecordRepository.findByTenantAndResult(tenant, "FAILED")).hasSize(1);
        assertThat(inspectionRecordRepository.findByTenantAndResult(tenant, "CONDITIONAL")).isEmpty();
    }

    @Test
    void shouldFindByTenantAndInspectionType() {
        inspectionRecordRepository.save(InspectionRecordEntity.builder()
                .vehicle(vehicle).tenant(tenant).inspectionType("ANNUAL")
                .inspectedAt(LocalDate.of(2024, 3, 15)).result("PASSED").build());
        inspectionRecordRepository.save(InspectionRecordEntity.builder()
                .vehicle(vehicle).tenant(tenant).inspectionType("ANNUAL")
                .inspectedAt(LocalDate.of(2026, 3, 15)).result("PASSED").build());
        inspectionRecordRepository.save(InspectionRecordEntity.builder()
                .vehicle(vehicle).tenant(tenant).inspectionType("EMISSION")
                .inspectedAt(LocalDate.of(2025, 6, 10)).result("PASSED").build());

        assertThat(inspectionRecordRepository.findByTenantAndInspectionType(tenant, "ANNUAL")).hasSize(2);
        assertThat(inspectionRecordRepository.findByTenantAndInspectionType(tenant, "EMISSION")).hasSize(1);
    }
}
