package de.redline.backend.repository;

import de.redline.backend.entity.VehicleEquipmentTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleEquipmentTypeRepository extends JpaRepository<VehicleEquipmentTypeEntity, Long> {

  Optional<VehicleEquipmentTypeEntity> findByCode(String code);

  List<VehicleEquipmentTypeEntity> findByCategory(String category);
}