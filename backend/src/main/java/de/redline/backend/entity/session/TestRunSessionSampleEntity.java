package de.redline.backend.entity.session;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "test_run_session_sample",
    indexes = @Index(name = "idx_session_sample_test_run", columnList = "test_run_id")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestRunSessionSampleEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "test_run_id", nullable = false)
  private TestRunEntity testRun;

  @Column(nullable = false)
  private int sessionIndex;

  @Column(nullable = false)
  private long startMs;

  @Column(nullable = false)
  private long durationMs;

  @Column(nullable = false)
  private boolean success;
}
