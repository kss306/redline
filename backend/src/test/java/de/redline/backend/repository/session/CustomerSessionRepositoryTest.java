package de.redline.backend.repository.session;

import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.session.CustomerSessionEntity;
import de.redline.backend.entity.session.CustomerSessionStatus;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class CustomerSessionRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private CustomerSessionRepository customerSessionRepository;

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private TenantRepository tenantRepository;

  private TenantEntity tenant;
  private CustomerEntity customer;

  @BeforeEach
  void setUp() {
    tenant = tenantRepository.save(TenantEntity.builder()
        .name("Redline Central GmbH")
        .slug("redline-central")
        .build());

    customer = customerRepository.save(CustomerEntity.builder()
        .tenant(tenant)
        .customerNumber("C-00001")
        .firstName("Max")
        .lastName("Mustermann")
        .email("max.mustermann@example.com")
        .build());
  }

  @Test
  void shouldPersistSessionWithDefaultActiveStatus() {
    CustomerSessionEntity session = customerSessionRepository.save(CustomerSessionEntity.builder()
        .tenant(tenant)
        .customer(customer)
        .sessionToken(UUID.randomUUID().toString())
        .build());

    assertThat(session.getId()).isNotNull();
    assertThat(session.getStatus()).isEqualTo(CustomerSessionStatus.ACTIVE);
    assertThat(session.getConnectedAt()).isNotNull();
    assertThat(session.getDisconnectedAt()).isNull();
  }

  @Test
  void shouldFindBySessionToken() {
    String token = UUID.randomUUID().toString();
    customerSessionRepository.save(CustomerSessionEntity.builder()
        .tenant(tenant)
        .customer(customer)
        .sessionToken(token)
        .build());

    assertThat(customerSessionRepository.findBySessionToken(token)).isPresent();
    assertThat(customerSessionRepository.findBySessionToken("unknown-token")).isEmpty();
  }

  @Test
  void shouldFindByCustomerAndStatus() {
    customerSessionRepository.save(CustomerSessionEntity.builder()
        .tenant(tenant)
        .customer(customer)
        .sessionToken(UUID.randomUUID().toString())
        .status(CustomerSessionStatus.ACTIVE)
        .build());

    customerSessionRepository.save(CustomerSessionEntity.builder()
        .tenant(tenant)
        .customer(customer)
        .sessionToken(UUID.randomUUID().toString())
        .status(CustomerSessionStatus.CLOSED)
        .disconnectedAt(LocalDateTime.now())
        .build());

    var activeSessions = customerSessionRepository
        .findByCustomerAndStatus(customer, CustomerSessionStatus.ACTIVE);
    var closedSessions = customerSessionRepository
        .findByCustomerAndStatus(customer, CustomerSessionStatus.CLOSED);

    assertThat(activeSessions).hasSize(1);
    assertThat(closedSessions).hasSize(1);
  }

  @Test
  void shouldFindByTenantAndStatus() {
    customerSessionRepository.save(CustomerSessionEntity.builder()
        .tenant(tenant)
        .customer(customer)
        .sessionToken(UUID.randomUUID().toString())
        .build());

    customerSessionRepository.save(CustomerSessionEntity.builder()
        .tenant(tenant)
        .customer(customer)
        .sessionToken(UUID.randomUUID().toString())
        .build());

    var results = customerSessionRepository
        .findByTenantAndStatus(tenant, CustomerSessionStatus.ACTIVE);

    assertThat(results).hasSize(2);
    assertThat(results).allMatch(s -> s.getTenant().getId().equals(tenant.getId()));
  }

  @Test
  void shouldCountByTenantAndStatus() {
    customerSessionRepository.save(CustomerSessionEntity.builder()
        .tenant(tenant)
        .customer(customer)
        .sessionToken(UUID.randomUUID().toString())
        .build());

    customerSessionRepository.save(CustomerSessionEntity.builder()
        .tenant(tenant)
        .customer(customer)
        .sessionToken(UUID.randomUUID().toString())
        .build());

    long activeCount = customerSessionRepository
        .countByTenantAndStatus(tenant, CustomerSessionStatus.ACTIVE);
    long closedCount = customerSessionRepository
        .countByTenantAndStatus(tenant, CustomerSessionStatus.CLOSED);

    assertThat(activeCount).isEqualTo(2);
    assertThat(closedCount).isZero();
  }

  @Test
  void shouldEnforceUniqueSessionToken() {
    String duplicateToken = UUID.randomUUID().toString();

    customerSessionRepository.save(CustomerSessionEntity.builder()
        .tenant(tenant)
        .customer(customer)
        .sessionToken(duplicateToken)
        .build());

    assertThatThrownBy(() -> customerSessionRepository.saveAndFlush(
        CustomerSessionEntity.builder()
            .tenant(tenant)
            .customer(customer)
            .sessionToken(duplicateToken)
            .build()
    )).isInstanceOf(DataIntegrityViolationException.class);
  }
}