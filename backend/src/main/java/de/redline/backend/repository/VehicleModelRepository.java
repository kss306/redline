package de.redline.backend.repository;

import de.redline.backend.entity.VehicleMakeEntity;
import de.redline.backend.entity.VehicleModelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleModelRepository extends JpaRepository<VehicleModelEntity, Long> {

  List<VehicleModelEntity> findByMake(VehicleMakeEntity make);

  Optional<VehicleModelEntity> findByMakeAndCode(VehicleMakeEntity make, String code);
}