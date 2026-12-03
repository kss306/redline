package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class VehicleCategoryRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private VehicleCategoryRepository vehicleCategoryRepository;

  @Test
  void shouldPersistAndRetrieveCategory() {
    VehicleCategoryEntity category = VehicleCategoryEntity.builder()
        .code("ECONOMY")
        .name("Economy")
        .sortOrder(1)
        .minAgeYears(18)
        .requiresDepositEur(new BigDecimal("150.00"))
        .description("Compact and fuel-efficient vehicles")
        .build();

    VehicleCategoryEntity saved = vehicleCategoryRepository.save(category);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getCode()).isEqualTo("ECONOMY");
    assertThat(saved.isActive()).isTrue();
  }

  @Test
  void shouldFindByCode() {
    vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
        .code("PREMIUM")
        .name("Premium")
        .sortOrder(3)
        .build());

    assertThat(vehicleCategoryRepository.findByCode("PREMIUM")).isPresent();
    assertThat(vehicleCategoryRepository.findByCode("DOES_NOT_EXIST")).isEmpty();
  }

  @Test
  void shouldEnforceUniqueCode() {
    vehicleCategoryRepository.save(VehicleCategoryEntity.builder()
        .code("COMPACT")
        .name("Compact")
        .sortOrder(2)
        .build());

    assertThatThrownBy(() -> vehicleCategoryRepository.saveAndFlush(
        VehicleCategoryEntity.builder()
            .code("COMPACT")
            .name("Compact Duplicate")
            .sortOrder(5)
            .build()
    )).isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void shouldDefaultActiveToTrue() {
    VehicleCategoryEntity saved = vehicleCategoryRepository.save(
        VehicleCategoryEntity.builder()
            .code("SUV")
            .name("SUV")
            .sortOrder(4)
            .build()
    );

    assertThat(saved.isActive()).isTrue();
  }
}