package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.fleet.MaintenanceScheduleEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenanceScheduleRepository extends JpaRepository<MaintenanceScheduleEntity, Long> {

    List<MaintenanceScheduleEntity> findByVehicle(FleetVehicleEntity vehicle);

    List<MaintenanceScheduleEntity> findByTenantAndStatus(TenantEntity tenant, String status);

    List<MaintenanceScheduleEntity> findByTenantAndMaintenanceType(TenantEntity tenant, String maintenanceType);
}
