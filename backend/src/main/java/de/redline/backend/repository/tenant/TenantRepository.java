package de.redline.backend.repository.tenant;

import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TenantRepository extends JpaRepository<TenantEntity, Long> {

  Optional<TenantEntity> findBySlug(String slug);
}
