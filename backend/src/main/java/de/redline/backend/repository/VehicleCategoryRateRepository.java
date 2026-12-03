package de.redline.backend.repository;

import de.redline.backend.entity.RatePlanEntity;
import de.redline.backend.entity.VehicleCategoryEntity;
import de.redline.backend.entity.VehicleCategoryRateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleCategoryRateRepository extends JpaRepository<VehicleCategoryRateEntity, Long> {

    List<VehicleCategoryRateEntity> findByCategory(VehicleCategoryEntity category);

    List<VehicleCategoryRateEntity> findByRatePlan(RatePlanEntity ratePlan);
}
