package de.redline.backend.repository;

import de.redline.backend.entity.AppUserEntity;
import de.redline.backend.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUserEntity, Long> {

    Optional<AppUserEntity> findByTenantAndUsername(TenantEntity tenant, String username);

    Optional<AppUserEntity> findByTenantAndEmail(TenantEntity tenant, String email);
}
