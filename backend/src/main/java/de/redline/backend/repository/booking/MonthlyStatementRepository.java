package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.MonthlyStatementEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonthlyStatementRepository extends JpaRepository<MonthlyStatementEntity, Long> {

    Optional<MonthlyStatementEntity> findByTenantAndMonthYear(TenantEntity tenant, String monthYear);

    List<MonthlyStatementEntity> findByTenantAndFinalized(TenantEntity tenant, boolean finalized);
}
