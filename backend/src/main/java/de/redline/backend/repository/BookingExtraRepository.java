package de.redline.backend.repository;

import de.redline.backend.entity.BookingExtraEntity;
import de.redline.backend.entity.ExtraServiceEntity;
import de.redline.backend.entity.RentalBookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingExtraRepository extends JpaRepository<BookingExtraEntity, Long> {

    List<BookingExtraEntity> findByBooking(RentalBookingEntity booking);

    List<BookingExtraEntity> findByService(ExtraServiceEntity service);
}
