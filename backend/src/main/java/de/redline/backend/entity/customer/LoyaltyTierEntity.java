package de.redline.backend.entity.customer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "loyalty_tier")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoyaltyTierEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false, length = 20)
  private String name;

  @Column(nullable = false)
  private Integer minBookings;

  @Column(nullable = false, precision = 10, scale = 2)
  private BigDecimal minSpendingEur;

  @Column(nullable = false, precision = 5, scale = 2)
  private BigDecimal discountPct;

  @Column(nullable = false)
  private boolean prioritySupport;

  @Column(nullable = false)
  private boolean freeUpgrades;
}