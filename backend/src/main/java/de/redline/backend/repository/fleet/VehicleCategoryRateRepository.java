package de.redline.backend.repository.fleet;

import de.redline.backend.entity.booking.RatePlanEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.fleet.VehicleCategoryRateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleCategoryRateRepository extends JpaRepository<VehicleCategoryRateEntity, Long> {

    List<VehicleCategoryRateEntity> findByCategory(VehicleCategoryEntity category);

    List<VehicleCategoryRateEntity> findByRatePlan(RatePlanEntity ratePlan);
}
