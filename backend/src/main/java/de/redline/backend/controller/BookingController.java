package de.redline.backend.controller;

import de.redline.backend.dto.request.CreateBookingRequest;
import de.redline.backend.dto.response.BookingResponse;
import de.redline.backend.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

  private final BookingService bookingService;

  @Operation(
      summary = "Buchung anlegen",
      description = "Legt eine neue Mietbuchung an und gibt die Buchungsdetails zurück"
  )
  @ApiResponse(responseCode = "201", description = "Buchung erfolgreich angelegt")
  @ApiResponse(responseCode = "400", description = "Validierungsfehler im Request-Body")
  @ApiResponse(responseCode = "404", description = "Tenant, Kunde, Kategorie oder Station nicht gefunden")
  @PostMapping("/bookings")
  public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody CreateBookingRequest request) {
    BookingResponse response = bookingService.createBooking(request);
    URI location = URI.create("/api/bookings/" + response.id());
    return ResponseEntity.created(location).body(response);
  }

  @Operation(
      summary = "Buchungen eines Kunden",
      description = "Gibt alle Buchungen eines Kunden zurück, sortiert nach Erstellungsdatum absteigend"
  )
  @ApiResponse(responseCode = "200", description = "Buchungsliste (kann leer sein)")
  @ApiResponse(responseCode = "404", description = "Kunde nicht gefunden")
  @GetMapping("/customers/{customerId}/bookings")
  public ResponseEntity<List<BookingResponse>> getBookingsForCustomer(
      @Parameter(description = "Kunden-ID", required = true)
      @PathVariable Long customerId
  ) {
    return ResponseEntity.ok(bookingService.getBookingsForCustomer(customerId));
  }
}