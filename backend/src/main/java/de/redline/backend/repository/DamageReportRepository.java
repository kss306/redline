package de.redline.backend.repository;

import de.redline.backend.entity.DamageReportEntity;
import de.redline.backend.entity.FleetVehicleEntity;
import de.redline.backend.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DamageReportRepository extends JpaRepository<DamageReportEntity, Long> {

    List<DamageReportEntity> findByVehicle(FleetVehicleEntity vehicle);

    List<DamageReportEntity> findByTenantAndRepairStatus(TenantEntity tenant, String repairStatus);
}
