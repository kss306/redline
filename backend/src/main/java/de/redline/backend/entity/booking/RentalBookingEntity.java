package de.redline.backend.entity.booking;

import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rental_booking")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalBookingEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "tenant_id", nullable = false)
  private TenantEntity tenant;

  @Column(unique = true, nullable = false, length = 25)
  private String bookingRef;

  @Column(nullable = false, length = 20)
  private String bookingStatus;

  @Column(nullable = false, length = 1)
  private Character bookingType;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "customer_id", nullable = false)
  private CustomerEntity customer;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "assigned_vehicle_id")
  private FleetVehicleEntity assignedVehicle;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "requested_category_id", nullable = false)
  private VehicleCategoryEntity requestedCategory;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "pickup_station_id", nullable = false)
  private RentalStationEntity pickupStation;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "return_station_id", nullable = false)
  private RentalStationEntity returnStation;

  @Column(nullable = false)
  private LocalDateTime scheduledPickupAt;

  private LocalDateTime scheduledReturnAt;
  private LocalDateTime actualPickupAt;
  private LocalDateTime actualReturnAt;

  private Integer mileageAtPickup;
  private Integer mileageAtReturn;

  @Column(precision = 10, scale = 2)
  private BigDecimal baseRateEur;

  @Column(precision = 10, scale = 2)
  private BigDecimal extrasTotalEur;

  @Column(precision = 10, scale = 2)
  private BigDecimal totalAmountEur;

  @Column(precision = 10, scale = 2)
  private BigDecimal depositAmountEur;

  @Builder.Default
  private boolean depositCollected = false;

  @Column(length = 30)
  private String paymentMethod;

  @Column(length = 20)
  private String paymentStatus;

  private Integer personCount;

  @Column(length = 120)
  private String bookingReason;

  @Builder.Default
  private boolean enteredOnline = false;

  @CreationTimestamp
  private LocalDateTime createdAt;

  @UpdateTimestamp
  private LocalDateTime updatedAt;
}