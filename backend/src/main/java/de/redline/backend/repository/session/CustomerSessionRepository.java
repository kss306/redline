package de.redline.backend.repository.session;

import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.session.CustomerSessionEntity;
import de.redline.backend.entity.session.CustomerSessionStatus;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerSessionRepository extends JpaRepository<CustomerSessionEntity, Long> {

  Optional<CustomerSessionEntity> findBySessionToken(String sessionToken);

  List<CustomerSessionEntity> findByCustomerAndStatus(
      CustomerEntity customer,
      CustomerSessionStatus status
  );

  List<CustomerSessionEntity> findByTenantAndStatus(
      TenantEntity tenant,
      CustomerSessionStatus status
  );

  long countByTenantAndStatus(TenantEntity tenant, CustomerSessionStatus status);
}