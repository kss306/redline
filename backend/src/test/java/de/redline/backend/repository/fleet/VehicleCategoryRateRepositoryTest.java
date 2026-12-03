package de.redline.backend.repository.fleet;

import de.redline.backend.entity.booking.RatePlanEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.fleet.VehicleCategoryRateEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.booking.RatePlanRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class VehicleCategoryRateRepositoryTest extends AbstractRepositoryTest {

    @Autowired private VehicleCategoryRateRepository vehicleCategoryRateRepository;
    @Autowired private VehicleCategoryRepository vehicleCategoryRepository;
    @Autowired private RatePlanRepository ratePlanRepository;
    @Autowired private TenantRepository tenantRepository;

    private TenantEntity tenant;
    private VehicleCategoryEntity economy;
    private VehicleCategoryEntity premium;
    private RatePlanEntity dailyPlan;
    private RatePlanEntity weeklyPlan;

    @BeforeEach
    void setUp() {
        tenant = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());
        economy = vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
                .code("ECONOMY").name("Economy").sortOrder(1).build());
        premium = vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
                .code("PREMIUM").name("Premium").sortOrder(3).build());
        dailyPlan = ratePlanRepository.save(RatePlanEntity.builder()
                .tenant(tenant).rateCode("DAILY-STD").rateType("DAILY")
                .name("Daily Standard").validFrom(LocalDate.of(2026, 1, 1))
                .basePriceEur(new BigDecimal("49.00")).build());
        weeklyPlan = ratePlanRepository.save(RatePlanEntity.builder()
                .tenant(tenant).rateCode("WEEKLY-STD").rateType("WEEKLY")
                .name("Weekly Standard").validFrom(LocalDate.of(2026, 1, 1))
                .basePriceEur(new BigDecimal("249.00")).build());
    }

    @Test
    void shouldAssignRatePlanToCategory() {
        VehicleCategoryRateEntity rate = VehicleCategoryRateEntity.builder()
                .category(economy)
                .ratePlan(dailyPlan)
                .tenant(tenant)
                .validFrom(LocalDate.of(2026, 1, 1))
                .build();

        VehicleCategoryRateEntity saved = vehicleCategoryRateRepository.save(rate);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCategory().getCode()).isEqualTo("ECONOMY");
        assertThat(saved.getRatePlan().getRateCode()).isEqualTo("DAILY-STD");
    }

    @Test
    void shouldFindByCategory() {
        vehicleCategoryRateRepository.save(VehicleCategoryRateEntity.builder()
                .category(economy).ratePlan(dailyPlan).tenant(tenant)
                .validFrom(LocalDate.of(2026, 1, 1)).build());
        vehicleCategoryRateRepository.save(VehicleCategoryRateEntity.builder()
                .category(economy).ratePlan(weeklyPlan).tenant(tenant)
                .validFrom(LocalDate.of(2026, 1, 1)).build());
        vehicleCategoryRateRepository.save(VehicleCategoryRateEntity.builder()
                .category(premium).ratePlan(dailyPlan).tenant(tenant)
                .validFrom(LocalDate.of(2026, 1, 1)).build());

        assertThat(vehicleCategoryRateRepository.findByCategory(economy)).hasSize(2);
        assertThat(vehicleCategoryRateRepository.findByCategory(premium)).hasSize(1);
    }

    @Test
    void shouldFindByRatePlan() {
        vehicleCategoryRateRepository.save(VehicleCategoryRateEntity.builder()
                .category(economy).ratePlan(dailyPlan).tenant(tenant)
                .validFrom(LocalDate.of(2026, 1, 1)).build());
        vehicleCategoryRateRepository.save(VehicleCategoryRateEntity.builder()
                .category(premium).ratePlan(dailyPlan).tenant(tenant)
                .validFrom(LocalDate.of(2026, 1, 1)).build());

        assertThat(vehicleCategoryRateRepository.findByRatePlan(dailyPlan)).hasSize(2);
        assertThat(vehicleCategoryRateRepository.findByRatePlan(weeklyPlan)).isEmpty();
    }
}
