package de.redline.backend.service;

import de.redline.backend.dto.request.StartTestRunRequest;
import de.redline.backend.dto.response.TestRunResponse;
import de.redline.backend.entity.session.TestRunEntity;
import de.redline.backend.entity.session.TestRunStatus;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.exception.TestRunNotFoundException;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.session.TestRunRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoadTestService {

  private final TenantRepository tenantRepository;
  private final CustomerRepository customerRepository;
  private final TestRunRepository testRunRepository;
  private final SessionService sessionService;

  public TestRunResponse startTestRun(StartTestRunRequest request) {
    var tenant = tenantRepository.findBySlug(request.tenantSlug())
        .orElseThrow(() -> new TenantNotFoundException(request.tenantSlug()));

    var customer = customerRepository.findFirstByTenant(tenant)
        .orElseThrow(() -> new TenantNotFoundException(
            "Keine Kunden für Tenant: " + request.tenantSlug()));

    var testRun = testRunRepository.save(TestRunEntity.builder()
        .tenantSlug(request.tenantSlug())
        .requestedSessions(request.sessionCount())
        .concurrency(request.concurrency())
        .build());

    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger errorCount = new AtomicInteger(0);
    CountDownLatch startGun = new CountDownLatch(1);
    CountDownLatch finishLine = new CountDownLatch(request.sessionCount());
    ExecutorService executor = Executors.newFixedThreadPool(request.concurrency());

    for (int i = 0; i < request.sessionCount(); i++) {
      executor.submit(() -> {
        try {
          startGun.await();
          sessionService.openSession(customer.getId(), request.tenantSlug(), "LoadTest/1.0");
          successCount.incrementAndGet();
        } catch (Throwable t) {
          errorCount.incrementAndGet();
          log.debug("Session-Fehler im Load Test: {}", t.getMessage());
        } finally {
          finishLine.countDown();
        }
      });
    }

    long startMs = System.currentTimeMillis();
    startGun.countDown();

    try {
      finishLine.await(60, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.warn("Load Test unterbrochen nach: {}ms", System.currentTimeMillis() - startMs);
    }

    executor.shutdown();

    long durationMs = System.currentTimeMillis() - startMs;
    double throughput = durationMs > 0 ? successCount.get() * 1000.0 / durationMs : 0.0;

    testRun.setStatus(TestRunStatus.COMPLETED);
    testRun.setSuccessCount(successCount.get());
    testRun.setErrorCount(errorCount.get());
    testRun.setDurationMs(durationMs);
    testRun.setThroughputPerSecond(throughput);
    testRun.setCompletedAt(LocalDateTime.now());

    var saved = testRunRepository.save(testRun);
    log.info("Load Test abgeschlossen: tenant={}, success={}, errors={}, {}ms, {}/s",
        request.tenantSlug(), successCount.get(), errorCount.get(), durationMs,
        String.format("%.1f", throughput));

    return toResponse(saved);
  }

  @Transactional(readOnly = true)
  public TestRunResponse getTestRun(Long id) {
    return testRunRepository.findById(id)
        .map(this::toResponse)
        .orElseThrow(() -> new TestRunNotFoundException(id));
  }

  private TestRunResponse toResponse(TestRunEntity entity) {
    return new TestRunResponse(
        entity.getId(),
        entity.getTenantSlug(),
        entity.getStatus().name(),
        entity.getRequestedSessions(),
        entity.getConcurrency(),
        entity.getSuccessCount(),
        entity.getErrorCount(),
        entity.getDurationMs(),
        entity.getThroughputPerSecond(),
        entity.getStartedAt(),
        entity.getCompletedAt()
    );
  }
}