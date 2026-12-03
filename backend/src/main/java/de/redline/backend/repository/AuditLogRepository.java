package de.redline.backend.repository;

import de.redline.backend.entity.AppUserEntity;
import de.redline.backend.entity.AuditLogEntity;
import de.redline.backend.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {

    List<AuditLogEntity> findByTenantAndActionType(TenantEntity tenant, String actionType);

    List<AuditLogEntity> findByTenantAndEntityTypeAndEntityId(TenantEntity tenant, String entityType, Long entityId);

    List<AuditLogEntity> findByUser(AppUserEntity user);
}
