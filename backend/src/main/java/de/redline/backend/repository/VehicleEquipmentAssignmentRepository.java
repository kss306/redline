package de.redline.backend.repository;

import de.redline.backend.entity.FleetVehicleEntity;
import de.redline.backend.entity.VehicleEquipmentAssignmentEntity;
import de.redline.backend.entity.VehicleEquipmentTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleEquipmentAssignmentRepository extends JpaRepository<VehicleEquipmentAssignmentEntity, Long> {

    List<VehicleEquipmentAssignmentEntity> findByVehicle(FleetVehicleEntity vehicle);

    List<VehicleEquipmentAssignmentEntity> findByEquipmentType(VehicleEquipmentTypeEntity equipmentType);
}
