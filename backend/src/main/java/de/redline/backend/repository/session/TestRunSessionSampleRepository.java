package de.redline.backend.repository.session;

import de.redline.backend.entity.session.TestRunEntity;
import de.redline.backend.entity.session.TestRunSessionSampleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestRunSessionSampleRepository
    extends JpaRepository<TestRunSessionSampleEntity, Long> {

  List<TestRunSessionSampleEntity> findByTestRunOrderBySessionIndexAsc(TestRunEntity testRun);

  long countByTestRunAndSuccessTrue(TestRunEntity testRun);

  long countByTestRunAndSuccessFalse(TestRunEntity testRun);

  void deleteByTestRun(TestRunEntity testRun);
}
