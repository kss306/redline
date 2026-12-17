package de.redline.backend.service;

import de.redline.backend.dto.request.StartTestRunRequest;
import de.redline.backend.dto.response.SessionSampleResponse;
import de.redline.backend.dto.response.TestRunResponse;
import de.redline.backend.entity.session.TestRunEntity;
import de.redline.backend.entity.session.TestRunSessionSampleEntity;
import de.redline.backend.entity.session.TestRunStatus;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.exception.TestRunNotFoundException;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.session.TestRunRepository;
import de.redline.backend.repository.session.TestRunSessionSampleRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoadTestService {

  private final TenantRepository tenantRepository;
  private final CustomerRepository customerRepository;
  private final TestRunRepository testRunRepository;
  private final TestRunSessionSampleRepository sampleRepository;
  private final SessionService sessionService;

  private record SampleData(int index, long startMs, long durationMs, boolean success) {}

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

    ConcurrentLinkedQueue<SampleData> sampleQueue = new ConcurrentLinkedQueue<>();
    CountDownLatch startGun = new CountDownLatch(1);
    CountDownLatch finishLine = new CountDownLatch(request.sessionCount());
    ExecutorService executor = Executors.newFixedThreadPool(request.concurrency());

    long testStartMs = System.currentTimeMillis();

    for (int i = 0; i < request.sessionCount(); i++) {
      final int sessionIdx = i;
      executor.submit(() -> {
        try {
          startGun.await();
          long sessionStart = System.currentTimeMillis() - testStartMs;
          long opStart = System.currentTimeMillis();
          boolean ok = true;
          try {
            sessionService.openSession(customer.getId(), request.tenantSlug(), "LoadTest/1.0");
          } catch (Throwable t) {
            ok = false;
            log.debug("Session-Fehler im Load Test: {}", t.getMessage());
          }
          long duration = System.currentTimeMillis() - opStart;
          sampleQueue.add(new SampleData(sessionIdx, sessionStart, duration, ok));
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        } finally {
          finishLine.countDown();
        }
      });
    }

    startGun.countDown();
    try {
      finishLine.await(60, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
    executor.shutdown();

    long totalDurationMs = Math.max(1L, System.currentTimeMillis() - testStartMs);
    List<SampleData> samples = new ArrayList<>(sampleQueue);

    int successCount = (int) samples.stream().filter(SampleData::success).count();
    int errorCount = samples.size() - successCount;
    double throughput = successCount * 1000.0 / totalDurationMs;

    List<Long> sortedDurations = samples.stream()
        .map(SampleData::durationMs)
        .sorted()
        .toList();

    long p50 = percentile(sortedDurations, 50);
    long p95 = percentile(sortedDurations, 95);
    long p99 = percentile(sortedDurations, 99);
    long p999 = percentile(sortedDurations, 99.9);
    long minMs = sortedDurations.isEmpty() ? 0L : sortedDurations.getFirst();
    long maxMs = sortedDurations.isEmpty() ? 0L : sortedDurations.getLast();
    double avgMs = sortedDurations.stream().mapToLong(Long::longValue).average().orElse(0.0);
    double stdDevMs = computeStdDev(sortedDurations, avgMs);

    var sampleEntities = samples.stream()
        .map(s -> TestRunSessionSampleEntity.builder()
            .testRun(testRun)
            .sessionIndex(s.index())
            .startMs(s.startMs())
            .durationMs(s.durationMs())
            .success(s.success())
            .build())
        .toList();
    sampleRepository.saveAll(sampleEntities);

    testRun.setStatus(TestRunStatus.COMPLETED);
    testRun.setSuccessCount(successCount);
    testRun.setErrorCount(errorCount);
    testRun.setDurationMs(totalDurationMs);
    testRun.setThroughputPerSecond(throughput);
    testRun.setP50Ms(p50);
    testRun.setP95Ms(p95);
    testRun.setP99Ms(p99);
    testRun.setP999Ms(p999);
    testRun.setMinMs(minMs);
    testRun.setMaxMs(maxMs);
    testRun.setAvgMs(avgMs);
    testRun.setStdDevMs(stdDevMs);
    testRun.setCompletedAt(LocalDateTime.now());

    var saved = testRunRepository.save(testRun);
    log.info("Load Test: tenant={}, success={}, errors={}, {}ms, P50={}ms, P95={}ms, P99={}ms",
        request.tenantSlug(), successCount, errorCount, totalDurationMs, p50, p95, p99);

    return toDetailResponse(saved, sampleEntities);
  }

  @Transactional(readOnly = true)
  public TestRunResponse getTestRun(Long id) {
    var testRun = testRunRepository.findById(id)
        .orElseThrow(() -> new TestRunNotFoundException(id));
    var samples = sampleRepository.findByTestRunOrderBySessionIndexAsc(testRun);
    return toDetailResponse(testRun, samples);
  }

  @Transactional(readOnly = true)
  public List<TestRunResponse> getRecentTestRuns() {
    return testRunRepository.findTop20ByOrderByStartedAtDesc()
        .stream()
        .map(this::toSummaryResponse)
        .toList();
  }

  private TestRunResponse toDetailResponse(
      TestRunEntity entity, List<TestRunSessionSampleEntity> samples) {
    return new TestRunResponse(
        entity.getId(), entity.getTenantSlug(), entity.getStatus().name(),
        entity.getRequestedSessions(), entity.getConcurrency(),
        entity.getSuccessCount(), entity.getErrorCount(),
        entity.getDurationMs(), entity.getThroughputPerSecond(),
        entity.getStartedAt(), entity.getCompletedAt(),
        entity.getP50Ms(), entity.getP95Ms(), entity.getP99Ms(), entity.getP999Ms(),
        entity.getMinMs(), entity.getMaxMs(), entity.getAvgMs(), entity.getStdDevMs(),
        samples.stream()
            .map(s -> new SessionSampleResponse(
                s.getSessionIndex(), s.getStartMs(), s.getDurationMs(), s.isSuccess()))
            .toList()
    );
  }

  private TestRunResponse toSummaryResponse(TestRunEntity entity) {
    return new TestRunResponse(
        entity.getId(), entity.getTenantSlug(), entity.getStatus().name(),
        entity.getRequestedSessions(), entity.getConcurrency(),
        entity.getSuccessCount(), entity.getErrorCount(),
        entity.getDurationMs(), entity.getThroughputPerSecond(),
        entity.getStartedAt(), entity.getCompletedAt(),
        entity.getP50Ms(), entity.getP95Ms(), entity.getP99Ms(), entity.getP999Ms(),
        entity.getMinMs(), entity.getMaxMs(), entity.getAvgMs(), entity.getStdDevMs(),
        null
    );
  }

  private static long percentile(List<Long> sorted, double p) {
    if (sorted.isEmpty()) return 0L;
    int index = (int) Math.ceil(p / 100.0 * sorted.size()) - 1;
    return sorted.get(Math.max(0, Math.min(index, sorted.size() - 1)));
  }

  private static double computeStdDev(List<Long> values, double mean) {
    if (values.isEmpty()) return 0.0;
    double variance = values.stream()
        .mapToDouble(v -> Math.pow(v - mean, 2))
        .average()
        .orElse(0.0);
    return Math.sqrt(variance);
  }
}
