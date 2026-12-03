package de.redline.backend.service.generator;

import de.redline.backend.entity.auth.AppUserEntity;
import de.redline.backend.entity.auth.PermissionEntity;
import de.redline.backend.entity.auth.RoleEntity;
import de.redline.backend.entity.auth.RolePermissionEntity;
import de.redline.backend.entity.auth.UserRoleAssignmentEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.auth.AppUserRepository;
import de.redline.backend.repository.auth.RolePermissionRepository;
import de.redline.backend.repository.auth.RoleRepository;
import de.redline.backend.repository.auth.UserRoleAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthDataGenerator {

  private final RoleRepository roleRepository;
  private final RolePermissionRepository rolePermissionRepository;
  private final AppUserRepository appUserRepository;
  private final UserRoleAssignmentRepository userRoleAssignmentRepository;

  public List<RoleEntity> getOrCreateRoles(TenantEntity tenant,
      List<PermissionEntity> permissions) {
    List<RoleEntity> existing = roleRepository.findByTenant(tenant);
    if (!existing.isEmpty()) {
      return existing;
    }
    RoleEntity agentRole   = roleRepository.save(RoleEntity.builder()
        .tenant(tenant).name("AGENT").systemRole(false).build());
    RoleEntity managerRole = roleRepository.save(RoleEntity.builder()
        .tenant(tenant).name("MANAGER").systemRole(false).build());
    RoleEntity adminRole   = roleRepository.save(RoleEntity.builder()
        .tenant(tenant).name("ADMIN").systemRole(true).build());

    permissions.forEach(p -> rolePermissionRepository.save(
        RolePermissionEntity.builder().role(adminRole).permission(p).tenant(tenant).build()));
    permissions.subList(0, Math.min(6, permissions.size())).forEach(p -> rolePermissionRepository.save(
        RolePermissionEntity.builder().role(managerRole).permission(p).tenant(tenant).build()));
    permissions.subList(0, Math.min(4, permissions.size())).forEach(p -> rolePermissionRepository.save(
        RolePermissionEntity.builder().role(agentRole).permission(p).tenant(tenant).build()));

    return List.of(agentRole, managerRole, adminRole);
  }

  public void getOrCreateUsers(TenantEntity tenant, List<RoleEntity> roles) {
    if (appUserRepository.findByTenantAndUsername(
        tenant, "admin-" + tenant.getSlug()).isPresent()) {
      return;
    }
    String[][] userDefs = {
        {"admin",   "Admin",   "User"},
        {"manager", "Manager", "User"},
        {"agent1",  "Agent",   "One"},
        {"agent2",  "Agent",   "Two"}
    };
    for (String[] ud : userDefs) {
      AppUserEntity user = appUserRepository.save(AppUserEntity.builder()
          .tenant(tenant)
          .username(ud[0] + "-" + tenant.getSlug())
          .email(ud[0] + "@" + tenant.getSlug() + ".example")
          .firstName(ud[1]).lastName(ud[2])
          .passwordHash("$2a$10$placeholder_hash_for_test_data_only")
          .build());
      RoleEntity role = ud[0].startsWith("admin")   ? roles.get(2)
          : ud[0].startsWith("manager") ? roles.get(1)
          : roles.get(0);
      userRoleAssignmentRepository.save(UserRoleAssignmentEntity.builder()
          .user(user).role(role).tenant(tenant).build());
    }
  }
}
