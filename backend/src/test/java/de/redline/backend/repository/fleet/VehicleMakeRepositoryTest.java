package de.redline.backend.repository.fleet;

import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.VehicleMakeEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class VehicleMakeRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private VehicleMakeRepository vehicleMakeRepository;

  @Autowired
  private TenantRepository tenantRepository;

  private TenantEntity tenantA;
  private TenantEntity tenantB;

  @BeforeEach
  void setUp() {
    tenantA = tenantRepository.save(TenantEntity.builder()
        .name("Redline Germany GmbH")
        .slug("redline-de")
        .build());
    tenantB = tenantRepository.save(TenantEntity.builder()
        .name("Redline Austria GmbH")
        .slug("redline-at")
        .build());
  }

  @Test
  void shouldPersistAndRetrieveVehicleMake() {
    VehicleMakeEntity make = VehicleMakeEntity.builder()
        .tenant(tenantA)
        .code("NEXON")
        .name("Nexon Motors")
        .countryOfOrigin("DEU")
        .build();

    VehicleMakeEntity saved = vehicleMakeRepository.save(make);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getCode()).isEqualTo("NEXON");
    assertThat(saved.getTenant().getId()).isEqualTo(tenantA.getId());
    assertThat(saved.isActive()).isTrue();
  }

  @Test
  void shouldFindByTenant() {
    vehicleMakeRepository.save(VehicleMakeEntity.builder()
        .tenant(tenantA).code("NEXON").name("Nexon Motors").build());
    vehicleMakeRepository.save(VehicleMakeEntity.builder()
        .tenant(tenantA).code("VELOX").name("Velox Auto").build());
    vehicleMakeRepository.save(VehicleMakeEntity.builder()
        .tenant(tenantB).code("NEXON").name("Nexon Motors").build());

    assertThat(vehicleMakeRepository.findByTenant(tenantA)).hasSize(2);
    assertThat(vehicleMakeRepository.findByTenant(tenantB)).hasSize(1);
  }

  @Test
  void shouldFindByTenantAndCode() {
    vehicleMakeRepository.save(VehicleMakeEntity.builder()
        .tenant(tenantA).code("AURUM").name("Aurum Cars").build());

    assertThat(vehicleMakeRepository.findByTenantAndCode(tenantA, "AURUM")).isPresent();
    assertThat(vehicleMakeRepository.findByTenantAndCode(tenantB, "AURUM")).isEmpty();
  }

  @Test
  void shouldEnforceUniqueCodePerTenant() {
    vehicleMakeRepository.save(VehicleMakeEntity.builder()
        .tenant(tenantA).code("DRIVA").name("Driva").build());

    assertThatThrownBy(() -> vehicleMakeRepository.saveAndFlush(
        VehicleMakeEntity.builder()
            .tenant(tenantA).code("DRIVA").name("Driva Duplicate").build()
    )).isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void shouldAllowSameCodeForDifferentTenants() {
    vehicleMakeRepository.save(VehicleMakeEntity.builder()
        .tenant(tenantA).code("VELOX").name("Velox Auto").build());

    VehicleMakeEntity saved = vehicleMakeRepository.save(VehicleMakeEntity.builder()
        .tenant(tenantB).code("VELOX").name("Velox Auto").build());

    assertThat(saved.getId()).isNotNull();
  }
}