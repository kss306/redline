package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VehicleCategoryRepository extends JpaRepository<VehicleCategoryEntity, Long> {

  Optional<VehicleCategoryEntity> findByCode(String code);
}
