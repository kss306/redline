package de.redline.backend.entity.session;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_run")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestRunEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 100)
  private String tenantSlug;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  @Builder.Default
  private TestRunStatus status = TestRunStatus.RUNNING;

  @Column(nullable = false)
  private int requestedSessions;

  @Column(nullable = false)
  private int concurrency;

  @Builder.Default
  private int successCount = 0;

  @Builder.Default
  private int errorCount = 0;

  private Long durationMs;

  private Double throughputPerSecond;

  private Long p50Ms;
  private Long p95Ms;
  private Long p99Ms;
  private Long p999Ms;
  private Long minMs;
  private Long maxMs;
  private Double avgMs;
  private Double stdDevMs;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private LocalDateTime startedAt;

  @Column
  private LocalDateTime completedAt;
}