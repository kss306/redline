package de.redline.backend.service.generator;

import de.redline.backend.entity.booking.BookingAccountingEntity;
import de.redline.backend.entity.booking.BookingExtraEntity;
import de.redline.backend.entity.booking.ExtraServiceEntity;
import de.redline.backend.entity.booking.PaymentTransactionEntity;
import de.redline.backend.entity.booking.RatePlanEntity;
import de.redline.backend.entity.booking.RentalBookingEntity;
import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.booking.BookingAccountingRepository;
import de.redline.backend.repository.booking.BookingExtraRepository;
import de.redline.backend.repository.booking.PaymentTransactionRepository;
import de.redline.backend.repository.booking.RatePlanRepository;
import de.redline.backend.repository.booking.RentalBookingRepository;
import de.redline.backend.repository.booking.RentalStationRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static de.redline.backend.service.generator.GeneratorConstants.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingDataGenerator {

  private final RentalBookingRepository rentalBookingRepository;
  private final BookingExtraRepository bookingExtraRepository;
  private final BookingAccountingRepository bookingAccountingRepository;
  private final PaymentTransactionRepository paymentTransactionRepository;
  private final RentalStationRepository rentalStationRepository;
  private final VehicleCategoryRepository vehicleCategoryRepository;
  private final RatePlanRepository ratePlanRepository;

  public int createBookings(TenantEntity tenant, List<CustomerEntity> customers,
      List<FleetVehicleEntity> vehicles, List<ExtraServiceEntity> extras, int count) {
    if (customers.isEmpty() || vehicles.isEmpty()) {
      return 0;
    }
    List<RentalStationEntity> stations     = rentalStationRepository.findByTenant(tenant);
    List<VehicleCategoryEntity> categories = vehicleCategoryRepository.findAll();
    List<RatePlanEntity> plans             = ratePlanRepository.findByTenantAndActive(tenant, true);
    int created = 0;

    for (int i = 0; i < count; i++) {
      int daysOffset = -60 + RNG.nextInt(120);
      LocalDateTime pickupAt = LocalDateTime.now().plusDays(daysOffset);
      LocalDateTime returnAt = pickupAt.plusDays(1 + RNG.nextInt(7));
      boolean isPast = daysOffset < 0;

      String[] statusPool = isPast
          ? new String[]{"RETURNED", "RETURNED", "CANCELLED", "NO_SHOW"}
          : new String[]{"CONFIRMED", "CONFIRMED", "INQUIRY"};
      String status = statusPool[RNG.nextInt(statusPool.length)];
      boolean isReturned = "RETURNED".equals(status);

      BigDecimal baseRate = new BigDecimal(49 + RNG.nextInt(150));
      long days = returnAt.toLocalDate().toEpochDay() - pickupAt.toLocalDate().toEpochDay();
      BigDecimal total = baseRate.multiply(new BigDecimal(days));

      RentalBookingEntity booking = rentalBookingRepository.save(RentalBookingEntity.builder()
          .tenant(tenant)
          .bookingRef(String.format("RL-%s-%05d", tenantPrefix(tenant), i + 1))
          .bookingStatus(status).bookingType('S')
          .customer(customers.get(RNG.nextInt(customers.size())))
          .requestedCategory(categories.get(RNG.nextInt(categories.size())))
          .pickupStation(stations.get(RNG.nextInt(stations.size())))
          .returnStation(stations.get(RNG.nextInt(stations.size())))
          .scheduledPickupAt(pickupAt).scheduledReturnAt(returnAt)
          .actualPickupAt(isPast ? pickupAt : null)
          .actualReturnAt(isReturned ? returnAt : null)
          .baseRateEur(baseRate).totalAmountEur(total)
          .personCount(1 + RNG.nextInt(4))
          .enteredOnline(RNG.nextBoolean())
          .build());
      created++;

      if (isReturned) {
        FleetVehicleEntity vehicle = vehicles.get(RNG.nextInt(vehicles.size()));
        booking.setAssignedVehicle(vehicle);
        booking.setMileageAtPickup(vehicle.getCurrentMileageKm());
        booking.setMileageAtReturn(vehicle.getCurrentMileageKm() + RNG.nextInt(2000));
        rentalBookingRepository.save(booking);
        createFinancials(booking, tenant, plans, baseRate, total, (int) days, i);
      }
      addExtras(booking, extras, tenant);
    }
    log.info("Created {} bookings for tenant {}", created, tenant.getSlug());
    return created;
  }

  private void addExtras(RentalBookingEntity booking,
      List<ExtraServiceEntity> extras, TenantEntity tenant) {
    if (extras.isEmpty()) {
      return;
    }
    int count = RNG.nextInt(3);
    List<ExtraServiceEntity> shuffled = new ArrayList<>(extras);
    Collections.shuffle(shuffled, RNG);
    for (int e = 0; e < Math.min(count, shuffled.size()); e++) {
      bookingExtraRepository.save(BookingExtraEntity.builder()
          .booking(booking).service(shuffled.get(e)).tenant(tenant)
          .quantity(1).unitPriceEur(shuffled.get(e).getPricePerDayEur()).build());
    }
  }

  private void createFinancials(RentalBookingEntity booking, TenantEntity tenant,
      List<RatePlanEntity> plans, BigDecimal baseRate, BigDecimal total, int days, int idx) {
    if (plans.isEmpty()) {
      return;
    }
    RatePlanEntity plan = plans.get(RNG.nextInt(plans.size()));
    bookingAccountingRepository.save(BookingAccountingEntity.builder()
        .booking(booking).ratePlan(plan).tenant(tenant)
        .daysCharged(days).kmCharged(RNG.nextInt(1500))
        .baseAmountEur(baseRate).extrasAmountEur(BigDecimal.ZERO)
        .insuranceAmountEur(BigDecimal.ZERO)
        .taxesEur(total.multiply(new BigDecimal("0.19")))
        .totalEur(total).build());
    paymentTransactionRepository.save(PaymentTransactionEntity.builder()
        .booking(booking).tenant(tenant)
        .transactionRef(String.format("TXN-%s-%05d", tenantPrefix(tenant), idx + 1))
        .amountEur(total).currencyCode("EUR")
        .paymentMethod("CREDIT_CARD").paymentStatus("COMPLETED")
        .processedAt(booking.getActualReturnAt()).build());
  }
}
