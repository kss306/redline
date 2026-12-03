package de.redline.backend.repository.auth;

import de.redline.backend.entity.auth.RoleEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<RoleEntity, Long> {

    Optional<RoleEntity> findByTenantAndName(TenantEntity tenant, String name);

    List<RoleEntity> findByTenant(TenantEntity tenant);
}
