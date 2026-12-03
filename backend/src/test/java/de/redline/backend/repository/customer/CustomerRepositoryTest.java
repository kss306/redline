package de.redline.backend.repository.customer;

import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.customer.LoyaltyTierEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class CustomerRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private TenantRepository tenantRepository;

  @Autowired
  private LoyaltyTierRepository loyaltyTierRepository;

  private TenantEntity tenant;
  private LoyaltyTierEntity goldTier;

  @BeforeEach
  void setUp() {
    tenant = tenantRepository.save(TenantEntity.builder()
        .name("Redline Germany GmbH")
        .slug("redline-de")
        .build());
    goldTier = loyaltyTierRepository.save(LoyaltyTierEntity.builder()
        .name("GOLD")
        .minBookings(20)
        .minSpendingEur(new BigDecimal("2000.00"))
        .discountPct(new BigDecimal("10.00"))
        .prioritySupport(true)
        .freeUpgrades(true)
        .build());
  }

  @Test
  void shouldPersistCustomerWithoutLoyaltyTier() {
    CustomerEntity customer = CustomerEntity.builder()
        .tenant(tenant)
        .customerNumber("C-00001")
        .firstName("Max")
        .lastName("Mustermann")
        .email("max.mustermann@example.com")
        .phone("+49 171 1234567")
        .dateOfBirth(LocalDate.of(1990, 5, 15))
        .nationality("DEU")
        .build();

    CustomerEntity saved = customerRepository.save(customer);

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getCustomerNumber()).isEqualTo("C-00001");
    assertThat(saved.getLoyaltyTier()).isNull();
    assertThat(saved.getTotalBookingsCount()).isZero();
    assertThat(saved.isVip()).isFalse();
  }

  @Test
  void shouldPersistCustomerWithLoyaltyTier() {
    CustomerEntity customer = CustomerEntity.builder()
        .tenant(tenant)
        .customerNumber("C-00002")
        .firstName("Anna")
        .lastName("Schmidt")
        .email("anna.schmidt@example.com")
        .loyaltyTier(goldTier)
        .vip(true)
        .build();

    CustomerEntity saved = customerRepository.save(customer);

    assertThat(saved.getLoyaltyTier()).isNotNull();
    assertThat(saved.getLoyaltyTier().getName()).isEqualTo("GOLD");
    assertThat(saved.isVip()).isTrue();
  }

  @Test
  void shouldFindByTenantAndCustomerNumber() {
    customerRepository.save(CustomerEntity.builder()
        .tenant(tenant)
        .customerNumber("C-00003")
        .firstName("Hans")
        .lastName("Müller")
        .email("hans.mueller@example.com")
        .build());

    assertThat(customerRepository.findByTenantAndCustomerNumber(tenant, "C-00003")).isPresent();
    assertThat(customerRepository.findByTenantAndCustomerNumber(tenant, "C-99999")).isEmpty();
  }

  @Test
  void shouldFindByTenantAndEmail() {
    customerRepository.save(CustomerEntity.builder()
        .tenant(tenant)
        .customerNumber("C-00004")
        .firstName("Lisa")
        .lastName("Weber")
        .email("lisa.weber@example.com")
        .build());

    assertThat(customerRepository.findByTenantAndEmail(tenant, "lisa.weber@example.com")).isPresent();
    assertThat(customerRepository.findByTenantAndEmail(tenant, "unknown@example.com")).isEmpty();
  }

  @Test
  void shouldEnforceUniqueCustomerNumberPerTenant() {
    customerRepository.save(CustomerEntity.builder()
        .tenant(tenant)
        .customerNumber("C-00005")
        .firstName("Peter")
        .lastName("Klein")
        .email("peter.klein@example.com")
        .build());

    assertThatThrownBy(() -> customerRepository.saveAndFlush(
        CustomerEntity.builder()
            .tenant(tenant)
            .customerNumber("C-00005")
            .firstName("Duplicate")
            .lastName("User")
            .email("duplicate@example.com")
            .build()
    )).isInstanceOf(DataIntegrityViolationException.class);
  }
}