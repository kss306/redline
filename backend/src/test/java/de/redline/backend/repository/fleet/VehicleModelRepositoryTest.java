package de.redline.backend.repository.fleet;

import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.VehicleMakeEntity;
import de.redline.backend.entity.fleet.VehicleModelEntity;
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
class VehicleModelRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private VehicleModelRepository vehicleModelRepository;

  @Autowired
  private VehicleMakeRepository vehicleMakeRepository;

  @Autowired
  private TenantRepository tenantRepository;

  private VehicleMakeEntity nexon;
  private VehicleMakeEntity velox;

  @BeforeEach
  void setUp() {
    TenantEntity tenant = tenantRepository.save(TenantEntity.builder()
        .name("Test Tenant One")
        .slug("test-tenant-one")
        .build());
    nexon = vehicleMakeRepository.save(VehicleMakeEntity.builder()
        .tenant(tenant).code("NEXON").name("Nexon Motors").build());
    velox = vehicleMakeRepository.save(VehicleMakeEntity.builder()
        .tenant(tenant).code("VELOX").name("Velox Auto").build());
  }

  @Test
  void shouldPersistAndRetrieveVehicleModel() {
    VehicleModelEntity model = VehicleModelEntity.builder()
        .make(nexon)
        .code("APEX")
        .name("Apex")
        .bodyStyle("SEDAN")
        .modelYearFrom(2019)
        .build();

    VehicleModelEntity saved = vehicleModelRepository.save(model);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getCode()).isEqualTo("APEX");
    assertThat(saved.getMake().getId()).isEqualTo(nexon.getId());
    assertThat(saved.isActive()).isTrue();
    assertThat(saved.getModelYearTo()).isNull();
  }

  @Test
  void shouldFindByMake() {
    vehicleModelRepository.save(VehicleModelEntity.builder()
        .make(nexon).code("APEX").name("Apex").bodyStyle("SEDAN").modelYearFrom(2019).build());
    vehicleModelRepository.save(VehicleModelEntity.builder()
        .make(nexon).code("CRUISER").name("Cruiser").bodyStyle("SEDAN").modelYearFrom(2020).build());
    vehicleModelRepository.save(VehicleModelEntity.builder()
        .make(velox).code("DRIFT").name("Drift").bodyStyle("SEDAN").modelYearFrom(2019).build());

    assertThat(vehicleModelRepository.findByMake(nexon)).hasSize(2);
    assertThat(vehicleModelRepository.findByMake(velox)).hasSize(1);
  }

  @Test
  void shouldFindByMakeAndCode() {
    vehicleModelRepository.save(VehicleModelEntity.builder()
        .make(nexon).code("SUMMIT").name("Summit").bodyStyle("SUV").modelYearFrom(2021).build());

    assertThat(vehicleModelRepository.findByMakeAndCode(nexon, "SUMMIT")).isPresent();
    assertThat(vehicleModelRepository.findByMakeAndCode(velox, "SUMMIT")).isEmpty();
  }

  @Test
  void shouldEnforceUniqueCodePerMake() {
    vehicleModelRepository.save(VehicleModelEntity.builder()
        .make(nexon).code("TOURING").name("Touring").bodyStyle("SEDAN").modelYearFrom(2022).build());

    assertThatThrownBy(() -> vehicleModelRepository.saveAndFlush(
        VehicleModelEntity.builder()
            .make(nexon).code("TOURING").name("Touring Duplicate").bodyStyle("SEDAN").modelYearFrom(2023).build()
    )).isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void shouldAllowSameCodeForDifferentMakes() {
    vehicleModelRepository.save(VehicleModelEntity.builder()
        .make(nexon).code("ROVER").name("Nexon Rover").bodyStyle("SUV").modelYearFrom(2020).build());

    VehicleModelEntity saved = vehicleModelRepository.save(VehicleModelEntity.builder()
        .make(velox).code("ROVER").name("Velox Rover").bodyStyle("SUV").modelYearFrom(2020).build());

    assertThat(saved.getId()).isNotNull();
  }
}