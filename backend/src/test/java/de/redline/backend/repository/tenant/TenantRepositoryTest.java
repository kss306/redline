package de.redline.backend.repository.tenant;

import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class TenantRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private TenantRepository tenantRepository;

  @Test
  void shouldPersistAndRetrieveTenant() {
    TenantEntity tenant = TenantEntity.builder()
        .name("Redline Germany GmbH")
        .slug("redline-de")
        .countryCode("DEU")
        .currencyCode("EUR")
        .timezone("Europe/Berlin")
        .build();

    TenantEntity saved = tenantRepository.save(tenant);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getSlug()).isEqualTo("redline-de");
    assertThat(saved.isActive()).isTrue();
    assertThat(saved.getCreatedAt()).isNotNull();
  }

  @Test
  void shouldEnforceUniqueSlug() {
    tenantRepository.save(TenantEntity.builder()
        .name("Redline Germany GmbH")
        .slug("redline-de")
        .build());

    assertThatThrownBy(() -> tenantRepository.saveAndFlush(
        TenantEntity.builder()
            .name("Anderer Tenant")
            .slug("redline-de")
            .build()
    )).isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void shouldFindBySlug() {
    tenantRepository.save(TenantEntity.builder()
        .name("Redline Austria GmbH")
        .slug("redline-at")
        .build());

    assertThat(tenantRepository.findBySlug("redline-at")).isPresent();
    assertThat(tenantRepository.findBySlug("does-not-exist")).isEmpty();
  }
}