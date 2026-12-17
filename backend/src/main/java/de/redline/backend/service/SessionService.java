package de.redline.backend.service;

import de.redline.backend.dto.response.SessionStatusResponse;
import de.redline.backend.entity.session.CustomerSessionEntity;
import de.redline.backend.entity.session.CustomerSessionStatus;
import de.redline.backend.exception.CustomerNotFoundException;
import de.redline.backend.exception.SessionNotFoundException;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.session.CustomerSessionRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionService {

  private final TenantRepository tenantRepository;
  private final CustomerRepository customerRepository;
  private final CustomerSessionRepository customerSessionRepository;

  @Transactional
  public SessionStatusResponse openSession(Long customerId, String tenantSlug, String clientInfo) {
    var tenant = tenantRepository.findBySlug(tenantSlug)
        .orElseThrow(() -> new TenantNotFoundException(tenantSlug));

    var customer = customerRepository.findById(customerId)
        .orElseThrow(() -> new CustomerNotFoundException(customerId));

    var session = CustomerSessionEntity.builder()
        .tenant(tenant)
        .customer(customer)
        .sessionToken(UUID.randomUUID().toString())
        .clientInfo(clientInfo)
        .build();

    var saved = customerSessionRepository.save(session);
    log.info("Session geöffnet: token={}, customerId={}, tenant={}",
        saved.getSessionToken(), customerId, tenantSlug);
    return toResponse(saved);
  }

  @Transactional
  public SessionStatusResponse closeSession(String sessionToken) {
    var session = customerSessionRepository.findBySessionToken(sessionToken)
        .orElseThrow(() -> new SessionNotFoundException(sessionToken));

    session.setStatus(CustomerSessionStatus.CLOSED);
    session.setDisconnectedAt(LocalDateTime.now());
    var saved = customerSessionRepository.save(session);
    log.info("Session geschlossen: token={}", sessionToken);
    return toResponse(saved);
  }

  @Transactional(readOnly = true)
  public List<SessionStatusResponse> getActiveSessionsForTenant(String tenantSlug) {
    var tenant = tenantRepository.findBySlug(tenantSlug)
        .orElseThrow(() -> new TenantNotFoundException(tenantSlug));

    return customerSessionRepository
        .findByTenantAndStatus(tenant, CustomerSessionStatus.ACTIVE)
        .stream()
        .map(this::toResponse)
        .toList();
  }

  private SessionStatusResponse toResponse(CustomerSessionEntity entity) {
    return new SessionStatusResponse(
        entity.getId(),
        entity.getSessionToken(),
        entity.getCustomer().getId(),
        entity.getTenant().getSlug(),
        entity.getStatus().name(),
        entity.getConnectedAt(),
        entity.getDisconnectedAt()
    );
  }
}