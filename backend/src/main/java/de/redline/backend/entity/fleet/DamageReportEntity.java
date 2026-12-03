package de.redline.backend.entity.fleet;

import de.redline.backend.entity.auth.AppUserEntity;
import de.redline.backend.entity.booking.RentalBookingEntity;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "damage_report")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DamageReportEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private FleetVehicleEntity vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private RentalBookingEntity booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantEntity tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_by_user_id")
    private AppUserEntity reportedByUser;

    @CreationTimestamp
    @Column(nullable = false)
    private LocalDateTime reportedAt;

    @Column(length = 50)
    private String damageLocation;

    @Column(columnDefinition = "TEXT")
    private String damageDescription;

    @Column(precision = 8, scale = 2)
    private BigDecimal repairCostEstimateEur;

    @Column(nullable = false, length = 20)
    private String repairStatus;

    private LocalDateTime repairCompletedAt;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
