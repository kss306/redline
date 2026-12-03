package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.BookingExtraEntity;
import de.redline.backend.entity.booking.ExtraServiceEntity;
import de.redline.backend.entity.booking.RentalBookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingExtraRepository extends JpaRepository<BookingExtraEntity, Long> {

    List<BookingExtraEntity> findByBooking(RentalBookingEntity booking);

    List<BookingExtraEntity> findByService(ExtraServiceEntity service);
}
