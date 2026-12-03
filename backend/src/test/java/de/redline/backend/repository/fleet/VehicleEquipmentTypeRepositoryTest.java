package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.VehicleEquipmentTypeEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class VehicleEquipmentTypeRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private VehicleEquipmentTypeRepository vehicleEquipmentTypeRepository;

  @Test
  void shouldPersistAndRetrieveEquipmentType() {
    VehicleEquipmentTypeEntity equipmentType = VehicleEquipmentTypeEntity.builder()
        .code("NAVIGATION")
        .name("Navigation System")
        .category("TECH")
        .searchable(true)
        .sortOrder(1)
        .build();

    VehicleEquipmentTypeEntity saved = vehicleEquipmentTypeRepository.save(equipmentType);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getCode()).isEqualTo("NAVIGATION");
    assertThat(saved.isActive()).isTrue();
  }

  @Test
  void shouldFindByCode() {
    vehicleEquipmentTypeRepository.save(VehicleEquipmentTypeEntity.builder()
        .code("SUNROOF")
        .name("Sunroof")
        .category("COMFORT")
        .sortOrder(2)
        .build());

    assertThat(vehicleEquipmentTypeRepository.findByCode("SUNROOF")).isPresent();
    assertThat(vehicleEquipmentTypeRepository.findByCode("DOES_NOT_EXIST")).isEmpty();
  }

  @Test
  void shouldFindByCategory() {
    vehicleEquipmentTypeRepository.save(VehicleEquipmentTypeEntity.builder()
        .code("REAR_CAMERA")
        .name("Rear Camera")
        .category("SAFETY")
        .sortOrder(1)
        .build());
    vehicleEquipmentTypeRepository.save(VehicleEquipmentTypeEntity.builder()
        .code("BLIND_SPOT")
        .name("Blind Spot Detection")
        .category("SAFETY")
        .sortOrder(2)
        .build());
    vehicleEquipmentTypeRepository.save(VehicleEquipmentTypeEntity.builder()
        .code("CLIMATE")
        .name("Climate Control")
        .category("COMFORT")
        .sortOrder(1)
        .build());

    assertThat(vehicleEquipmentTypeRepository.findByCategory("SAFETY")).hasSize(2);
    assertThat(vehicleEquipmentTypeRepository.findByCategory("COMFORT")).hasSize(1);
  }

  @Test
  void shouldEnforceUniqueCode() {
    vehicleEquipmentTypeRepository.save(VehicleEquipmentTypeEntity.builder()
        .code("PARKING_SENSORS")
        .name("Parking Sensors")
        .category("SAFETY")
        .sortOrder(3)
        .build());

    assertThatThrownBy(() -> vehicleEquipmentTypeRepository.saveAndFlush(
        VehicleEquipmentTypeEntity.builder()
            .code("PARKING_SENSORS")
            .name("Duplicate")
            .category("SAFETY")
            .sortOrder(4)
            .build()
    )).isInstanceOf(DataIntegrityViolationException.class);
  }
}