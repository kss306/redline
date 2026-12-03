package de.redline.backend.repository;

import de.redline.backend.entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PermissionRepository extends JpaRepository<PermissionEntity, Long> {

  Optional<PermissionEntity> findByName(String name);

  List<PermissionEntity> findByCategory(String category);
}