package de.redline.backend.repository.auth;

import de.redline.backend.entity.auth.AppUserEntity;
import de.redline.backend.entity.tenant.TenantEntity;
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
class AppUserRepositoryTest extends AbstractRepositoryTest {

    @Autowired private AppUserRepository appUserRepository;
    @Autowired private TenantRepository tenantRepository;

    private TenantEntity tenantA;
    private TenantEntity tenantB;

    @BeforeEach
    void setUp() {
        tenantA = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());
        tenantB = tenantRepository.save(TenantEntity.builder()
                .name("Redline Austria GmbH").slug("redline-at").build());
    }

    @Test
    void shouldPersistAndRetrieveAppUser() {
        AppUserEntity user = AppUserEntity.builder()
                .tenant(tenantA)
                .username("j.doe")
                .email("j.doe@redline.de")
                .firstName("John")
                .lastName("Doe")
                .passwordHash("$2a$10$hashedpassword")
                .build();

        AppUserEntity saved = appUserRepository.save(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getUsername()).isEqualTo("j.doe");
        assertThat(saved.isActive()).isTrue();
        assertThat(saved.isLocked()).isFalse();
        assertThat(saved.getFailedLoginCount()).isZero();
    }

    @Test
    void shouldFindByTenantAndUsername() {
        appUserRepository.save(AppUserEntity.builder()
                .tenant(tenantA).username("a.smith").email("a.smith@redline.de")
                .firstName("Alice").lastName("Smith").passwordHash("hash").build());

        assertThat(appUserRepository.findByTenantAndUsername(tenantA, "a.smith")).isPresent();
        assertThat(appUserRepository.findByTenantAndUsername(tenantA, "unknown")).isEmpty();
        assertThat(appUserRepository.findByTenantAndUsername(tenantB, "a.smith")).isEmpty();
    }

    @Test
    void shouldFindByTenantAndEmail() {
        appUserRepository.save(AppUserEntity.builder()
                .tenant(tenantA).username("b.jones").email("b.jones@redline.de")
                .firstName("Bob").lastName("Jones").passwordHash("hash").build());

        assertThat(appUserRepository.findByTenantAndEmail(tenantA, "b.jones@redline.de")).isPresent();
        assertThat(appUserRepository.findByTenantAndEmail(tenantA, "unknown@redline.de")).isEmpty();
    }

    @Test
    void shouldEnforceUniqueUsernamePerTenant() {
        appUserRepository.save(AppUserEntity.builder()
                .tenant(tenantA).username("admin").email("admin1@redline.de")
                .firstName("Admin").lastName("One").passwordHash("hash").build());

        assertThatThrownBy(() -> appUserRepository.saveAndFlush(
                AppUserEntity.builder()
                        .tenant(tenantA).username("admin").email("admin2@redline.de")
                        .firstName("Admin").lastName("Two").passwordHash("hash").build()
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAllowSameUsernameForDifferentTenants() {
        appUserRepository.save(AppUserEntity.builder()
                .tenant(tenantA).username("manager").email("manager@redline-de.de")
                .firstName("Manager").lastName("DE").passwordHash("hash").build());

        AppUserEntity saved = appUserRepository.save(AppUserEntity.builder()
                .tenant(tenantB).username("manager").email("manager@redline-at.at")
                .firstName("Manager").lastName("AT").passwordHash("hash").build());

        assertThat(saved.getId()).isNotNull();
    }
}
