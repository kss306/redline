package de.redline.backend.service;

import de.redline.backend.dto.response.VehicleResponse;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.exception.VehicleCategoryNotFoundException;
import de.redline.backend.mapper.VehicleMapper;
import de.redline.backend.repository.fleet.FleetVehicleRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehicleService {

  private final TenantRepository tenantRepository;
  private final VehicleCategoryRepository vehicleCategoryRepository;
  private final FleetVehicleRepository fleetVehicleRepository;
  private final VehicleMapper vehicleMapper;

  @Transactional(readOnly = true)
  public List<VehicleResponse> searchVehicles(String tenantSlug, String status, String categoryCode) {
    var tenant = tenantRepository.findBySlug(tenantSlug)
        .orElseThrow(() -> new TenantNotFoundException(tenantSlug));

    VehicleCategoryEntity category = null;
    if (categoryCode != null) {
      category = vehicleCategoryRepository.findByCode(categoryCode)
          .orElseThrow(() -> new VehicleCategoryNotFoundException(categoryCode));
    }

    log.debug("Fahrzeugsuche: tenant={}, status={}, category={}", tenantSlug, status, categoryCode);

    return fleetVehicleRepository
        .findByTenantWithFilters(tenant, status, category)
        .stream()
        .map(vehicleMapper::toResponse)
        .toList();
  }
}