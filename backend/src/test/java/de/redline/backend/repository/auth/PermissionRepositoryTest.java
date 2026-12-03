package de.redline.backend.repository.auth;

import de.redline.backend.entity.auth.PermissionEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class PermissionRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private PermissionRepository permissionRepository;

  @Test
  void shouldPersistAndRetrievePermission() {
    PermissionEntity permission = PermissionEntity.builder()
        .name("BOOKING_CREATE")
        .category("BOOKING")
        .description("Allows creating new bookings")
        .build();

    PermissionEntity saved = permissionRepository.save(permission);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getName()).isEqualTo("BOOKING_CREATE");
    assertThat(saved.getCategory()).isEqualTo("BOOKING");
  }

  @Test
  void shouldFindByName() {
    permissionRepository.save(PermissionEntity.builder()
        .name("VEHICLE_MANAGE")
        .category("VEHICLE")
        .build());

    assertThat(permissionRepository.findByName("VEHICLE_MANAGE")).isPresent();
    assertThat(permissionRepository.findByName("DOES_NOT_EXIST")).isEmpty();
  }

  @Test
  void shouldFindByCategory() {
    permissionRepository.save(PermissionEntity.builder()
        .name("BOOKING_READ")
        .category("BOOKING")
        .build());
    permissionRepository.save(PermissionEntity.builder()
        .name("BOOKING_CANCEL")
        .category("BOOKING")
        .build());
    permissionRepository.save(PermissionEntity.builder()
        .name("ADMIN_USER_MANAGE")
        .category("ADMIN")
        .build());

    assertThat(permissionRepository.findByCategory("BOOKING")).hasSize(2);
    assertThat(permissionRepository.findByCategory("ADMIN")).hasSize(1);
  }

  @Test
  void shouldEnforceUniqueName() {
    permissionRepository.save(PermissionEntity.builder()
        .name("REPORT_VIEW")
        .category("REPORT")
        .build());

    assertThatThrownBy(() -> permissionRepository.saveAndFlush(
        PermissionEntity.builder()
            .name("REPORT_VIEW")
            .category("REPORT")
            .build()
    )).isInstanceOf(DataIntegrityViolationException.class);
  }
}