package de.redline.backend.repository;

import de.redline.backend.entity.FleetVehicleEntity;
import de.redline.backend.entity.TenantEntity;
import de.redline.backend.entity.VehicleCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FleetVehicleRepository extends JpaRepository<FleetVehicleEntity, Long> {

  Optional<FleetVehicleEntity> findByTenantAndVin(TenantEntity tenant, String vin);

  List<FleetVehicleEntity> findByTenantAndCurrentStatus(TenantEntity tenant, String currentStatus);

  List<FleetVehicleEntity> findByTenantAndCategory(TenantEntity tenant, VehicleCategoryEntity category);

  @Query("""
    SELECT v FROM FleetVehicleEntity v
    WHERE v.tenant = :tenant
    AND (:status IS NULL OR v.currentStatus = :status)
    AND (:category IS NULL OR v.category = :category)
    ORDER BY v.id ASC
    """)
  List<FleetVehicleEntity> findByTenantWithFilters(
      @Param("tenant") TenantEntity tenant,
      @Param("status") String status,
      @Param("category") VehicleCategoryEntity category
  );

}