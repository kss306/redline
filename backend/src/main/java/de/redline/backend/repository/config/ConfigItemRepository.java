package de.redline.backend.repository.config;

import de.redline.backend.entity.config.ConfigBundleEntity;
import de.redline.backend.entity.config.ConfigItemEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConfigItemRepository extends JpaRepository<ConfigItemEntity, Long> {

    List<ConfigItemEntity> findByBundle(ConfigBundleEntity bundle);

    Optional<ConfigItemEntity> findByBundleAndItemKey(ConfigBundleEntity bundle, String itemKey);

    List<ConfigItemEntity> findByTenant(TenantEntity tenant);
}
