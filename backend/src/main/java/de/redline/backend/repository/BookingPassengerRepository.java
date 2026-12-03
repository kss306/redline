package de.redline.backend.repository;

import de.redline.backend.entity.BookingPassengerEntity;
import de.redline.backend.entity.RentalBookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingPassengerRepository extends JpaRepository<BookingPassengerEntity, Long> {

    List<BookingPassengerEntity> findByBooking(RentalBookingEntity booking);

    List<BookingPassengerEntity> findByBookingAndAdditionalDriver(RentalBookingEntity booking, boolean additionalDriver);
}
