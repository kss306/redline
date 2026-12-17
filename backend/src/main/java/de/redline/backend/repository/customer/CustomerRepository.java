package de.redline.backend.repository.customer;

import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

  Optional<CustomerEntity> findByTenantAndCustomerNumber(TenantEntity tenant, String customerNumber);

  Optional<CustomerEntity> findByTenantAndEmail(TenantEntity tenant, String email);

  Optional<CustomerEntity> findFirstByTenant(TenantEntity tenant);
}