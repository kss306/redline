package de.redline.backend.repository.session;

import de.redline.backend.entity.session.TestRunEntity;
import de.redline.backend.entity.session.TestRunStatus;
import de.redline.backend.repository.AbstractRepositoryTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TestRunRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private TestRunRepository testRunRepository;

  @Test
  void shouldPersistTestRunWithDefaultRunningStatus() {
    TestRunEntity saved = testRunRepository.save(TestRunEntity.builder()
        .tenantSlug("redline-central")
        .requestedSessions(20)
        .concurrency(5)
        .build());

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getStatus()).isEqualTo(TestRunStatus.RUNNING);
    assertThat(saved.getSuccessCount()).isZero();
    assertThat(saved.getErrorCount()).isZero();
    assertThat(saved.getStartedAt()).isNotNull();
    assertThat(saved.getCompletedAt()).isNull();
  }

  @Test
  void shouldFindByTenantSlugOrderedByStartedAtDesc() {
    testRunRepository.save(TestRunEntity.builder()
        .tenantSlug("redline-central")
        .requestedSessions(10)
        .concurrency(2)
        .status(TestRunStatus.COMPLETED)
        .build());

    testRunRepository.save(TestRunEntity.builder()
        .tenantSlug("redline-central")
        .requestedSessions(50)
        .concurrency(10)
        .status(TestRunStatus.COMPLETED)
        .build());

    testRunRepository.save(TestRunEntity.builder()
        .tenantSlug("redline-north")
        .requestedSessions(5)
        .concurrency(1)
        .status(TestRunStatus.COMPLETED)
        .build());

    var results = testRunRepository
        .findByTenantSlugOrderByStartedAtDesc("redline-central");

    assertThat(results).hasSize(2);
    assertThat(results).allMatch(r -> r.getTenantSlug().equals("redline-central"));
  }

  @Test
  void shouldFindByStatus() {
    testRunRepository.save(TestRunEntity.builder()
        .tenantSlug("redline-central")
        .requestedSessions(10)
        .concurrency(2)
        .status(TestRunStatus.COMPLETED)
        .build());

    testRunRepository.save(TestRunEntity.builder()
        .tenantSlug("redline-north")
        .requestedSessions(5)
        .concurrency(1)
        .status(TestRunStatus.FAILED)
        .build());

    testRunRepository.save(TestRunEntity.builder()
        .tenantSlug("redline-west")
        .requestedSessions(20)
        .concurrency(5)
        .status(TestRunStatus.RUNNING)
        .build());

    assertThat(testRunRepository.findByStatus(TestRunStatus.COMPLETED)).hasSize(1);
    assertThat(testRunRepository.findByStatus(TestRunStatus.FAILED)).hasSize(1);
    assertThat(testRunRepository.findByStatus(TestRunStatus.RUNNING)).hasSize(1);
  }
}