package de.redline.backend.repository.auth;

import de.redline.backend.entity.auth.PermissionEntity;
import de.redline.backend.entity.auth.RoleEntity;
import de.redline.backend.entity.auth.RolePermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolePermissionRepository extends JpaRepository<RolePermissionEntity, Long> {

    List<RolePermissionEntity> findByRole(RoleEntity role);

    List<RolePermissionEntity> findByPermission(PermissionEntity permission);
}
