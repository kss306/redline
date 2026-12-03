package de.redline.backend.repository.config;

import de.redline.backend.entity.config.AppConfigBundleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppConfigBundleRepository extends JpaRepository<AppConfigBundleEntity, Long> {

    Optional<AppConfigBundleEntity> findByBundleKey(String bundleKey);
}
