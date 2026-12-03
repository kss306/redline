package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.BookingPassengerEntity;
import de.redline.backend.entity.booking.RentalBookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingPassengerRepository extends JpaRepository<BookingPassengerEntity, Long> {

    List<BookingPassengerEntity> findByBooking(RentalBookingEntity booking);

    List<BookingPassengerEntity> findByBookingAndAdditionalDriver(RentalBookingEntity booking, boolean additionalDriver);
}
