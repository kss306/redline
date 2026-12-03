package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.DamageReportEntity;
import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DamageReportRepository extends JpaRepository<DamageReportEntity, Long> {

    List<DamageReportEntity> findByVehicle(FleetVehicleEntity vehicle);

    List<DamageReportEntity> findByTenantAndRepairStatus(TenantEntity tenant, String repairStatus);
}
