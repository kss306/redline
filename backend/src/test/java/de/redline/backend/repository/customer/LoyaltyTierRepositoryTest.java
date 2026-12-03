package de.redline.backend.repository.customer;

import de.redline.backend.entity.customer.LoyaltyTierEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class LoyaltyTierRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private LoyaltyTierRepository loyaltyTierRepository;

  @Test
  void shouldPersistAndRetrieveLoyaltyTier() {
    LoyaltyTierEntity tier = LoyaltyTierEntity.builder()
        .name("GOLD")
        .minBookings(20)
        .minSpendingEur(new BigDecimal("2000.00"))
        .discountPct(new BigDecimal("10.00"))
        .prioritySupport(true)
        .freeUpgrades(true)
        .build();

    LoyaltyTierEntity saved = loyaltyTierRepository.save(tier);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getName()).isEqualTo("GOLD");
    assertThat(saved.getDiscountPct()).isEqualByComparingTo("10.00");
    assertThat(saved.isPrioritySupport()).isTrue();
  }

  @Test
  void shouldFindByName() {
    loyaltyTierRepository.save(LoyaltyTierEntity.builder()
        .name("BRONZE")
        .minBookings(1)
        .minSpendingEur(new BigDecimal("0.00"))
        .discountPct(new BigDecimal("2.00"))
        .prioritySupport(false)
        .freeUpgrades(false)
        .build());

    assertThat(loyaltyTierRepository.findByName("BRONZE")).isPresent();
    assertThat(loyaltyTierRepository.findByName("DOES_NOT_EXIST")).isEmpty();
  }

  @Test
  void shouldEnforceUniqueName() {
    loyaltyTierRepository.save(LoyaltyTierEntity.builder()
        .name("SILVER")
        .minBookings(5)
        .minSpendingEur(new BigDecimal("500.00"))
        .discountPct(new BigDecimal("5.00"))
        .prioritySupport(false)
        .freeUpgrades(false)
        .build());

    assertThatThrownBy(() -> loyaltyTierRepository.saveAndFlush(
        LoyaltyTierEntity.builder()
            .name("SILVER")
            .minBookings(10)
            .minSpendingEur(new BigDecimal("1000.00"))
            .discountPct(new BigDecimal("7.00"))
            .prioritySupport(false)
            .freeUpgrades(false)
            .build()
    )).isInstanceOf(DataIntegrityViolationException.class);
  }
}