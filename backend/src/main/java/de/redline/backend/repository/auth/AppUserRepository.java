package de.redline.backend.repository.auth;

import de.redline.backend.entity.auth.AppUserEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUserEntity, Long> {

    Optional<AppUserEntity> findByTenantAndUsername(TenantEntity tenant, String username);

    Optional<AppUserEntity> findByTenantAndEmail(TenantEntity tenant, String email);
}
