package de.redline.backend.repository.audit;

import de.redline.backend.entity.auth.AppUserEntity;
import de.redline.backend.entity.audit.AuditLogEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {

    List<AuditLogEntity> findByTenantAndActionType(TenantEntity tenant, String actionType);

    List<AuditLogEntity> findByTenantAndEntityTypeAndEntityId(TenantEntity tenant, String entityType, Long entityId);

    List<AuditLogEntity> findByUser(AppUserEntity user);
}
