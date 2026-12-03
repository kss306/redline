package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.BookingAccountingEntity;
import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.booking.RatePlanEntity;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookingAccountingRepositoryTest extends AbstractRepositoryTest {

    @Autowired private BookingAccountingRepository bookingAccountingRepository;
    @Autowired private RentalBookingRepository rentalBookingRepository;
    @Autowired private RatePlanRepository ratePlanRepository;
    @Autowired private TenantRepository tenantRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private VehicleCategoryRepository vehicleCategoryRepository;
    @Autowired private RentalStationRepository rentalStationRepository;

    private TenantEntity tenant;
    private RentalBookingEntity booking;
    private RatePlanEntity ratePlan;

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
                .tenant(tenant).bookingRef("RL-2026-00001").bookingStatus("RETURNED")
                .bookingType('S').customer(customer).requestedCategory(category)
                .pickupStation(station).returnStation(station)
                .scheduledPickupAt(LocalDateTime.now().minusDays(3)).build());
        ratePlan = ratePlanRepository.save(RatePlanEntity.builder()
                .tenant(tenant).rateCode("DAILY-ECO").rateType("DAILY")
                .name("Daily Economy").validFrom(LocalDate.of(2026, 1, 1))
                .basePriceEur(new BigDecimal("49.00")).build());
    }

    @Test
    void shouldPersistBookingAccounting() {
        BookingAccountingEntity accounting = BookingAccountingEntity.builder()
                .booking(booking)
                .ratePlan(ratePlan)
                .tenant(tenant)
                .daysCharged(3)
                .kmCharged(450)
                .baseAmountEur(new BigDecimal("147.00"))
                .extrasAmountEur(new BigDecimal("18.00"))
                .insuranceAmountEur(new BigDecimal("30.00"))
                .taxesEur(new BigDecimal("36.57"))
                .totalEur(new BigDecimal("231.57"))
                .build();

        BookingAccountingEntity saved = bookingAccountingRepository.save(accounting);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getDaysCharged()).isEqualTo(3);
        assertThat(saved.getTotalEur()).isEqualByComparingTo("231.57");
        assertThat(saved.getCalculatedAt()).isNotNull();
    }

    @Test
    void shouldFindByBooking() {
        bookingAccountingRepository.save(BookingAccountingEntity.builder()
                .booking(booking).ratePlan(ratePlan).tenant(tenant)
                .daysCharged(3).kmCharged(300)
                .baseAmountEur(new BigDecimal("147.00"))
                .extrasAmountEur(BigDecimal.ZERO)
                .insuranceAmountEur(BigDecimal.ZERO)
                .taxesEur(new BigDecimal("27.93"))
                .totalEur(new BigDecimal("174.93")).build());

        assertThat(bookingAccountingRepository.findByBooking(booking)).hasSize(1);
    }

    @Test
    void shouldFindByTenantAndRatePlan() {
        bookingAccountingRepository.save(BookingAccountingEntity.builder()
                .booking(booking).ratePlan(ratePlan).tenant(tenant)
                .daysCharged(3).kmCharged(300)
                .baseAmountEur(new BigDecimal("147.00"))
                .extrasAmountEur(BigDecimal.ZERO)
                .insuranceAmountEur(BigDecimal.ZERO)
                .taxesEur(new BigDecimal("27.93"))
                .totalEur(new BigDecimal("174.93")).build());

        assertThat(bookingAccountingRepository.findByTenantAndRatePlan(tenant, ratePlan)).hasSize(1);
    }
}
