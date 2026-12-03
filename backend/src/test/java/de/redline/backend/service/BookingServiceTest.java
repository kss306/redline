package de.redline.backend.service;

import de.redline.backend.dto.request.CreateBookingRequest;
import de.redline.backend.dto.response.BookingResponse;
import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.booking.RentalBookingEntity;
import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.exception.CustomerNotFoundException;
import de.redline.backend.exception.RentalStationNotFoundException;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.mapper.BookingMapper;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.booking.RentalBookingRepository;
import de.redline.backend.repository.booking.RentalStationRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

  @Mock private TenantRepository tenantRepository;
  @Mock private CustomerRepository customerRepository;
  @Mock private VehicleCategoryRepository vehicleCategoryRepository;
  @Mock private RentalStationRepository rentalStationRepository;
  @Mock private RentalBookingRepository rentalBookingRepository;
  @Mock private BookingMapper bookingMapper;

  @InjectMocks private BookingService bookingService;

  private final TenantEntity tenant = TenantEntity.builder()
      .id(1L).name("Redline Central").slug("redline-central").build();
  private final CustomerEntity customer = CustomerEntity.builder()
      .id(42L).tenant(tenant).customerNumber("C-00001")
      .firstName("Max").lastName("Mustermann").build();
  private final VehicleCategoryEntity category = VehicleCategoryEntity.builder()
      .id(2L).code("PREMIUM").name("Premium").build();
  private final RentalStationEntity station = RentalStationEntity.builder()
      .id(3L).tenant(tenant).code("MUC-AIRPORT").name("Munich Airport").build();

  private CreateBookingRequest buildRequest() {
    return new CreateBookingRequest(
        "redline-central", 42L, "PREMIUM",
        "MUC-AIRPORT", "MUC-AIRPORT",
        LocalDateTime.now().plusDays(1),
        LocalDateTime.now().plusDays(3)
    );
  }

  @Test
  void createBooking_persistsBookingWithCorrectFields() {
    var request = buildRequest();
    var savedBooking = RentalBookingEntity.builder()
        .id(100L).bookingRef("RL-2026-ABCDEF01").bookingStatus("CONFIRMED")
        .tenant(tenant).customer(customer).requestedCategory(category)
        .pickupStation(station).returnStation(station)
        .scheduledPickupAt(request.scheduledPickupAt()).build();
    var expectedResponse = new BookingResponse(100L, "RL-2026-ABCDEF01", "CONFIRMED",
        42L, "Max Mustermann", "PREMIUM", "MUC-AIRPORT", "MUC-AIRPORT",
        request.scheduledPickupAt(), request.scheduledReturnAt(), null);

    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(customerRepository.findById(42L)).thenReturn(Optional.of(customer));
    when(vehicleCategoryRepository.findByCode("PREMIUM")).thenReturn(Optional.of(category));
    when(rentalStationRepository.findByTenantAndCode(tenant, "MUC-AIRPORT"))
        .thenReturn(Optional.of(station));
    when(rentalBookingRepository.save(any(RentalBookingEntity.class))).thenReturn(savedBooking);
    when(bookingMapper.toResponse(savedBooking)).thenReturn(expectedResponse);

    BookingResponse result = bookingService.createBooking(request);

    assertThat(result.bookingRef()).isEqualTo("RL-2026-ABCDEF01");

    ArgumentCaptor<RentalBookingEntity> captor = ArgumentCaptor.forClass(RentalBookingEntity.class);
    verify(rentalBookingRepository).save(captor.capture());
    assertThat(captor.getValue().getBookingStatus()).isEqualTo("CONFIRMED");
    assertThat(captor.getValue().getBookingType()).isEqualTo('S');
    assertThat(captor.getValue().getBookingRef()).startsWith("RL-");
  }

  @Test
  void createBooking_throwsTenantNotFoundException_whenTenantNotFound() {
    when(tenantRepository.findBySlug("unknown")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> bookingService.createBooking(
        new CreateBookingRequest("unknown", 1L, "PREMIUM",
            "MUC", "MUC", LocalDateTime.now().plusDays(1), null)))
        .isInstanceOf(TenantNotFoundException.class);
  }

  @Test
  void createBooking_throwsCustomerNotFoundException_whenCustomerNotFound() {
    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(customerRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> bookingService.createBooking(
        new CreateBookingRequest("redline-central", 99L, "PREMIUM",
            "MUC", "MUC", LocalDateTime.now().plusDays(1), null)))
        .isInstanceOf(CustomerNotFoundException.class);
  }

  @Test
  void createBooking_throwsRentalStationNotFoundException_whenPickupStationNotFound() {
    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(customerRepository.findById(42L)).thenReturn(Optional.of(customer));
    when(vehicleCategoryRepository.findByCode("PREMIUM")).thenReturn(Optional.of(category));
    when(rentalStationRepository.findByTenantAndCode(tenant, "UNKNOWN"))
        .thenReturn(Optional.empty());

    assertThatThrownBy(() -> bookingService.createBooking(
        new CreateBookingRequest("redline-central", 42L, "PREMIUM",
            "UNKNOWN", "MUC-AIRPORT", LocalDateTime.now().plusDays(1), null)))
        .isInstanceOf(RentalStationNotFoundException.class)
        .hasMessageContaining("UNKNOWN");
  }

  @Test
  void getBookingsForCustomer_returnsOrderedList() {
    var booking = RentalBookingEntity.builder()
        .id(1L).bookingRef("RL-2026-XYZ00001").bookingStatus("CONFIRMED").build();
    var response = new BookingResponse(1L, "RL-2026-XYZ00001", "CONFIRMED",
        42L, "Max Mustermann", "PREMIUM", "MUC-AIRPORT", "MUC-AIRPORT",
        LocalDateTime.now().plusDays(1), null, null);

    when(customerRepository.findById(42L)).thenReturn(Optional.of(customer));
    when(rentalBookingRepository.findByCustomerOrderByCreatedAtDesc(customer))
        .thenReturn(List.of(booking));
    when(bookingMapper.toResponse(booking)).thenReturn(response);

    List<BookingResponse> result = bookingService.getBookingsForCustomer(42L);

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().bookingRef()).isEqualTo("RL-2026-XYZ00001");
  }

  @Test
  void getBookingsForCustomer_throwsCustomerNotFoundException_whenNotFound() {
    when(customerRepository.findById(999L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> bookingService.getBookingsForCustomer(999L))
        .isInstanceOf(CustomerNotFoundException.class);
  }
}