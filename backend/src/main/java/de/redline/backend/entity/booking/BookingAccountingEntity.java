package de.redline.backend.entity.booking;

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
@Table(name = "booking_accounting")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingAccountingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private RentalBookingEntity booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rate_plan_id", nullable = false)
    private RatePlanEntity ratePlan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantEntity tenant;

    @CreationTimestamp
    @Column(nullable = false)
    private LocalDateTime calculatedAt;

    private Integer daysCharged;
    private Integer kmCharged;

    @Column(precision = 10, scale = 2)
    private BigDecimal baseAmountEur;

    @Column(precision = 10, scale = 2)
    private BigDecimal extrasAmountEur;

    @Column(precision = 10, scale = 2)
    private BigDecimal insuranceAmountEur;

    @Column(precision = 10, scale = 2)
    private BigDecimal taxesEur;

    @Column(precision = 10, scale = 2)
    private BigDecimal totalEur;
}
