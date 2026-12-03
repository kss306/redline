package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.BookingPassengerEntity;
import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.booking.RentalBookingEntity;
import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookingPassengerRepositoryTest extends AbstractRepositoryTest {

    @Autowired private BookingPassengerRepository bookingPassengerRepository;
    @Autowired private RentalBookingRepository rentalBookingRepository;
    @Autowired private TenantRepository tenantRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private VehicleCategoryRepository vehicleCategoryRepository;
    @Autowired private RentalStationRepository rentalStationRepository;

    private TenantEntity tenant;
    private RentalBookingEntity booking;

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
        booking = rentalBookingRepository.save(RentalBookingEntity.builder()
                .tenant(tenant).bookingRef("RL-2026-00001").bookingStatus("CONFIRMED")
                .bookingType('S').customer(customer).requestedCategory(category)
                .pickupStation(station).returnStation(station)
                .scheduledPickupAt(LocalDateTime.now().plusDays(1)).build());
    }

    @Test
    void shouldAddPassengerToBooking() {
        BookingPassengerEntity passenger = BookingPassengerEntity.builder()
                .booking(booking)
                .tenant(tenant)
                .firstName("Anna")
                .lastName("Mustermann")
                .email("anna@example.com")
                .phone("+49 171 9876543")
                .licenseNumber("B123456789")
                .licenseCountry("DEU")
                .additionalDriver(true)
                .build();

        BookingPassengerEntity saved = bookingPassengerRepository.save(passenger);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getFirstName()).isEqualTo("Anna");
        assertThat(saved.isAdditionalDriver()).isTrue();
        assertThat(saved.getBooking().getBookingRef()).isEqualTo("RL-2026-00001");
    }

    @Test
    void shouldFindByBooking() {
        bookingPassengerRepository.save(BookingPassengerEntity.builder()
                .booking(booking).tenant(tenant).firstName("Anna").lastName("Smith")
                .additionalDriver(true).build());
        bookingPassengerRepository.save(BookingPassengerEntity.builder()
                .booking(booking).tenant(tenant).firstName("Tom").lastName("Jones")
                .additionalDriver(false).build());

        assertThat(bookingPassengerRepository.findByBooking(booking)).hasSize(2);
    }

    @Test
    void shouldFindByBookingAndAdditionalDriver() {
        bookingPassengerRepository.save(BookingPassengerEntity.builder()
                .booking(booking).tenant(tenant).firstName("Driver").lastName("One")
                .additionalDriver(true).build());
        bookingPassengerRepository.save(BookingPassengerEntity.builder()
                .booking(booking).tenant(tenant).firstName("Passenger").lastName("One")
                .additionalDriver(false).build());
        bookingPassengerRepository.save(BookingPassengerEntity.builder()
                .booking(booking).tenant(tenant).firstName("Passenger").lastName("Two")
                .additionalDriver(false).build());

        assertThat(bookingPassengerRepository.findByBookingAndAdditionalDriver(booking, true)).hasSize(1);
        assertThat(bookingPassengerRepository.findByBookingAndAdditionalDriver(booking, false)).hasSize(2);
    }
}
