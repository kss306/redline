package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.ExtraServiceEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class ExtraServiceRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private ExtraServiceRepository extraServiceRepository;

  @Test
  void shouldPersistAndRetrieveExtraService() {
    ExtraServiceEntity service = ExtraServiceEntity.builder()
        .code("GPS")
        .name("GPS Navigation")
        .pricePerDayEur(new BigDecimal("5.99"))
        .insurance(false)
        .sortOrder(1)
        .build();

    ExtraServiceEntity saved = extraServiceRepository.save(service);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getCode()).isEqualTo("GPS");
    assertThat(saved.isActive()).isTrue();
    assertThat(saved.getPricePerDayEur()).isEqualByComparingTo("5.99");
  }

  @Test
  void shouldFindByCode() {
    extraServiceRepository.save(ExtraServiceEntity.builder()
        .code("CHILD_SEAT")
        .name("Child Seat")
        .pricePerDayEur(new BigDecimal("3.50"))
        .insurance(false)
        .sortOrder(2)
        .build());

    assertThat(extraServiceRepository.findByCode("CHILD_SEAT")).isPresent();
    assertThat(extraServiceRepository.findByCode("DOES_NOT_EXIST")).isEmpty();
  }

  @Test
  void shouldFindByInsurance() {
    extraServiceRepository.save(ExtraServiceEntity.builder()
        .code("FULL_INSURANCE")
        .name("Full Insurance")
        .pricePerDayEur(new BigDecimal("19.99"))
        .insurance(true)
        .sortOrder(1)
        .build());
    extraServiceRepository.save(ExtraServiceEntity.builder()
        .code("THEFT_PROTECTION")
        .name("Theft Protection")
        .pricePerDayEur(new BigDecimal("9.99"))
        .insurance(true)
        .sortOrder(2)
        .build());
    extraServiceRepository.save(ExtraServiceEntity.builder()
        .code("WIFI")
        .name("Wi-Fi Hotspot")
        .pricePerDayEur(new BigDecimal("4.99"))
        .insurance(false)
        .sortOrder(3)
        .build());

    assertThat(extraServiceRepository.findByInsurance(true)).hasSize(2);
    assertThat(extraServiceRepository.findByInsurance(false)).hasSize(1);
  }

  @Test
  void shouldEnforceUniqueCode() {
    extraServiceRepository.save(ExtraServiceEntity.builder()
        .code("ROOF_RACK")
        .name("Roof Rack")
        .pricePerDayEur(new BigDecimal("7.00"))
        .insurance(false)
        .sortOrder(4)
        .build());

    assertThatThrownBy(() -> extraServiceRepository.saveAndFlush(
        ExtraServiceEntity.builder()
            .code("ROOF_RACK")
            .name("Duplicate")
            .pricePerDayEur(new BigDecimal("7.00"))
            .insurance(false)
            .sortOrder(5)
            .build()
    )).isInstanceOf(DataIntegrityViolationException.class);
  }
}