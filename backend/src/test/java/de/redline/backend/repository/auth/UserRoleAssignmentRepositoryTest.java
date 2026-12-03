package de.redline.backend.repository.auth;

import de.redline.backend.entity.auth.AppUserEntity;
import de.redline.backend.entity.auth.RoleEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.auth.UserRoleAssignmentEntity;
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
class UserRoleAssignmentRepositoryTest extends AbstractRepositoryTest {

    @Autowired private UserRoleAssignmentRepository userRoleAssignmentRepository;
    @Autowired private AppUserRepository appUserRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private TenantRepository tenantRepository;

    private TenantEntity tenant;
    private AppUserEntity userA;
    private AppUserEntity userB;
    private RoleEntity adminRole;
    private RoleEntity agentRole;

    @BeforeEach
    void setUp() {
        tenant = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());
        userA = appUserRepository.save(AppUserEntity.builder()
                .tenant(tenant).username("j.doe").email("j.doe@redline.de")
                .firstName("John").lastName("Doe").passwordHash("hash").build());
        userB = appUserRepository.save(AppUserEntity.builder()
                .tenant(tenant).username("a.smith").email("a.smith@redline.de")
                .firstName("Alice").lastName("Smith").passwordHash("hash").build());
        adminRole = roleRepository.save(RoleEntity.builder()
                .tenant(tenant).name("ADMIN").systemRole(true).build());
        agentRole = roleRepository.save(RoleEntity.builder()
                .tenant(tenant).name("AGENT").systemRole(false).build());
    }

    @Test
    void shouldAssignRoleToUser() {
        UserRoleAssignmentEntity assignment = UserRoleAssignmentEntity.builder()
                .user(userA)
                .role(adminRole)
                .tenant(tenant)
                .assignedBy(userB)
                .build();

        UserRoleAssignmentEntity saved = userRoleAssignmentRepository.save(assignment);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getUser().getUsername()).isEqualTo("j.doe");
        assertThat(saved.getRole().getName()).isEqualTo("ADMIN");
        assertThat(saved.getAssignedAt()).isNotNull();
    }

    @Test
    void shouldFindByUser() {
        userRoleAssignmentRepository.save(UserRoleAssignmentEntity.builder()
                .user(userA).role(adminRole).tenant(tenant).build());
        userRoleAssignmentRepository.save(UserRoleAssignmentEntity.builder()
                .user(userA).role(agentRole).tenant(tenant).build());
        userRoleAssignmentRepository.save(UserRoleAssignmentEntity.builder()
                .user(userB).role(agentRole).tenant(tenant).build());

        assertThat(userRoleAssignmentRepository.findByUser(userA)).hasSize(2);
        assertThat(userRoleAssignmentRepository.findByUser(userB)).hasSize(1);
    }

    @Test
    void shouldFindByRole() {
        userRoleAssignmentRepository.save(UserRoleAssignmentEntity.builder()
                .user(userA).role(agentRole).tenant(tenant).build());
        userRoleAssignmentRepository.save(UserRoleAssignmentEntity.builder()
                .user(userB).role(agentRole).tenant(tenant).build());

        assertThat(userRoleAssignmentRepository.findByRole(agentRole)).hasSize(2);
        assertThat(userRoleAssignmentRepository.findByRole(adminRole)).isEmpty();
    }

    @Test
    void shouldEnforceUniqueUserRoleCombination() {
        userRoleAssignmentRepository.save(UserRoleAssignmentEntity.builder()
                .user(userA).role(adminRole).tenant(tenant).build());

        assertThatThrownBy(() -> userRoleAssignmentRepository.saveAndFlush(
                UserRoleAssignmentEntity.builder()
                        .user(userA).role(adminRole).tenant(tenant).build()
        )).isInstanceOf(DataIntegrityViolationException.class);
    }
}
