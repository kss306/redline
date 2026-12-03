package de.redline.backend.repository;

import de.redline.backend.entity.CustomerEntity;
import de.redline.backend.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

  Optional<CustomerEntity> findByTenantAndCustomerNumber(TenantEntity tenant, String customerNumber);

  Optional<CustomerEntity> findByTenantAndEmail(TenantEntity tenant, String email);
}