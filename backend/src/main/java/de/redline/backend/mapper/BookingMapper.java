package de.redline.backend.mapper;

import de.redline.backend.dto.response.BookingResponse;
import de.redline.backend.entity.booking.RentalBookingEntity;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {

  public BookingResponse toResponse(RentalBookingEntity booking) {
    String customerName = booking.getCustomer().getFirstName()
        + " " + booking.getCustomer().getLastName();
    return new BookingResponse(
        booking.getId(),
        booking.getBookingRef(),
        booking.getBookingStatus(),
        booking.getCustomer().getId(),
        customerName,
        booking.getRequestedCategory().getCode(),
        booking.getPickupStation().getCode(),
        booking.getReturnStation().getCode(),
        booking.getScheduledPickupAt(),
        booking.getScheduledReturnAt(),
        booking.getTotalAmountEur()
    );
  }
}