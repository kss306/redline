package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.VehicleMakeEntity;
import de.redline.backend.entity.fleet.VehicleModelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleModelRepository extends JpaRepository<VehicleModelEntity, Long> {

  List<VehicleModelEntity> findByMake(VehicleMakeEntity make);

  Optional<VehicleModelEntity> findByMakeAndCode(VehicleMakeEntity make, String code);
}