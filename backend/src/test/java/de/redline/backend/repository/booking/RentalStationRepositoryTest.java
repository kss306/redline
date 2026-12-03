package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class RentalStationRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private RentalStationRepository rentalStationRepository;

  @Autowired
  private TenantRepository tenantRepository;

  private TenantEntity tenantA;
  private TenantEntity tenantB;

  @BeforeEach
  void setUp() {
    tenantA = tenantRepository.save(TenantEntity.builder()
        .name("Redline Germany GmbH")
        .slug("redline-de")
        .build());
    tenantB = tenantRepository.save(TenantEntity.builder()
        .name("Redline Austria GmbH")
        .slug("redline-at")
        .build());
  }

  @Test
  void shouldPersistAndRetrieveStation() {
    RentalStationEntity station = RentalStationEntity.builder()
        .tenant(tenantA)
        .code("BER-AIRPORT")
        .name("Berlin Brandenburg Airport")
        .street("Willy-Brandt-Platz 1")
        .city("Berlin")
        .zip("12529")
        .countryCode("DEU")
        .latitude(new BigDecimal("52.366667"))
        .longitude(new BigDecimal("13.503333"))
        .phone("+49 30 60911150")
        .email("berlin@redline.de")
        .capacityVehicles(50)
        .airport(true)
        .build();

    RentalStationEntity saved = rentalStationRepository.save(station);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getCode()).isEqualTo("BER-AIRPORT");
    assertThat(saved.isAirport()).isTrue();
    assertThat(saved.isActive()).isTrue();
    assertThat(saved.getTenant().getId()).isEqualTo(tenantA.getId());
  }

  @Test
  void shouldFindByTenant() {
    rentalStationRepository.save(RentalStationEntity.builder()
        .tenant(tenantA).code("BER-CITY").name("Berlin City").city("Berlin").countryCode("DEU").airport(false).build());
    rentalStationRepository.save(RentalStationEntity.builder()
        .tenant(tenantA).code("MUC-AIRPORT").name("Munich Airport").city("Munich").countryCode("DEU").airport(true).build());
    rentalStationRepository.save(RentalStationEntity.builder()
        .tenant(tenantB).code("VIE-AIRPORT").name("Vienna Airport").city("Vienna").countryCode("AUT").airport(true).build());

    assertThat(rentalStationRepository.findByTenant(tenantA)).hasSize(2);
    assertThat(rentalStationRepository.findByTenant(tenantB)).hasSize(1);
  }

  @Test
  void shouldFindByTenantAndCode() {
    rentalStationRepository.save(RentalStationEntity.builder()
        .tenant(tenantA).code("HAM-CITY").name("Hamburg City").city("Hamburg").countryCode("DEU").airport(false).build());

    assertThat(rentalStationRepository.findByTenantAndCode(tenantA, "HAM-CITY")).isPresent();
    assertThat(rentalStationRepository.findByTenantAndCode(tenantB, "HAM-CITY")).isEmpty();
  }

  @Test
  void shouldFindByTenantAndAirport() {
    rentalStationRepository.save(RentalStationEntity.builder()
        .tenant(tenantA).code("FRA-AIRPORT").name("Frankfurt Airport").city("Frankfurt").countryCode("DEU").airport(true).build());
    rentalStationRepository.save(RentalStationEntity.builder()
        .tenant(tenantA).code("FRA-CITY").name("Frankfurt City").city("Frankfurt").countryCode("DEU").airport(false).build());

    assertThat(rentalStationRepository.findByTenantAndAirport(tenantA, true)).hasSize(1);
    assertThat(rentalStationRepository.findByTenantAndAirport(tenantA, false)).hasSize(1);
  }

  @Test
  void shouldEnforceUniqueCodePerTenant() {
    rentalStationRepository.save(RentalStationEntity.builder()
        .tenant(tenantA).code("DUS-CITY").name("Düsseldorf City").city("Düsseldorf").countryCode("DEU").airport(false).build());

    assertThatThrownBy(() -> rentalStationRepository.saveAndFlush(
        RentalStationEntity.builder()
            .tenant(tenantA).code("DUS-CITY").name("Duplicate").city("Düsseldorf").countryCode("DEU").airport(false).build()
    )).isInstanceOf(DataIntegrityViolationException.class);
  }
}