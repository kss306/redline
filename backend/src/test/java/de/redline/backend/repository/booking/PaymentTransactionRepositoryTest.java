package de.redline.backend.repository.booking;

import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.booking.PaymentTransactionEntity;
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
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PaymentTransactionRepositoryTest extends AbstractRepositoryTest {

    @Autowired private PaymentTransactionRepository paymentTransactionRepository;
    @Autowired private RentalBookingRepository rentalBookingRepository;
    @Autowired private TenantRepository tenantRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private VehicleCategoryRepository vehicleCategoryRepository;
    @Autowired private RentalStationRepository rentalStationRepository;

    private TenantEntity tenant;
    private RentalBookingEntity bookingA;
    private RentalBookingEntity bookingB;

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
        bookingA = rentalBookingRepository.save(RentalBookingEntity.builder()
                .tenant(tenant).bookingRef("RL-2026-00001").bookingStatus("RETURNED")
                .bookingType('S').customer(customer).requestedCategory(category)
                .pickupStation(station).returnStation(station)
                .scheduledPickupAt(LocalDateTime.now().minusDays(3)).build());
        bookingB = rentalBookingRepository.save(RentalBookingEntity.builder()
                .tenant(tenant).bookingRef("RL-2026-00002").bookingStatus("CONFIRMED")
                .bookingType('S').customer(customer).requestedCategory(category)
                .pickupStation(station).returnStation(station)
                .scheduledPickupAt(LocalDateTime.now().plusDays(1)).build());
    }

    @Test
    void shouldPersistPaymentTransaction() {
        PaymentTransactionEntity transaction = PaymentTransactionEntity.builder()
                .booking(bookingA)
                .tenant(tenant)
                .transactionRef("TXN-2026-000001")
                .amountEur(new BigDecimal("210.00"))
                .currencyCode("EUR")
                .paymentMethod("CREDIT_CARD")
                .paymentStatus("COMPLETED")
                .gatewayRef("GW-ABC-123456")
                .processedAt(LocalDateTime.now())
                .build();

        PaymentTransactionEntity saved = paymentTransactionRepository.save(transaction);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTransactionRef()).isEqualTo("TXN-2026-000001");
        assertThat(saved.getAmountEur()).isEqualByComparingTo("210.00");
        assertThat(saved.getPaymentStatus()).isEqualTo("COMPLETED");
    }

    @Test
    void shouldFindByBooking() {
        paymentTransactionRepository.save(PaymentTransactionEntity.builder()
                .booking(bookingA).tenant(tenant).transactionRef("TXN-001")
                .amountEur(new BigDecimal("210.00")).currencyCode("EUR")
                .paymentMethod("CREDIT_CARD").paymentStatus("COMPLETED")
                .processedAt(LocalDateTime.now()).build());
        paymentTransactionRepository.save(PaymentTransactionEntity.builder()
                .booking(bookingB).tenant(tenant).transactionRef("TXN-002")
                .amountEur(new BigDecimal("50.00")).currencyCode("EUR")
                .paymentMethod("CREDIT_CARD").paymentStatus("PENDING")
                .processedAt(LocalDateTime.now()).build());

        assertThat(paymentTransactionRepository.findByBooking(bookingA)).hasSize(1);
        assertThat(paymentTransactionRepository.findByBooking(bookingB)).hasSize(1);
    }

    @Test
    void shouldFindByTenantAndPaymentStatus() {
        paymentTransactionRepository.save(PaymentTransactionEntity.builder()
                .booking(bookingA).tenant(tenant).transactionRef("TXN-003")
                .amountEur(new BigDecimal("180.00")).currencyCode("EUR")
                .paymentMethod("BANK_TRANSFER").paymentStatus("COMPLETED")
                .processedAt(LocalDateTime.now()).build());
        paymentTransactionRepository.save(PaymentTransactionEntity.builder()
                .booking(bookingB).tenant(tenant).transactionRef("TXN-004")
                .amountEur(new BigDecimal("90.00")).currencyCode("EUR")
                .paymentMethod("CREDIT_CARD").paymentStatus("PENDING")
                .processedAt(LocalDateTime.now()).build());

        assertThat(paymentTransactionRepository.findByTenantAndPaymentStatus(tenant, "COMPLETED")).hasSize(1);
        assertThat(paymentTransactionRepository.findByTenantAndPaymentStatus(tenant, "PENDING")).hasSize(1);
        assertThat(paymentTransactionRepository.findByTenantAndPaymentStatus(tenant, "FAILED")).isEmpty();
    }

    @Test
    void shouldFindByTransactionRef() {
        paymentTransactionRepository.save(PaymentTransactionEntity.builder()
                .booking(bookingA).tenant(tenant).transactionRef("TXN-UNIQUE-001")
                .amountEur(new BigDecimal("150.00")).currencyCode("EUR")
                .paymentMethod("CASH").paymentStatus("COMPLETED")
                .processedAt(LocalDateTime.now()).build());

        assertThat(paymentTransactionRepository.findByTransactionRef("TXN-UNIQUE-001")).isPresent();
        assertThat(paymentTransactionRepository.findByTransactionRef("TXN-UNKNOWN")).isEmpty();
    }
}
