package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.fleet.VehicleEquipmentAssignmentEntity;
import de.redline.backend.entity.fleet.VehicleEquipmentTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleEquipmentAssignmentRepository extends JpaRepository<VehicleEquipmentAssignmentEntity, Long> {

    List<VehicleEquipmentAssignmentEntity> findByVehicle(FleetVehicleEntity vehicle);

    List<VehicleEquipmentAssignmentEntity> findByEquipmentType(VehicleEquipmentTypeEntity equipmentType);
}
