package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.RatePlanEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class RatePlanRepositoryTest extends AbstractRepositoryTest {

    @Autowired private RatePlanRepository ratePlanRepository;
    @Autowired private TenantRepository tenantRepository;

    private TenantEntity tenant;

    @BeforeEach
    void setUp() {
        tenant = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());
    }

    @Test
    void shouldPersistAndRetrieveRatePlan() {
        RatePlanEntity ratePlan = RatePlanEntity.builder()
                .tenant(tenant)
                .rateCode("DAILY-PREMIUM-2026")
                .rateType("DAILY")
                .name("Daily Premium Rate 2026")
                .validFrom(LocalDate.of(2026, 1, 1))
                .basePriceEur(new BigDecimal("89.00"))
                .pricePerKmEur(new BigDecimal("0.25"))
                .freeKmPerDay(200)
                .minAgeYears(21)
                .requiresDeposit(true)
                .build();

        RatePlanEntity saved = ratePlanRepository.save(ratePlan);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getRateCode()).isEqualTo("DAILY-PREMIUM-2026");
        assertThat(saved.getBasePriceEur()).isEqualByComparingTo("89.00");
        assertThat(saved.isActive()).isTrue();
        assertThat(saved.getValidUntil()).isNull();
    }

    @Test
    void shouldFindByTenantAndRateCode() {
        ratePlanRepository.save(RatePlanEntity.builder()
                .tenant(tenant).rateCode("WEEKLY-ECONOMY").rateType("WEEKLY")
                .name("Weekly Economy").validFrom(LocalDate.now())
                .basePriceEur(new BigDecimal("299.00")).build());

        assertThat(ratePlanRepository.findByTenantAndRateCode(tenant, "WEEKLY-ECONOMY")).isPresent();
        assertThat(ratePlanRepository.findByTenantAndRateCode(tenant, "UNKNOWN")).isEmpty();
    }

    @Test
    void shouldFindByTenantAndRateType() {
        ratePlanRepository.save(RatePlanEntity.builder()
                .tenant(tenant).rateCode("DAILY-ECO").rateType("DAILY")
                .name("Daily Economy").validFrom(LocalDate.now())
                .basePriceEur(new BigDecimal("49.00")).build());
        ratePlanRepository.save(RatePlanEntity.builder()
                .tenant(tenant).rateCode("DAILY-PRE").rateType("DAILY")
                .name("Daily Premium").validFrom(LocalDate.now())
                .basePriceEur(new BigDecimal("89.00")).build());
        ratePlanRepository.save(RatePlanEntity.builder()
                .tenant(tenant).rateCode("WEEKLY-STD").rateType("WEEKLY")
                .name("Weekly Standard").validFrom(LocalDate.now())
                .basePriceEur(new BigDecimal("249.00")).build());

        assertThat(ratePlanRepository.findByTenantAndRateType(tenant, "DAILY")).hasSize(2);
        assertThat(ratePlanRepository.findByTenantAndRateType(tenant, "WEEKLY")).hasSize(1);
        assertThat(ratePlanRepository.findByTenantAndRateType(tenant, "MONTHLY")).isEmpty();
    }

    @Test
    void shouldFindByTenantAndActive() {
        ratePlanRepository.save(RatePlanEntity.builder()
                .tenant(tenant).rateCode("ACTIVE-PLAN").rateType("DAILY")
                .name("Active Plan").validFrom(LocalDate.now())
                .basePriceEur(new BigDecimal("59.00")).active(true).build());
        ratePlanRepository.save(RatePlanEntity.builder()
                .tenant(tenant).rateCode("INACTIVE-PLAN").rateType("DAILY")
                .name("Inactive Plan").validFrom(LocalDate.of(2025, 1, 1))
                .basePriceEur(new BigDecimal("49.00")).active(false).build());

        assertThat(ratePlanRepository.findByTenantAndActive(tenant, true)).hasSize(1);
        assertThat(ratePlanRepository.findByTenantAndActive(tenant, false)).hasSize(1);
    }

    @Test
    void shouldEnforceUniqueRateCodePerTenant() {
        ratePlanRepository.save(RatePlanEntity.builder()
                .tenant(tenant).rateCode("ONEWAY-STD").rateType("ONEWAY")
                .name("One Way Standard").validFrom(LocalDate.now())
                .basePriceEur(new BigDecimal("120.00")).build());

        assertThatThrownBy(() -> ratePlanRepository.saveAndFlush(
                RatePlanEntity.builder()
                        .tenant(tenant).rateCode("ONEWAY-STD").rateType("ONEWAY")
                        .name("Duplicate").validFrom(LocalDate.now())
                        .basePriceEur(new BigDecimal("130.00")).build()
        )).isInstanceOf(DataIntegrityViolationException.class);
    }
}
