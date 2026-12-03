package de.redline.backend.repository;

import de.redline.backend.entity.FleetVehicleEntity;
import de.redline.backend.entity.TenantEntity;
import de.redline.backend.entity.VehicleCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FleetVehicleRepository extends JpaRepository<FleetVehicleEntity, Long> {

  Optional<FleetVehicleEntity> findByTenantAndVin(TenantEntity tenant, String vin);

  List<FleetVehicleEntity> findByTenantAndCurrentStatus(TenantEntity tenant, String currentStatus);

  List<FleetVehicleEntity> findByTenantAndCategory(TenantEntity tenant, VehicleCategoryEntity category);
}