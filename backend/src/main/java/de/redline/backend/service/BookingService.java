package de.redline.backend.service;

import de.redline.backend.dto.request.CreateBookingRequest;
import de.redline.backend.dto.response.BookingResponse;
import de.redline.backend.entity.booking.RentalBookingEntity;
import de.redline.backend.exception.CustomerNotFoundException;
import de.redline.backend.exception.RentalStationNotFoundException;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.exception.VehicleCategoryNotFoundException;
import de.redline.backend.mapper.BookingMapper;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.booking.RentalBookingRepository;
import de.redline.backend.repository.booking.RentalStationRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

  private final TenantRepository tenantRepository;
  private final CustomerRepository customerRepository;
  private final VehicleCategoryRepository vehicleCategoryRepository;
  private final RentalStationRepository rentalStationRepository;
  private final RentalBookingRepository rentalBookingRepository;
  private final BookingMapper bookingMapper;

  @Transactional
  public BookingResponse createBooking(CreateBookingRequest request) {
    var tenant = tenantRepository.findBySlug(request.tenantSlug())
        .orElseThrow(() -> new TenantNotFoundException(request.tenantSlug()));

    var customer = customerRepository.findById(request.customerId())
        .orElseThrow(() -> new CustomerNotFoundException(request.customerId()));

    var category = vehicleCategoryRepository.findByCode(request.categoryCode())
        .orElseThrow(() -> new VehicleCategoryNotFoundException(request.categoryCode()));

    var pickupStation = rentalStationRepository
        .findByTenantAndCode(tenant, request.pickupStationCode())
        .orElseThrow(() -> new RentalStationNotFoundException(request.pickupStationCode()));

    var returnStation = rentalStationRepository
        .findByTenantAndCode(tenant, request.returnStationCode())
        .orElseThrow(() -> new RentalStationNotFoundException(request.returnStationCode()));

    var booking = RentalBookingEntity.builder()
        .tenant(tenant)
        .bookingRef(generateBookingRef())
        .bookingStatus("CONFIRMED")
        .bookingType('S')
        .customer(customer)
        .requestedCategory(category)
        .pickupStation(pickupStation)
        .returnStation(returnStation)
        .scheduledPickupAt(request.scheduledPickupAt())
        .scheduledReturnAt(request.scheduledReturnAt())
        .enteredOnline(true)
        .build();

    var saved = rentalBookingRepository.save(booking);
    log.info("Buchung angelegt: ref={}, customer={}, category={}",
        saved.getBookingRef(), customer.getId(), category.getCode());
    return bookingMapper.toResponse(saved);
  }

  @Transactional(readOnly = true)
  public List<BookingResponse> getBookingsForCustomer(Long customerId) {
    var customer = customerRepository.findById(customerId)
        .orElseThrow(() -> new CustomerNotFoundException(customerId));

    return rentalBookingRepository
        .findByCustomerOrderByCreatedAtDesc(customer)
        .stream()
        .map(bookingMapper::toResponse)
        .toList();
  }

  private String generateBookingRef() {
    String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    return "RL-" + Year.now().getValue() + "-" + suffix;
  }
}