package de.redline.backend.repository;

import de.redline.backend.entity.PermissionEntity;
import de.redline.backend.entity.RoleEntity;
import de.redline.backend.entity.RolePermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolePermissionRepository extends JpaRepository<RolePermissionEntity, Long> {

    List<RolePermissionEntity> findByRole(RoleEntity role);

    List<RolePermissionEntity> findByPermission(PermissionEntity permission);
}
