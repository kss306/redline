package de.redline.backend.repository.config;

import de.redline.backend.entity.config.ConfigBundleEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConfigBundleRepository extends JpaRepository<ConfigBundleEntity, Long> {

    Optional<ConfigBundleEntity> findByTenantAndBundleKey(TenantEntity tenant, String bundleKey);

    List<ConfigBundleEntity> findByTenant(TenantEntity tenant);
}
