package de.redline.backend.repository.fleet;

import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.fleet.DamageReportEntity;
import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.booking.RentalBookingEntity;
import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.fleet.VehicleMakeEntity;
import de.redline.backend.entity.fleet.VehicleModelEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.booking.RentalBookingRepository;
import de.redline.backend.repository.booking.RentalStationRepository;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class DamageReportRepositoryTest extends AbstractRepositoryTest {

    @Autowired private DamageReportRepository damageReportRepository;
    @Autowired private FleetVehicleRepository fleetVehicleRepository;
    @Autowired private RentalBookingRepository rentalBookingRepository;
    @Autowired private TenantRepository tenantRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private VehicleCategoryRepository vehicleCategoryRepository;
    @Autowired private RentalStationRepository rentalStationRepository;
    @Autowired private VehicleMakeRepository vehicleMakeRepository;
    @Autowired private VehicleModelRepository vehicleModelRepository;

    private TenantEntity tenant;
    private FleetVehicleEntity vehicle;
    private RentalBookingEntity booking;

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
                .category(category).homeStation(station).currentStatus("DAMAGED").build());

        CustomerEntity customer = customerRepository.save(CustomerEntity.builder()
                .tenant(tenant).customerNumber("C-00001")
                .firstName("Max").lastName("Mustermann").email("max@example.com").build());

        booking = rentalBookingRepository.save(RentalBookingEntity.builder()
                .tenant(tenant).bookingRef("RL-2026-00001").bookingStatus("RETURNED")
                .bookingType('S').customer(customer).requestedCategory(category)
                .pickupStation(station).returnStation(station)
                .scheduledPickupAt(LocalDateTime.now().minusDays(3)).build());
    }

    @Test
    void shouldPersistDamageReportWithoutBooking() {
        DamageReportEntity report = DamageReportEntity.builder()
                .vehicle(vehicle)
                .tenant(tenant)
                .damageLocation("FRONT_LEFT")
                .damageDescription("Scratch on front left door")
                .repairCostEstimateEur(new BigDecimal("450.00"))
                .repairStatus("REPORTED")
                .build();

        DamageReportEntity saved = damageReportRepository.save(report);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getDamageLocation()).isEqualTo("FRONT_LEFT");
        assertThat(saved.getBooking()).isNull();
        assertThat(saved.getReportedAt()).isNotNull();
    }

    @Test
    void shouldPersistDamageReportWithBooking() {
        DamageReportEntity report = DamageReportEntity.builder()
                .vehicle(vehicle)
                .booking(booking)
                .tenant(tenant)
                .damageLocation("REAR")
                .damageDescription("Dent on rear bumper after return")
                .repairCostEstimateEur(new BigDecimal("800.00"))
                .repairStatus("REPORTED")
                .build();

        DamageReportEntity saved = damageReportRepository.save(report);

        assertThat(saved.getBooking()).isNotNull();
        assertThat(saved.getBooking().getBookingRef()).isEqualTo("RL-2026-00001");
    }

    @Test
    void shouldFindByVehicle() {
        damageReportRepository.save(DamageReportEntity.builder()
                .vehicle(vehicle).tenant(tenant).damageLocation("ROOF")
                .damageDescription("Hail damage").repairStatus("IN_REPAIR").build());
        damageReportRepository.save(DamageReportEntity.builder()
                .vehicle(vehicle).tenant(tenant).damageLocation("INTERIOR")
                .damageDescription("Stain on seat").repairStatus("REPORTED").build());

        assertThat(damageReportRepository.findByVehicle(vehicle)).hasSize(2);
    }

    @Test
    void shouldFindByTenantAndRepairStatus() {
        damageReportRepository.save(DamageReportEntity.builder()
                .vehicle(vehicle).tenant(tenant).damageLocation("FRONT")
                .damageDescription("Crack in windshield").repairStatus("REPORTED").build());
        damageReportRepository.save(DamageReportEntity.builder()
                .vehicle(vehicle).tenant(tenant).damageLocation("SIDE")
                .damageDescription("Side mirror broken").repairStatus("REPAIRED")
                .repairCompletedAt(LocalDateTime.now()).build());

        assertThat(damageReportRepository.findByTenantAndRepairStatus(tenant, "REPORTED")).hasSize(1);
        assertThat(damageReportRepository.findByTenantAndRepairStatus(tenant, "REPAIRED")).hasSize(1);
        assertThat(damageReportRepository.findByTenantAndRepairStatus(tenant, "WRITTEN_OFF")).isEmpty();
    }
}
