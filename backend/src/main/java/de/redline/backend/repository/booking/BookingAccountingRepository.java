package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.BookingAccountingEntity;
import de.redline.backend.entity.booking.RatePlanEntity;
import de.redline.backend.entity.booking.RentalBookingEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingAccountingRepository extends JpaRepository<BookingAccountingEntity, Long> {

    List<BookingAccountingEntity> findByBooking(RentalBookingEntity booking);

    List<BookingAccountingEntity> findByTenantAndRatePlan(TenantEntity tenant, RatePlanEntity ratePlan);
}
