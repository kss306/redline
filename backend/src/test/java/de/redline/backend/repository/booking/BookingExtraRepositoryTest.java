package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.BookingExtraEntity;
import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.booking.ExtraServiceEntity;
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
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class BookingExtraRepositoryTest extends AbstractRepositoryTest {

    @Autowired private BookingExtraRepository bookingExtraRepository;
    @Autowired private RentalBookingRepository rentalBookingRepository;
    @Autowired private ExtraServiceRepository extraServiceRepository;
    @Autowired private TenantRepository tenantRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private VehicleCategoryRepository vehicleCategoryRepository;
    @Autowired private RentalStationRepository rentalStationRepository;
    @Autowired private VehicleMakeRepository vehicleMakeRepository;
    @Autowired private VehicleModelRepository vehicleModelRepository;
    @Autowired private FleetVehicleRepository fleetVehicleRepository;

    private TenantEntity tenant;
    private RentalBookingEntity bookingA;
    private RentalBookingEntity bookingB;
    private ExtraServiceEntity gps;
    private ExtraServiceEntity childSeat;
    private ExtraServiceEntity insurance;

    @BeforeEach
    void setUp() {
        tenant = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());

        CustomerEntity customer = customerRepository.save(CustomerEntity.builder()
                .tenant(tenant).customerNumber("C-00001")
                .firstName("Max").lastName("Mustermann").email("max@example.com").build());

        VehicleCategoryEntity category = vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
                .code("ECONOMY").name("Economy").sortOrder(1).build());
        RentalStationEntity station = rentalStationRepository.save(RentalStationEntity.builder()
                .tenant(tenant).code("MUC").name("Munich").city("Munich").countryCode("DEU").airport(false).build());
        VehicleMakeEntity make = vehicleMakeRepository.save(VehicleMakeEntity.builder()
                .tenant(tenant).code("NEXON").name("Nexon Motors").build());
        VehicleModelEntity model = vehicleModelRepository.save(VehicleModelEntity.builder()
                .make(make).code("APEX").name("Apex").bodyStyle("SEDAN").modelYearFrom(2022).build());
        fleetVehicleRepository.save(FleetVehicleEntity.builder()
                .tenant(tenant).vin("TESTCAR0000086752").make(make).model(model)
                .category(category).homeStation(station).currentStatus("AVAILABLE").build());

        bookingA = rentalBookingRepository.save(RentalBookingEntity.builder()
                .tenant(tenant).bookingRef("RL-2026-00001").bookingStatus("CONFIRMED")
                .bookingType('S').customer(customer).requestedCategory(category)
                .pickupStation(station).returnStation(station)
                .scheduledPickupAt(LocalDateTime.now().plusDays(1)).build());
        bookingB = rentalBookingRepository.save(RentalBookingEntity.builder()
                .tenant(tenant).bookingRef("RL-2026-00002").bookingStatus("CONFIRMED")
                .bookingType('S').customer(customer).requestedCategory(category)
                .pickupStation(station).returnStation(station)
                .scheduledPickupAt(LocalDateTime.now().plusDays(2)).build());

        gps = extraServiceRepository.save(ExtraServiceEntity.builder()
                .code("GPS").name("GPS Navigation").pricePerDayEur(new BigDecimal("5.99")).insurance(false).sortOrder(1).build());
        childSeat = extraServiceRepository.save(ExtraServiceEntity.builder()
                .code("CHILD_SEAT").name("Child Seat").pricePerDayEur(new BigDecimal("3.50")).insurance(false).sortOrder(2).build());
        insurance = extraServiceRepository.save(ExtraServiceEntity.builder()
                .code("FULL_INSURANCE").name("Full Insurance").pricePerDayEur(new BigDecimal("19.99")).insurance(true).sortOrder(1).build());
    }

    @Test
    void shouldAddExtraToBooking() {
        BookingExtraEntity extra = BookingExtraEntity.builder()
                .booking(bookingA)
                .service(gps)
                .tenant(tenant)
                .quantity(1)
                .unitPriceEur(new BigDecimal("5.99"))
                .build();

        BookingExtraEntity saved = bookingExtraRepository.save(extra);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getService().getCode()).isEqualTo("GPS");
        assertThat(saved.getQuantity()).isEqualTo(1);
        assertThat(saved.getBookedAt()).isNotNull();
    }

    @Test
    void shouldFindByBooking() {
        bookingExtraRepository.save(BookingExtraEntity.builder()
                .booking(bookingA).service(gps).tenant(tenant)
                .quantity(1).unitPriceEur(new BigDecimal("5.99")).build());
        bookingExtraRepository.save(BookingExtraEntity.builder()
                .booking(bookingA).service(childSeat).tenant(tenant)
                .quantity(2).unitPriceEur(new BigDecimal("3.50")).build());
        bookingExtraRepository.save(BookingExtraEntity.builder()
                .booking(bookingB).service(insurance).tenant(tenant)
                .quantity(1).unitPriceEur(new BigDecimal("19.99")).build());

        assertThat(bookingExtraRepository.findByBooking(bookingA)).hasSize(2);
        assertThat(bookingExtraRepository.findByBooking(bookingB)).hasSize(1);
    }

    @Test
    void shouldFindByService() {
        bookingExtraRepository.save(BookingExtraEntity.builder()
                .booking(bookingA).service(gps).tenant(tenant)
                .quantity(1).unitPriceEur(new BigDecimal("5.99")).build());
        bookingExtraRepository.save(BookingExtraEntity.builder()
                .booking(bookingB).service(gps).tenant(tenant)
                .quantity(1).unitPriceEur(new BigDecimal("5.99")).build());

        assertThat(bookingExtraRepository.findByService(gps)).hasSize(2);
        assertThat(bookingExtraRepository.findByService(childSeat)).isEmpty();
    }

    @Test
    void shouldEnforceUniqueBookingServiceCombination() {
        bookingExtraRepository.save(BookingExtraEntity.builder()
                .booking(bookingA).service(insurance).tenant(tenant)
                .quantity(1).unitPriceEur(new BigDecimal("19.99")).build());

        assertThatThrownBy(() -> bookingExtraRepository.saveAndFlush(
                BookingExtraEntity.builder()
                        .booking(bookingA).service(insurance).tenant(tenant)
                        .quantity(1).unitPriceEur(new BigDecimal("19.99")).build()
        )).isInstanceOf(DataIntegrityViolationException.class);
    }
}
