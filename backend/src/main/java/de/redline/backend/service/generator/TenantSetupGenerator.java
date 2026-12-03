package de.redline.backend.service.generator;

import de.redline.backend.entity.booking.RatePlanEntity;
import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.fleet.VehicleCategoryRateEntity;
import de.redline.backend.entity.fleet.VehicleMakeEntity;
import de.redline.backend.entity.fleet.VehicleModelEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.booking.RatePlanRepository;
import de.redline.backend.repository.booking.RentalStationRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRateRepository;
import de.redline.backend.repository.fleet.VehicleMakeRepository;
import de.redline.backend.repository.fleet.VehicleModelRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static de.redline.backend.service.generator.GeneratorConstants.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantSetupGenerator {

  private final TenantRepository tenantRepository;
  private final VehicleMakeRepository vehicleMakeRepository;
  private final VehicleModelRepository vehicleModelRepository;
  private final RentalStationRepository rentalStationRepository;
  private final RatePlanRepository ratePlanRepository;
  private final VehicleCategoryRateRepository vehicleCategoryRateRepository;

  public List<TenantEntity> getOrCreateTenants() {
    if (tenantRepository.count() > 0) {
      return tenantRepository.findAll();
    }
    List<TenantEntity> tenants = new ArrayList<>();
    for (String[] d : TENANT_DEFINITIONS) {
      tenants.add(tenantRepository.save(TenantEntity.builder()
          .name(d[0]).slug(d[1]).countryCode(d[2])
          .currencyCode(d[3]).timezone(d[4]).build()));
    }
    log.info("Created {} tenants", tenants.size());
    return tenants;
  }

  public void setupTenantReferenceData(TenantEntity tenant,
      List<VehicleCategoryEntity> categories) {
    if (!vehicleMakeRepository.findByTenant(tenant).isEmpty()) {
      return;
    }
    for (String[] makeDef : MAKE_DEFINITIONS) {
      VehicleMakeEntity make = vehicleMakeRepository.save(VehicleMakeEntity.builder()
          .tenant(tenant).code(makeDef[0]).name(makeDef[1])
          .countryOfOrigin(makeDef[2]).build());
      for (String[] modelDef : MODEL_DEFINITIONS) {
        vehicleModelRepository.save(VehicleModelEntity.builder()
            .make(make).code(modelDef[0])
            .name(makeDef[1] + " " + modelDef[1])
            .bodyStyle(modelDef[2]).modelYearFrom(2020).build());
      }
    }
    for (int i = 0; i < CITIES.length; i++) {
      rentalStationRepository.save(RentalStationEntity.builder()
          .tenant(tenant)
          .code(tenantPrefix(tenant) + "-STN-" + String.format("%02d", i + 1))
          .name(CITIES[i] + " Station").city(CITIES[i])
          .countryCode(tenant.getCountryCode()).airport(i < 2).build());
    }
    for (int idx = 0; idx < categories.size(); idx++) {
      VehicleCategoryEntity cat = categories.get(idx);
      RatePlanEntity plan = ratePlanRepository.save(RatePlanEntity.builder()
          .tenant(tenant)
          .rateCode("DAILY-" + cat.getCode() + "-" + tenantPrefix(tenant))
          .rateType("DAILY").name("Daily " + cat.getName())
          .validFrom(LocalDate.of(2026, 1, 1))
          .basePriceEur(new BigDecimal("40.00").add(new BigDecimal(idx * 20)))
          .pricePerKmEur(new BigDecimal("0.20"))
          .freeKmPerDay(200).minAgeYears(21).build());
      vehicleCategoryRateRepository.save(VehicleCategoryRateEntity.builder()
          .category(cat).ratePlan(plan).tenant(tenant)
          .validFrom(LocalDate.of(2026, 1, 1)).build());
    }
  }
}
