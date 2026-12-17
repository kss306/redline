package de.redline.backend.service;

import de.redline.backend.dto.request.StartTestRunRequest;
import de.redline.backend.dto.response.SessionStatusResponse;
import de.redline.backend.dto.response.TestRunResponse;
import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.session.TestRunEntity;
import de.redline.backend.entity.session.TestRunStatus;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.exception.TestRunNotFoundException;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.session.TestRunRepository;
import de.redline.backend.repository.session.TestRunSessionSampleRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoadTestServiceTest {

  @Mock
  private TenantRepository tenantRepository;

  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private TestRunRepository testRunRepository;

  @Mock
  private TestRunSessionSampleRepository sampleRepository;

  @Mock
  private SessionService sessionService;

  @InjectMocks
  private LoadTestService loadTestService;

  private TenantEntity tenant;
  private CustomerEntity customer;

  @BeforeEach
  void setUp() {
    tenant = TenantEntity.builder()
        .id(1L).name("Redline Central GmbH").slug("redline-central").build();

    customer = CustomerEntity.builder()
        .id(42L).tenant(tenant).customerNumber("C-00001")
        .firstName("Load").lastName("Tester").email("lt@example.com").build();
  }

  @Test
  void startTestRun_shouldReturnCompletedResponseWithAllSessionsSuccessful() {
    StartTestRunRequest request = new StartTestRunRequest("redline-central", 5, 2);
    AtomicLong idSeq = new AtomicLong(1L);

    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(customerRepository.findFirstByTenant(tenant)).thenReturn(Optional.of(customer));
    when(testRunRepository.save(any())).thenAnswer(inv -> {
      TestRunEntity e = inv.getArgument(0);
      if (e.getId() == null) {
        e.setId(idSeq.getAndIncrement());
      }
      return e;
    });
    when(sampleRepository.saveAll(any())).thenReturn(List.of());
    when(sessionService.openSession(eq(42L), eq("redline-central"), anyString()))
        .thenReturn(new SessionStatusResponse(1L, "token", 42L, "redline-central",
            "ACTIVE", LocalDateTime.now(), null));

    TestRunResponse response = loadTestService.startTestRun(request);

    assertThat(response.status()).isEqualTo("COMPLETED");
    assertThat(response.successCount()).isEqualTo(5);
    assertThat(response.errorCount()).isZero();
    assertThat(response.durationMs()).isNotNull().isGreaterThanOrEqualTo(0L);
    assertThat(response.throughputPerSecond()).isPositive();
    assertThat(response.testRunId()).isNotNull();
    assertThat(response.p50Ms()).isNotNull();
    assertThat(response.p95Ms()).isNotNull();
    assertThat(response.sessionSamples()).isNotNull().hasSize(5);
    verify(sessionService, times(5)).openSession(eq(42L), eq("redline-central"), anyString());
  }

  @Test
  void startTestRun_shouldThrowTenantNotFoundException_whenTenantNotFound() {
    when(tenantRepository.findBySlug("unknown")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> loadTestService.startTestRun(
        new StartTestRunRequest("unknown", 5, 2)))
        .isInstanceOf(TenantNotFoundException.class);
  }

  @Test
  void startTestRun_shouldThrowTenantNotFoundException_whenNoCustomersExist() {
    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(customerRepository.findFirstByTenant(tenant)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> loadTestService.startTestRun(
        new StartTestRunRequest("redline-central", 5, 2)))
        .isInstanceOf(TenantNotFoundException.class)
        .hasMessageContaining("Keine Kunden");
  }

  @Test
  void startTestRun_shouldCountErrorsWhenSessionOpenFails() {
    StartTestRunRequest request = new StartTestRunRequest("redline-central", 3, 1);

    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(customerRepository.findFirstByTenant(tenant)).thenReturn(Optional.of(customer));
    when(testRunRepository.save(any())).thenAnswer(inv -> {
      TestRunEntity e = inv.getArgument(0);
      if (e.getId() == null) e.setId(1L);
      return e;
    });
    when(sampleRepository.saveAll(any())).thenReturn(List.of());
    when(sessionService.openSession(any(), any(), any()))
        .thenThrow(new RuntimeException("Simulated DB overload"));

    TestRunResponse response = loadTestService.startTestRun(request);

    assertThat(response.status()).isEqualTo("COMPLETED");
    assertThat(response.successCount()).isZero();
    assertThat(response.errorCount()).isEqualTo(3);
  }

  @Test
  void getTestRun_shouldReturnResponseWithSamples_whenTestRunExists() {
    TestRunEntity entity = TestRunEntity.builder()
        .id(1L).tenantSlug("redline-central").status(TestRunStatus.COMPLETED)
        .requestedSessions(10).concurrency(2).successCount(10).errorCount(0)
        .durationMs(800L).throughputPerSecond(12.5)
        .p50Ms(2L).p95Ms(5L).p99Ms(8L).p999Ms(10L)
        .minMs(1L).maxMs(15L).avgMs(3.5).stdDevMs(2.1)
        .startedAt(LocalDateTime.now()).build();

    when(testRunRepository.findById(1L)).thenReturn(Optional.of(entity));
    when(sampleRepository.findByTestRunOrderBySessionIndexAsc(entity)).thenReturn(List.of());

    TestRunResponse response = loadTestService.getTestRun(1L);

    assertThat(response.testRunId()).isEqualTo(1L);
    assertThat(response.status()).isEqualTo("COMPLETED");
    assertThat(response.p50Ms()).isEqualTo(2L);
    assertThat(response.p99Ms()).isEqualTo(8L);
    assertThat(response.sessionSamples()).isNotNull().isEmpty();
  }

  @Test
  void getTestRun_shouldThrowTestRunNotFoundException_whenNotFound() {
    when(testRunRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> loadTestService.getTestRun(99L))
        .isInstanceOf(TestRunNotFoundException.class);
  }

  @Test
  void getRecentTestRuns_shouldReturnListWithoutSamples() {
    TestRunEntity entity = TestRunEntity.builder()
        .id(1L).tenantSlug("redline-central").status(TestRunStatus.COMPLETED)
        .requestedSessions(20).concurrency(5).successCount(20).errorCount(0)
        .durationMs(450L).throughputPerSecond(44.4).startedAt(LocalDateTime.now()).build();

    when(testRunRepository.findTop20ByOrderByStartedAtDesc()).thenReturn(List.of(entity));

    var result = loadTestService.getRecentTestRuns();

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().sessionSamples()).isNull();
    assertThat(result.getFirst().tenantSlug()).isEqualTo("redline-central");
  }
}
