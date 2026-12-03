package de.redline.backend.repository;

import de.redline.backend.entity.CustomerEntity;
import de.redline.backend.entity.RentalBookingEntity;
import de.redline.backend.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RentalBookingRepository extends JpaRepository<RentalBookingEntity, Long> {

  Optional<RentalBookingEntity> findByTenantAndBookingRef(TenantEntity tenant, String bookingRef);

  List<RentalBookingEntity> findByTenantAndBookingStatus(TenantEntity tenant, String bookingStatus);

  List<RentalBookingEntity> findByCustomer(CustomerEntity customer);

  List<RentalBookingEntity> findByCustomerOrderByCreatedAtDesc(CustomerEntity customer);
}