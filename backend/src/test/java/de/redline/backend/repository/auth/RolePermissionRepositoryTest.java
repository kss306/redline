package de.redline.backend.repository.auth;

import de.redline.backend.entity.auth.PermissionEntity;
import de.redline.backend.entity.auth.RoleEntity;
import de.redline.backend.entity.auth.RolePermissionEntity;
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
class RolePermissionRepositoryTest extends AbstractRepositoryTest {

    @Autowired private RolePermissionRepository rolePermissionRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PermissionRepository permissionRepository;
    @Autowired private TenantRepository tenantRepository;

    private TenantEntity tenant;
    private RoleEntity adminRole;
    private RoleEntity agentRole;
    private PermissionEntity bookingCreate;
    private PermissionEntity bookingRead;
    private PermissionEntity vehicleManage;

    @BeforeEach
    void setUp() {
        tenant = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());
        adminRole = roleRepository.save(RoleEntity.builder()
                .tenant(tenant).name("ADMIN").systemRole(true).build());
        agentRole = roleRepository.save(RoleEntity.builder()
                .tenant(tenant).name("AGENT").systemRole(false).build());
        bookingCreate = permissionRepository.save(PermissionEntity.builder()
                .name("BOOKING_CREATE").category("BOOKING").build());
        bookingRead = permissionRepository.save(PermissionEntity.builder()
                .name("BOOKING_READ").category("BOOKING").build());
        vehicleManage = permissionRepository.save(PermissionEntity.builder()
                .name("VEHICLE_MANAGE").category("VEHICLE").build());
    }

    @Test
    void shouldAssignPermissionToRole() {
        RolePermissionEntity assignment = RolePermissionEntity.builder()
                .role(adminRole)
                .permission(bookingCreate)
                .tenant(tenant)
                .build();

        RolePermissionEntity saved = rolePermissionRepository.save(assignment);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getRole().getName()).isEqualTo("ADMIN");
        assertThat(saved.getPermission().getName()).isEqualTo("BOOKING_CREATE");
        assertThat(saved.getGrantedAt()).isNotNull();
    }

    @Test
    void shouldFindByRole() {
        rolePermissionRepository.save(RolePermissionEntity.builder()
                .role(adminRole).permission(bookingCreate).tenant(tenant).build());
        rolePermissionRepository.save(RolePermissionEntity.builder()
                .role(adminRole).permission(bookingRead).tenant(tenant).build());
        rolePermissionRepository.save(RolePermissionEntity.builder()
                .role(agentRole).permission(bookingRead).tenant(tenant).build());

        assertThat(rolePermissionRepository.findByRole(adminRole)).hasSize(2);
        assertThat(rolePermissionRepository.findByRole(agentRole)).hasSize(1);
    }

    @Test
    void shouldFindByPermission() {
        rolePermissionRepository.save(RolePermissionEntity.builder()
                .role(adminRole).permission(vehicleManage).tenant(tenant).build());
        rolePermissionRepository.save(RolePermissionEntity.builder()
                .role(agentRole).permission(bookingRead).tenant(tenant).build());

        assertThat(rolePermissionRepository.findByPermission(vehicleManage)).hasSize(1);
        assertThat(rolePermissionRepository.findByPermission(bookingRead)).hasSize(1);
        assertThat(rolePermissionRepository.findByPermission(bookingCreate)).isEmpty();
    }

    @Test
    void shouldEnforceUniqueRolePermissionCombination() {
        rolePermissionRepository.save(RolePermissionEntity.builder()
                .role(adminRole).permission(bookingCreate).tenant(tenant).build());

        assertThatThrownBy(() -> rolePermissionRepository.saveAndFlush(
                RolePermissionEntity.builder()
                        .role(adminRole).permission(bookingCreate).tenant(tenant).build()
        )).isInstanceOf(DataIntegrityViolationException.class);
    }
}
