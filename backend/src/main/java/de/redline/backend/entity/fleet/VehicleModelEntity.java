package de.redline.backend.entity.fleet;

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

@Entity
@Table(
    name = "vehicle_model",
    uniqueConstraints = @UniqueConstraint(columnNames = {"code", "make_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleModelEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "make_id", nullable = false)
  private VehicleMakeEntity make;

  @Column(nullable = false, length = 20)
  private String code;

  @Column(nullable = false)
  private String name;

  @Column(length = 20)
  private String bodyStyle;

  @Column(nullable = false)
  private Integer modelYearFrom;

  private Integer modelYearTo;

  @Builder.Default
  private boolean active = true;
}