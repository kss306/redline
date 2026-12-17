package de.redline.backend.service;

import de.redline.backend.dto.response.SessionStatusResponse;
import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.session.CustomerSessionEntity;
import de.redline.backend.entity.session.CustomerSessionStatus;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.exception.CustomerNotFoundException;
import de.redline.backend.exception.SessionNotFoundException;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.session.CustomerSessionRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

  @Mock
  private TenantRepository tenantRepository;

  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private CustomerSessionRepository customerSessionRepository;

  @InjectMocks
  private SessionService sessionService;

  private TenantEntity tenant;
  private CustomerEntity customer;

  @BeforeEach
  void setUp() {
    tenant = TenantEntity.builder()
        .id(1L)
        .name("Redline Central GmbH")
        .slug("redline-central")
        .build();

    customer = CustomerEntity.builder()
        .id(42L)
        .tenant(tenant)
        .customerNumber("C-00001")
        .firstName("Max")
        .lastName("Mustermann")
        .email("max.mustermann@example.com")
        .build();
  }

  @Test
  void openSession_shouldReturnActiveSessionResponse_whenCustomerAndTenantExist() {
    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(customerRepository.findById(42L)).thenReturn(Optional.of(customer));
    when(customerSessionRepository.save(any())).thenAnswer(inv -> {
      CustomerSessionEntity entity = inv.getArgument(0);
      return CustomerSessionEntity.builder()
          .id(1L)
          .tenant(entity.getTenant())
          .customer(entity.getCustomer())
          .sessionToken(entity.getSessionToken())
          .status(entity.getStatus())
          .connectedAt(LocalDateTime.now())
          .clientInfo(entity.getClientInfo())
          .build();
    });

    SessionStatusResponse response = sessionService.openSession(42L, "redline-central", "Mozilla/5.0");

    assertThat(response.sessionId()).isEqualTo(1L);
    assertThat(response.customerId()).isEqualTo(42L);
    assertThat(response.tenantSlug()).isEqualTo("redline-central");
    assertThat(response.status()).isEqualTo("ACTIVE");
    assertThat(response.sessionToken()).isNotBlank();
    assertThat(response.disconnectedAt()).isNull();
  }

  @Test
  void openSession_shouldThrowTenantNotFoundException_whenTenantNotFound() {
    when(tenantRepository.findBySlug("unknown")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> sessionService.openSession(1L, "unknown", null))
        .isInstanceOf(TenantNotFoundException.class);
  }

  @Test
  void openSession_shouldThrowCustomerNotFoundException_whenCustomerNotFound() {
    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(customerRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> sessionService.openSession(99L, "redline-central", null))
        .isInstanceOf(CustomerNotFoundException.class);
  }

  @Test
  void closeSession_shouldSetStatusClosedAndRecordDisconnectedAt() {
    String token = "test-token-abc";
    CustomerSessionEntity session = CustomerSessionEntity.builder()
        .id(1L)
        .tenant(tenant)
        .customer(customer)
        .sessionToken(token)
        .status(CustomerSessionStatus.ACTIVE)
        .connectedAt(LocalDateTime.now().minusMinutes(5))
        .build();

    when(customerSessionRepository.findBySessionToken(token)).thenReturn(Optional.of(session));
    when(customerSessionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    SessionStatusResponse response = sessionService.closeSession(token);

    assertThat(response.status()).isEqualTo("CLOSED");
    assertThat(response.sessionToken()).isEqualTo(token);
    assertThat(response.disconnectedAt()).isNotNull();
  }

  @Test
  void closeSession_shouldThrowSessionNotFoundException_whenTokenUnknown() {
    when(customerSessionRepository.findBySessionToken("ghost-token")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> sessionService.closeSession("ghost-token"))
        .isInstanceOf(SessionNotFoundException.class);
  }

  @Test
  void getActiveSessionsForTenant_shouldReturnAllActiveSessions() {
    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(customerSessionRepository.findByTenantAndStatus(tenant, CustomerSessionStatus.ACTIVE))
        .thenReturn(List.of(
            CustomerSessionEntity.builder().id(1L).tenant(tenant).customer(customer)
                .sessionToken("token-1").status(CustomerSessionStatus.ACTIVE)
                .connectedAt(LocalDateTime.now()).build(),
            CustomerSessionEntity.builder().id(2L).tenant(tenant).customer(customer)
                .sessionToken("token-2").status(CustomerSessionStatus.ACTIVE)
                .connectedAt(LocalDateTime.now()).build()
        ));

    List<SessionStatusResponse> result = sessionService.getActiveSessionsForTenant("redline-central");

    assertThat(result).hasSize(2);
    assertThat(result).allMatch(s -> s.status().equals("ACTIVE"));
    assertThat(result).allMatch(s -> s.tenantSlug().equals("redline-central"));
  }

  @Test
  void getActiveSessionsForTenant_shouldThrowTenantNotFoundException_whenTenantNotFound() {
    when(tenantRepository.findBySlug("unknown")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> sessionService.getActiveSessionsForTenant("unknown"))
        .isInstanceOf(TenantNotFoundException.class);
  }
}