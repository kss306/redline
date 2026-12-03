package de.redline.backend.repository.booking;

import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.booking.RentalBookingEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RentalBookingRepository extends JpaRepository<RentalBookingEntity, Long> {

  Optional<RentalBookingEntity> findByTenantAndBookingRef(TenantEntity tenant, String bookingRef);

  List<RentalBookingEntity> findByTenantAndBookingStatus(TenantEntity tenant, String bookingStatus);

  List<RentalBookingEntity> findByCustomer(CustomerEntity customer);

  List<RentalBookingEntity> findByCustomerOrderByCreatedAtDesc(CustomerEntity customer);
}