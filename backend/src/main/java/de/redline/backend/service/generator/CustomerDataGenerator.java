package de.redline.backend.service.generator;

import de.redline.backend.entity.customer.CustomerEntity;
import de.redline.backend.entity.customer.LoyaltyTierEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.customer.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static de.redline.backend.service.generator.GeneratorConstants.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerDataGenerator {

  private final CustomerRepository customerRepository;

  public List<CustomerEntity> getOrCreateCustomers(TenantEntity tenant,
      List<LoyaltyTierEntity> tiers, int count) {
    String firstNumber = String.format("C-00001-%s", tenantPrefix(tenant));
    if (customerRepository.findByTenantAndCustomerNumber(tenant, firstNumber).isPresent()) {
      return List.of();
    }
    List<CustomerEntity> customers = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      String firstName = FIRST_NAMES[RNG.nextInt(FIRST_NAMES.length)];
      String lastName  = LAST_NAMES[RNG.nextInt(LAST_NAMES.length)];
      LoyaltyTierEntity tier = (!tiers.isEmpty() && i % 5 == 0)
          ? tiers.get(RNG.nextInt(tiers.size())) : null;
      customers.add(customerRepository.save(CustomerEntity.builder()
          .tenant(tenant)
          .customerNumber(String.format("C-%05d-%s", i + 1, tenantPrefix(tenant)))
          .firstName(firstName).lastName(lastName)
          .email(firstName.toLowerCase() + "." + lastName.toLowerCase() + i + "@testmail.example")
          .phone("+49 170 " + String.format("%07d", RNG.nextInt(9_999_999)))
          .dateOfBirth(LocalDate.of(
              1970 + RNG.nextInt(35), 1 + RNG.nextInt(12), 1 + RNG.nextInt(28)))
          .nationality("DEU")
          .city(CITIES[RNG.nextInt(CITIES.length)])
          .countryCode(tenant.getCountryCode())
          .loyaltyTier(tier)
          .marketingOptIn(RNG.nextBoolean())
          .build()));
    }
    log.info("Created {} customers for tenant {}", customers.size(), tenant.getSlug());
    return customers;
  }
}
