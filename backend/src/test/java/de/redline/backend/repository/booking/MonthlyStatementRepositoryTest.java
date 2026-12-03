package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.MonthlyStatementEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class MonthlyStatementRepositoryTest extends AbstractRepositoryTest {

    @Autowired private MonthlyStatementRepository monthlyStatementRepository;
    @Autowired private TenantRepository tenantRepository;

    private TenantEntity tenantA;
    private TenantEntity tenantB;

    @BeforeEach
    void setUp() {
        tenantA = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());
        tenantB = tenantRepository.save(TenantEntity.builder()
                .name("Redline Austria GmbH").slug("redline-at").build());
    }

    @Test
    void shouldPersistMonthlyStatement() {
        MonthlyStatementEntity statement = MonthlyStatementEntity.builder()
                .tenant(tenantA)
                .statementRef("STMT-2026-01-DE")
                .monthYear("2026-01")
                .generatedAt(LocalDateTime.now())
                .fileSizeBytes(204800L)
                .finalized(true)
                .build();

        MonthlyStatementEntity saved = monthlyStatementRepository.save(statement);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatementRef()).isEqualTo("STMT-2026-01-DE");
        assertThat(saved.getMonthYear()).isEqualTo("2026-01");
        assertThat(saved.isFinalized()).isTrue();
    }

    @Test
    void shouldFindByTenantAndMonthYear() {
        monthlyStatementRepository.save(MonthlyStatementEntity.builder()
                .tenant(tenantA).statementRef("STMT-2026-01-DE").monthYear("2026-01")
                .generatedAt(LocalDateTime.now()).finalized(true).build());

        assertThat(monthlyStatementRepository.findByTenantAndMonthYear(tenantA, "2026-01")).isPresent();
        assertThat(monthlyStatementRepository.findByTenantAndMonthYear(tenantA, "2026-02")).isEmpty();
        assertThat(monthlyStatementRepository.findByTenantAndMonthYear(tenantB, "2026-01")).isEmpty();
    }

    @Test
    void shouldFindByTenantAndFinalized() {
        monthlyStatementRepository.save(MonthlyStatementEntity.builder()
                .tenant(tenantA).statementRef("STMT-2026-01-DE").monthYear("2026-01")
                .generatedAt(LocalDateTime.now()).finalized(true).build());
        monthlyStatementRepository.save(MonthlyStatementEntity.builder()
                .tenant(tenantA).statementRef("STMT-2026-02-DE").monthYear("2026-02")
                .generatedAt(LocalDateTime.now()).finalized(false).build());

        assertThat(monthlyStatementRepository.findByTenantAndFinalized(tenantA, true)).hasSize(1);
        assertThat(monthlyStatementRepository.findByTenantAndFinalized(tenantA, false)).hasSize(1);
    }

    @Test
    void shouldEnforceUniqueStatementRefPerTenant() {
        monthlyStatementRepository.save(MonthlyStatementEntity.builder()
                .tenant(tenantA).statementRef("STMT-2026-03-DE").monthYear("2026-03")
                .generatedAt(LocalDateTime.now()).finalized(false).build());

        assertThatThrownBy(() -> monthlyStatementRepository.saveAndFlush(
                MonthlyStatementEntity.builder()
                        .tenant(tenantA).statementRef("STMT-2026-03-DE").monthYear("2026-03")
                        .generatedAt(LocalDateTime.now()).finalized(false).build()
        )).isInstanceOf(DataIntegrityViolationException.class);
    }
}
