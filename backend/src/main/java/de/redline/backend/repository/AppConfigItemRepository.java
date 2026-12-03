package de.redline.backend.repository;

import de.redline.backend.entity.AppConfigBundleEntity;
import de.redline.backend.entity.AppConfigItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppConfigItemRepository extends JpaRepository<AppConfigItemEntity, Long> {

    List<AppConfigItemEntity> findByBundle(AppConfigBundleEntity bundle);

    Optional<AppConfigItemEntity> findByBundleAndItemKey(AppConfigBundleEntity bundle, String itemKey);

    List<AppConfigItemEntity> findByPubliclyAccessible(boolean publiclyAccessible);
}
