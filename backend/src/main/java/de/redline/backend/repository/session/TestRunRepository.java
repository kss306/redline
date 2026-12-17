package de.redline.backend.repository.session;

import de.redline.backend.entity.session.TestRunEntity;
import de.redline.backend.entity.session.TestRunStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestRunRepository extends JpaRepository<TestRunEntity, Long> {

  List<TestRunEntity> findByTenantSlugOrderByStartedAtDesc(String tenantSlug);

  List<TestRunEntity> findByStatus(TestRunStatus status);

  List<TestRunEntity> findTop20ByOrderByStartedAtDesc();
}