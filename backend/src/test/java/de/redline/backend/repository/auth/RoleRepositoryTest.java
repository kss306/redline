package de.redline.backend.repository.auth;

import de.redline.backend.entity.auth.RoleEntity;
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
class RoleRepositoryTest extends AbstractRepositoryTest {

    @Autowired private RoleRepository roleRepository;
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
    void shouldPersistAndRetrieveRole() {
        RoleEntity role = RoleEntity.builder()
                .tenant(tenantA)
                .name("STATION_MANAGER")
                .description("Manages a rental station")
                .systemRole(false)
                .build();

        RoleEntity saved = roleRepository.save(role);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("STATION_MANAGER");
        assertThat(saved.isSystemRole()).isFalse();
    }

    @Test
    void shouldFindByTenantAndName() {
        roleRepository.save(RoleEntity.builder()
                .tenant(tenantA).name("ADMIN").description("Administrator").systemRole(true).build());

        assertThat(roleRepository.findByTenantAndName(tenantA, "ADMIN")).isPresent();
        assertThat(roleRepository.findByTenantAndName(tenantA, "UNKNOWN")).isEmpty();
        assertThat(roleRepository.findByTenantAndName(tenantB, "ADMIN")).isEmpty();
    }

    @Test
    void shouldFindByTenant() {
        roleRepository.save(RoleEntity.builder()
                .tenant(tenantA).name("ADMIN").systemRole(true).build());
        roleRepository.save(RoleEntity.builder()
                .tenant(tenantA).name("AGENT").systemRole(false).build());
        roleRepository.save(RoleEntity.builder()
                .tenant(tenantB).name("ADMIN").systemRole(true).build());

        assertThat(roleRepository.findByTenant(tenantA)).hasSize(2);
        assertThat(roleRepository.findByTenant(tenantB)).hasSize(1);
    }

    @Test
    void shouldEnforceUniqueNamePerTenant() {
        roleRepository.save(RoleEntity.builder()
                .tenant(tenantA).name("DISPATCHER").systemRole(false).build());

        assertThatThrownBy(() -> roleRepository.saveAndFlush(
                RoleEntity.builder()
                        .tenant(tenantA).name("DISPATCHER").systemRole(false).build()
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAllowSameNameForDifferentTenants() {
        roleRepository.save(RoleEntity.builder()
                .tenant(tenantA).name("VIEWER").systemRole(false).build());

        RoleEntity saved = roleRepository.save(RoleEntity.builder()
                .tenant(tenantB).name("VIEWER").systemRole(false).build());

        assertThat(saved.getId()).isNotNull();
    }
}
