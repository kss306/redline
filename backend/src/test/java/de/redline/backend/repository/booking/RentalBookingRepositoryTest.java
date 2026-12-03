package de.redline.backend.repository.booking;

import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.booking.RentalBookingEntity;
import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.fleet.VehicleMakeEntity;
import de.redline.backend.entity.fleet.VehicleModelEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.fleet.FleetVehicleRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRepository;
import de.redline.backend.repository.fleet.VehicleMakeRepository;
import de.redline.backend.repository.fleet.VehicleModelRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RentalBookingRepositoryTest extends AbstractRepositoryTest {

  @Autowired private RentalBookingRepository rentalBookingRepository;
  @Autowired private TenantRepository tenantRepository;
  @Autowired private CustomerRepository customerRepository;
  @Autowired private FleetVehicleRepository fleetVehicleRepository;
  @Autowired private RentalStationRepository rentalStationRepository;
  @Autowired private VehicleCategoryRepository vehicleCategoryRepository;
  @Autowired private VehicleMakeRepository vehicleMakeRepository;
  @Autowired private VehicleModelRepository vehicleModelRepository;

  private TenantEntity tenant;
  private CustomerEntity customer;
  private RentalStationEntity station;
  private VehicleCategoryEntity category;
  private FleetVehicleEntity vehicle;

  @BeforeEach
  void setUp() {
    tenant = tenantRepository.save(TenantEntity.builder()
        .name("Redline Germany GmbH").slug("redline-de").build());

    customer = customerRepository.save(CustomerEntity.builder()
        .tenant(tenant).customerNumber("C-00001")
        .firstName("Max").lastName("Mustermann")
        .email("max@example.com").build());

    station = rentalStationRepository.save(RentalStationEntity.builder()
        .tenant(tenant).code("MUC-AIRPORT").name("Munich Airport")
        .city("Munich").countryCode("DEU").airport(true).build());

    category = vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
        .code("PREMIUM").name("Premium").sortOrder(3).build());

    VehicleMakeEntity make = vehicleMakeRepository.save(VehicleMakeEntity.builder()
        .tenant(tenant).code("NEXON").name("Nexon Motors").build());
    VehicleModelEntity model = vehicleModelRepository.save(VehicleModelEntity.builder()
        .make(make).code("CRUISER").name("Cruiser").bodyStyle("SEDAN").modelYearFrom(2022).build());

    vehicle = fleetVehicleRepository.save(FleetVehicleEntity.builder()
        .tenant(tenant).vin("TESTCAR0000000001")
        .make(make).model(model).category(category).homeStation(station)
        .currentStatus("AVAILABLE").build());
  }

  @Test
  void shouldPersistBookingWithoutAssignedVehicle() {
    RentalBookingEntity booking = RentalBookingEntity.builder()
        .tenant(tenant)
        .bookingRef("RL-2026-00001")
        .bookingStatus("CONFIRMED")
        .bookingType('S')
        .customer(customer)
        .requestedCategory(category)
        .pickupStation(station)
        .returnStation(station)
        .scheduledPickupAt(LocalDateTime.now().plusDays(1))
        .scheduledReturnAt(LocalDateTime.now().plusDays(3))
        .baseRateEur(new BigDecimal("180.00"))
        .totalAmountEur(new BigDecimal("210.00"))
        .personCount(1)
        .enteredOnline(true)
        .build();

    RentalBookingEntity saved = rentalBookingRepository.save(booking);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getBookingRef()).isEqualTo("RL-2026-00001");
    assertThat(saved.getAssignedVehicle()).isNull();
    assertThat(saved.getBookingStatus()).isEqualTo("CONFIRMED");
  }

  @Test
  void shouldFindByTenantAndBookingRef() {
    rentalBookingRepository.save(RentalBookingEntity.builder()
        .tenant(tenant).bookingRef("RL-2026-00002").bookingStatus("CONFIRMED")
        .bookingType('S').customer(customer).requestedCategory(category)
        .pickupStation(station).returnStation(station)
        .scheduledPickupAt(LocalDateTime.now().plusDays(1)).build());

    assertThat(rentalBookingRepository.findByTenantAndBookingRef(tenant, "RL-2026-00002")).isPresent();
    assertThat(rentalBookingRepository.findByTenantAndBookingRef(tenant, "UNKNOWN-REF")).isEmpty();
  }

  @Test
  void shouldFindByTenantAndBookingStatus() {
    rentalBookingRepository.save(RentalBookingEntity.builder()
        .tenant(tenant).bookingRef("RL-2026-00003").bookingStatus("CONFIRMED")
        .bookingType('S').customer(customer).requestedCategory(category)
        .pickupStation(station).returnStation(station)
        .scheduledPickupAt(LocalDateTime.now().plusDays(1)).build());
    rentalBookingRepository.save(RentalBookingEntity.builder()
        .tenant(tenant).bookingRef("RL-2026-00004").bookingStatus("CONFIRMED")
        .bookingType('S').customer(customer).requestedCategory(category)
        .pickupStation(station).returnStation(station)
        .scheduledPickupAt(LocalDateTime.now().plusDays(2)).build());
    rentalBookingRepository.save(RentalBookingEntity.builder()
        .tenant(tenant).bookingRef("RL-2026-00005").bookingStatus("CHECKED_OUT")
        .bookingType('S').customer(customer).requestedCategory(category)
        .pickupStation(station).returnStation(station)
        .scheduledPickupAt(LocalDateTime.now().minusDays(1)).build());

    assertThat(rentalBookingRepository.findByTenantAndBookingStatus(tenant, "CONFIRMED")).hasSize(2);
    assertThat(rentalBookingRepository.findByTenantAndBookingStatus(tenant, "CHECKED_OUT")).hasSize(1);
    assertThat(rentalBookingRepository.findByTenantAndBookingStatus(tenant, "RETURNED")).isEmpty();
  }

  @Test
  void shouldFindByCustomer() {
    rentalBookingRepository.save(RentalBookingEntity.builder()
        .tenant(tenant).bookingRef("RL-2026-00006").bookingStatus("RETURNED")
        .bookingType('S').customer(customer).requestedCategory(category)
        .pickupStation(station).returnStation(station)
        .scheduledPickupAt(LocalDateTime.now().minusDays(5)).build());
    rentalBookingRepository.save(RentalBookingEntity.builder()
        .tenant(tenant).bookingRef("RL-2026-00007").bookingStatus("CONFIRMED")
        .bookingType('S').customer(customer).requestedCategory(category)
        .pickupStation(station).returnStation(station)
        .scheduledPickupAt(LocalDateTime.now().plusDays(1)).build());

    assertThat(rentalBookingRepository.findByCustomer(customer)).hasSize(2);
  }

  @Test
  void shouldFindByCustomerOrderByCreatedAtDesc() {
    rentalBookingRepository.save(RentalBookingEntity.builder()
        .tenant(tenant).bookingRef("RL-2026-ORD001").bookingStatus("RETURNED")
        .bookingType('S').customer(customer).requestedCategory(category)
        .pickupStation(station).returnStation(station)
        .scheduledPickupAt(LocalDateTime.now().minusDays(10)).build());
    rentalBookingRepository.save(RentalBookingEntity.builder()
        .tenant(tenant).bookingRef("RL-2026-ORD002").bookingStatus("CONFIRMED")
        .bookingType('S').customer(customer).requestedCategory(category)
        .pickupStation(station).returnStation(station)
        .scheduledPickupAt(LocalDateTime.now().plusDays(1)).build());

    var result = rentalBookingRepository.findByCustomerOrderByCreatedAtDesc(customer);

    assertThat(result).hasSize(2);
    assertThat(result.getFirst().getBookingRef()).isEqualTo("RL-2026-ORD002");
  }

  @Test
  void shouldAssignVehicleAndCheckOut() {
    RentalBookingEntity booking = rentalBookingRepository.save(RentalBookingEntity.builder()
        .tenant(tenant).bookingRef("RL-2026-00008").bookingStatus("CONFIRMED")
        .bookingType('S').customer(customer).requestedCategory(category)
        .pickupStation(station).returnStation(station)
        .scheduledPickupAt(LocalDateTime.now()).build());

    booking.setAssignedVehicle(vehicle);
    booking.setBookingStatus("CHECKED_OUT");
    booking.setActualPickupAt(LocalDateTime.now());
    booking.setMileageAtPickup(15000);
    RentalBookingEntity updated = rentalBookingRepository.save(booking);

    assertThat(updated.getAssignedVehicle()).isNotNull();
    assertThat(updated.getAssignedVehicle().getVin()).isEqualTo("TESTCAR0000000001");
    assertThat(updated.getBookingStatus()).isEqualTo("CHECKED_OUT");
    assertThat(updated.getMileageAtPickup()).isEqualTo(15000);
  }
}