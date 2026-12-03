package de.redline.backend.repository.fleet;

import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.fleet.InspectionRecordEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InspectionRecordRepository extends JpaRepository<InspectionRecordEntity, Long> {

    List<InspectionRecordEntity> findByVehicle(FleetVehicleEntity vehicle);

    List<InspectionRecordEntity> findByTenantAndResult(TenantEntity tenant, String result);

    List<InspectionRecordEntity> findByTenantAndInspectionType(TenantEntity tenant, String inspectionType);
}
