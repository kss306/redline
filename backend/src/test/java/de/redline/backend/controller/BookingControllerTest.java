package de.redline.backend.controller;

import de.redline.backend.dto.request.CreateBookingRequest;
import de.redline.backend.dto.response.BookingResponse;
import de.redline.backend.exception.CustomerNotFoundException;
import de.redline.backend.exception.RentalStationNotFoundException;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.exception.VehicleCategoryNotFoundException;
import de.redline.backend.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockitoBean private BookingService bookingService;

  private static final LocalDateTime PICKUP = LocalDateTime.of(2026, 12, 20, 10, 0);
  private static final LocalDateTime RETURN  = LocalDateTime.of(2026, 12, 23, 10, 0);

  private BookingResponse buildResponse() {
    return new BookingResponse(100L, "RL-2026-ABCDEF01", "CONFIRMED",
        42L, "Max Mustermann", "PREMIUM", "MUC-AIRPORT", "MUC-AIRPORT",
        PICKUP, RETURN, null);
  }

  @Test
  void createBooking_returns201_withLocationHeader() throws Exception {
    when(bookingService.createBooking(any(CreateBookingRequest.class)))
        .thenReturn(buildResponse());

    mockMvc.perform(post("/api/bookings")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "tenantSlug": "redline-central",
                  "customerId": 42,
                  "categoryCode": "PREMIUM",
                  "pickupStationCode": "MUC-AIRPORT",
                  "returnStationCode": "MUC-AIRPORT",
                  "scheduledPickupAt": "2026-12-20T10:00:00"
                }
                """))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", "/api/bookings/100"))
        .andExpect(jsonPath("$.bookingRef").value("RL-2026-ABCDEF01"))
        .andExpect(jsonPath("$.bookingStatus").value("CONFIRMED"));
  }

  @Test
  void createBooking_returns400_whenBodyInvalid() throws Exception {
    mockMvc.perform(post("/api/bookings")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "customerId": 42 }
                """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createBooking_returns404_whenTenantNotFound() throws Exception {
    when(bookingService.createBooking(any(CreateBookingRequest.class)))
        .thenThrow(new TenantNotFoundException("unknown"));

    mockMvc.perform(post("/api/bookings")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "tenantSlug": "unknown",
                  "customerId": 42,
                  "categoryCode": "PREMIUM",
                  "pickupStationCode": "MUC-AIRPORT",
                  "returnStationCode": "MUC-AIRPORT",
                  "scheduledPickupAt": "2026-12-20T10:00:00"
                }
                """))
        .andExpect(status().isNotFound());
  }

  @Test
  void createBooking_returns404_whenStationNotFound() throws Exception {
    when(bookingService.createBooking(any(CreateBookingRequest.class)))
        .thenThrow(new RentalStationNotFoundException("UNKNOWN-STN"));

    mockMvc.perform(post("/api/bookings")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "tenantSlug": "redline-central",
                  "customerId": 42,
                  "categoryCode": "PREMIUM",
                  "pickupStationCode": "UNKNOWN-STN",
                  "returnStationCode": "MUC-AIRPORT",
                  "scheduledPickupAt": "2026-12-20T10:00:00"
                }
                """))
        .andExpect(status().isNotFound());
  }

  @Test
  void getBookingsForCustomer_returns200_withList() throws Exception {
    when(bookingService.getBookingsForCustomer(42L))
        .thenReturn(List.of(buildResponse()));

    mockMvc.perform(get("/api/customers/42/bookings"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].bookingRef").value("RL-2026-ABCDEF01"))
        .andExpect(jsonPath("$[0].customerName").value("Max Mustermann"));
  }

  @Test
  void getBookingsForCustomer_returns200_emptyList() throws Exception {
    when(bookingService.getBookingsForCustomer(42L)).thenReturn(List.of());

    mockMvc.perform(get("/api/customers/42/bookings"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isEmpty());
  }

  @Test
  void getBookingsForCustomer_returns404_whenCustomerNotFound() throws Exception {
    when(bookingService.getBookingsForCustomer(999L))
        .thenThrow(new CustomerNotFoundException(999L));

    mockMvc.perform(get("/api/customers/999/bookings"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("NOT_FOUND"));
  }
}