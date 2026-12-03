package de.redline.backend.repository.audit;

import de.redline.backend.entity.auth.AppUserEntity;
import de.redline.backend.entity.audit.AuditLogEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.auth.AppUserRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AuditLogRepositoryTest extends AbstractRepositoryTest {

    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private TenantRepository tenantRepository;
    @Autowired private AppUserRepository appUserRepository;

    private TenantEntity tenant;
    private AppUserEntity user;

    @BeforeEach
    void setUp() {
        tenant = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());
        user = appUserRepository.save(AppUserEntity.builder()
                .tenant(tenant).username("j.doe").email("j.doe@redline.de")
                .firstName("John").lastName("Doe").passwordHash("hash").build());
    }

    @Test
    void shouldPersistAuditLogWithUser() {
        AuditLogEntity log = AuditLogEntity.builder()
                .tenant(tenant)
                .user(user)
                .actionType("BOOKING_CREATED")
                .entityType("RENTAL_BOOKING")
                .entityId(42L)
                .newValue("{\"bookingRef\":\"RL-2026-00001\",\"status\":\"CONFIRMED\"}")
                .ipAddress("192.168.1.100")
                .build();

        AuditLogEntity saved = auditLogRepository.save(log);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getActionType()).isEqualTo("BOOKING_CREATED");
        assertThat(saved.getUser().getUsername()).isEqualTo("j.doe");
        assertThat(saved.getOccurredAt()).isNotNull();
    }

    @Test
    void shouldPersistAuditLogWithoutUser() {
        AuditLogEntity saved = auditLogRepository.save(AuditLogEntity.builder()
                .tenant(tenant)
                .actionType("SYSTEM_MAINTENANCE_TRIGGERED")
                .entityType("FLEET_VEHICLE")
                .entityId(7L)
                .newValue("{\"status\":\"MAINTENANCE\"}")
                .build());

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getUser()).isNull();
    }

    @Test
    void shouldFindByTenantAndActionType() {
        auditLogRepository.save(AuditLogEntity.builder()
                .tenant(tenant).user(user).actionType("BOOKING_CREATED")
                .entityType("RENTAL_BOOKING").entityId(1L).build());
        auditLogRepository.save(AuditLogEntity.builder()
                .tenant(tenant).user(user).actionType("BOOKING_CANCELLED")
                .entityType("RENTAL_BOOKING").entityId(2L).build());
        auditLogRepository.save(AuditLogEntity.builder()
                .tenant(tenant).user(user).actionType("BOOKING_CREATED")
                .entityType("RENTAL_BOOKING").entityId(3L).build());

        assertThat(auditLogRepository.findByTenantAndActionType(tenant, "BOOKING_CREATED")).hasSize(2);
        assertThat(auditLogRepository.findByTenantAndActionType(tenant, "BOOKING_CANCELLED")).hasSize(1);
    }

    @Test
    void shouldFindByTenantAndEntityTypeAndEntityId() {
        auditLogRepository.save(AuditLogEntity.builder()
                .tenant(tenant).actionType("VEHICLE_STATUS_CHANGED")
                .entityType("FLEET_VEHICLE").entityId(10L)
                .oldValue("{\"status\":\"AVAILABLE\"}").newValue("{\"status\":\"IN_USE\"}").build());
        auditLogRepository.save(AuditLogEntity.builder()
                .tenant(tenant).actionType("VEHICLE_STATUS_CHANGED")
                .entityType("FLEET_VEHICLE").entityId(10L)
                .oldValue("{\"status\":\"IN_USE\"}").newValue("{\"status\":\"AVAILABLE\"}").build());

        assertThat(auditLogRepository.findByTenantAndEntityTypeAndEntityId(tenant, "FLEET_VEHICLE", 10L)).hasSize(2);
        assertThat(auditLogRepository.findByTenantAndEntityTypeAndEntityId(tenant, "FLEET_VEHICLE", 99L)).isEmpty();
    }

    @Test
    void shouldFindByUser() {
        auditLogRepository.save(AuditLogEntity.builder()
                .tenant(tenant).user(user).actionType("USER_LOGIN")
                .entityType("APP_USER").entityId(user.getId()).build());

        assertThat(auditLogRepository.findByUser(user)).hasSize(1);
    }
}
