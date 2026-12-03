package de.redline.backend.entity.customer;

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
import jakarta.persistence.UniqueConstraint;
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
@Table(
    name = "customer",
    uniqueConstraints = @UniqueConstraint(columnNames = {"customer_number", "tenant_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "tenant_id", nullable = false)
  private TenantEntity tenant;

  @Column(name = "customer_number", nullable = false, length = 20)
  private String customerNumber;

  @Column(nullable = false, length = 60)
  private String firstName;

  @Column(nullable = false, length = 60)
  private String lastName;

  @Column(length = 100)
  private String email;

  @Column(length = 30)
  private String phone;

  private LocalDate dateOfBirth;

  @Column(length = 3)
  private String nationality;

  private String street;
  private String city;

  @Column(length = 20)
  private String zip;

  @Column(length = 3)
  private String countryCode;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "loyalty_tier_id")
  private LoyaltyTierEntity loyaltyTier;

  @Builder.Default
  private Integer totalBookingsCount = 0;

  @Builder.Default
  @Column(precision = 12, scale = 2)
  private BigDecimal totalSpendingEur = BigDecimal.ZERO;

  @Builder.Default
  private boolean vip = false;

  @Builder.Default
  private boolean marketingOptIn = false;

  private LocalDateTime lastLoginAt;

  @CreationTimestamp
  private LocalDateTime createdAt;

  @UpdateTimestamp
  private LocalDateTime updatedAt;
}