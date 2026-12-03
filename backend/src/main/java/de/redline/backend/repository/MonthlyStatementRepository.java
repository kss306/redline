package de.redline.backend.repository;

import de.redline.backend.entity.MonthlyStatementEntity;
import de.redline.backend.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonthlyStatementRepository extends JpaRepository<MonthlyStatementEntity, Long> {

    Optional<MonthlyStatementEntity> findByTenantAndMonthYear(TenantEntity tenant, String monthYear);

    List<MonthlyStatementEntity> findByTenantAndFinalized(TenantEntity tenant, boolean finalized);
}
