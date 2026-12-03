package de.redline.backend.entity.fleet;

import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.tenant.TenantEntity;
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
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fleet_vehicle")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FleetVehicleEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "tenant_id", nullable = false)
  private TenantEntity tenant;

  @Column(unique = true, nullable = false, length = 17)
  private String vin;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "make_id", nullable = false)
  private VehicleMakeEntity make;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "model_id", nullable = false)
  private VehicleModelEntity model;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "category_id", nullable = false)
  private VehicleCategoryEntity category;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "home_station_id", nullable = false)
  private RentalStationEntity homeStation;

  // Registration
  @Column(length = 15)
  private String registrationPlate;

  @Column(length = 3)
  private String registrationCountry;

  private LocalDate registrationDate;

  // Specification
  private Integer modelYear;

  @Column(length = 10)
  private String colorCode;

  @Column(length = 60)
  private String colorName;

  @Column(length = 20)
  private String fuelType;

  @Column(length = 10)
  private String transmission;

  @Column(length = 5)
  private String driveType;

  private Short enginePowerKw;
  private Short doorCount;
  private Short seatCount;

  // Status & Operations
  @Column(nullable = false, length = 20)
  private String currentStatus;

  private Integer currentMileageKm;
  private LocalDate nextServiceDate;
  private LocalDate inspectionDueDate;

  // Financial
  private LocalDate acquisitionDate;

  @Column(precision = 10, scale = 2)
  private BigDecimal acquisitionPriceEur;

  @Column(precision = 10, scale = 2)
  private BigDecimal currentBookValueEur;

  // Operational state
  private Short fuelLevelPct;
  private Short batteryChargePct;

  @Column(length = 1)
  private Character damageGrade;

  @Builder.Default
  private boolean vipPool = false;

  @Builder.Default
  private boolean oneWayEligible = false;

  @Column(length = 100)
  private String parkingLocation;

  @Column(columnDefinition = "TEXT")
  private String memoInternal;

  // Audit
  @CreationTimestamp
  private LocalDateTime createdAt;

  @UpdateTimestamp
  private LocalDateTime updatedAt;
}
