package de.redline.backend.repository;

import de.redline.backend.entity.BookingAccountingEntity;
import de.redline.backend.entity.RatePlanEntity;
import de.redline.backend.entity.RentalBookingEntity;
import de.redline.backend.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingAccountingRepository extends JpaRepository<BookingAccountingEntity, Long> {

    List<BookingAccountingEntity> findByBooking(RentalBookingEntity booking);

    List<BookingAccountingEntity> findByTenantAndRatePlan(TenantEntity tenant, RatePlanEntity ratePlan);
}
