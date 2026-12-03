package de.redline.backend.repository;

import de.redline.backend.entity.RatePlanEntity;
import de.redline.backend.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RatePlanRepository extends JpaRepository<RatePlanEntity, Long> {

    Optional<RatePlanEntity> findByTenantAndRateCode(TenantEntity tenant, String rateCode);

    List<RatePlanEntity> findByTenantAndRateType(TenantEntity tenant, String rateType);

    List<RatePlanEntity> findByTenantAndActive(TenantEntity tenant, boolean active);
}
