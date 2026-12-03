package de.redline.backend.repository.fleet;

import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.VehicleMakeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleMakeRepository extends JpaRepository<VehicleMakeEntity, Long> {

  List<VehicleMakeEntity> findByTenant(TenantEntity tenant);

  Optional<VehicleMakeEntity> findByTenantAndCode(TenantEntity tenant, String code);
}