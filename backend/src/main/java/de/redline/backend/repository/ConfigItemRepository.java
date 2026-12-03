package de.redline.backend.repository;

import de.redline.backend.entity.ConfigBundleEntity;
import de.redline.backend.entity.ConfigItemEntity;
import de.redline.backend.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConfigItemRepository extends JpaRepository<ConfigItemEntity, Long> {

    List<ConfigItemEntity> findByBundle(ConfigBundleEntity bundle);

    Optional<ConfigItemEntity> findByBundleAndItemKey(ConfigBundleEntity bundle, String itemKey);

    List<ConfigItemEntity> findByTenant(TenantEntity tenant);
}
