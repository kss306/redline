package de.redline.backend;

import de.redline.backend.dto.response.SessionStatusResponse;
import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.session.CustomerSessionStatus;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.session.CustomerSessionRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import de.redline.backend.service.SessionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class SessionConcurrencyTest extends AbstractIntegrationTest {

  @Autowired
  private SessionService sessionService;

  @Autowired
  private CustomerSessionRepository customerSessionRepository;

  @Autowired
  private TenantRepository tenantRepository;

  @Autowired
  private CustomerRepository customerRepository;

  private static final int CONCURRENT_SESSIONS = 20;

  @Test
  void shouldCreateAllSessionsWithoutConflictUnderConcurrentLoad() throws InterruptedException {
    String slug = "concurrency-" + UUID.randomUUID().toString().substring(0, 8);

    TenantEntity tenant = tenantRepository.save(TenantEntity.builder()
        .name("Concurrency Test Tenant")
        .slug(slug)
        .build());

    CustomerEntity customer = customerRepository.save(CustomerEntity.builder()
        .tenant(tenant)
        .customerNumber("CONC-001")
        .firstName("Load")
        .lastName("Tester")
        .email("load.tester@" + slug + ".com")
        .build());

    CountDownLatch startGun = new CountDownLatch(1);
    CountDownLatch finishLine = new CountDownLatch(CONCURRENT_SESSIONS);
    ConcurrentLinkedQueue<SessionStatusResponse> responses = new ConcurrentLinkedQueue<>();
    ConcurrentLinkedQueue<Throwable> errors = new ConcurrentLinkedQueue<>();
    ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_SESSIONS);

    for (int i = 0; i < CONCURRENT_SESSIONS; i++) {
      executor.submit(() -> {
        try {
          startGun.await();
          responses.add(sessionService.openSession(
              customer.getId(), slug, "ConcurrencyTest/1.0"
          ));
        } catch (Throwable t) {
          errors.add(t);
        } finally {
          finishLine.countDown();
        }
      });
    }

    startGun.countDown();
    boolean completed = finishLine.await(15, TimeUnit.SECONDS);
    executor.shutdown();

    assertThat(completed)
        .as("Alle Threads müssen innerhalb von 15 Sekunden fertig sein")
        .isTrue();
    assertThat(errors)
        .as("Keine Exceptions unter concurrent load: " + errors)
        .isEmpty();
    assertThat(responses)
        .as("Alle Sessions müssen eine Response liefern")
        .hasSize(CONCURRENT_SESSIONS);

    Set<String> uniqueTokens = responses.stream()
        .map(SessionStatusResponse::sessionToken)
        .collect(Collectors.toSet());
    assertThat(uniqueTokens)
        .as("Jeder Session-Token muss eindeutig sein — keine UUID-Kollisionen")
        .hasSize(CONCURRENT_SESSIONS);

    long dbCount = customerSessionRepository.countByTenantAndStatus(
        tenant, CustomerSessionStatus.ACTIVE);
    assertThat(dbCount)
        .as("Alle Sessions müssen in der DB persistiert sein — kein Datenverlust")
        .isEqualTo(CONCURRENT_SESSIONS);
  }
}