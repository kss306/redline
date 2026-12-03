package de.redline.backend.service;

import de.redline.backend.dto.response.VehicleResponse;
import de.redline.backend.entity.fleet.FleetVehicleEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.entity.fleet.VehicleCategoryEntity;
import de.redline.backend.entity.fleet.VehicleMakeEntity;
import de.redline.backend.entity.fleet.VehicleModelEntity;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.exception.VehicleCategoryNotFoundException;
import de.redline.backend.mapper.VehicleMapper;
import de.redline.backend.repository.fleet.FleetVehicleRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

  @Mock private TenantRepository tenantRepository;
  @Mock private VehicleCategoryRepository vehicleCategoryRepository;
  @Mock private FleetVehicleRepository fleetVehicleRepository;
  @Mock private VehicleMapper vehicleMapper;

  @InjectMocks private VehicleService vehicleService;

  private final TenantEntity tenant = TenantEntity.builder()
      .id(1L).name("Redline Central").slug("redline-central").build();

  private final VehicleCategoryEntity categoryPremium = VehicleCategoryEntity.builder()
      .id(2L).code("PREMIUM").name("Premium").build();

  private FleetVehicleEntity buildVehicle() {
    var make = VehicleMakeEntity.builder().code("NEXON").name("Nexon Motors").build();
    var model = VehicleModelEntity.builder().code("CRUISER").name("Cruiser").build();
    return FleetVehicleEntity.builder()
        .id(10L).vin("VIN0000000TEST01").make(make).model(model)
        .category(categoryPremium).currentStatus("AVAILABLE").build();
  }

  @Test
  void searchVehicles_returnsResultsForAllFilters() {
    var vehicle = buildVehicle();
    var response = new VehicleResponse(10L, "VIN0000000TEST01", "Nexon Motors", "Cruiser",
        "Premium", "PREMIUM", "AVAILABLE", null, null, null, null, null, null);

    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(vehicleCategoryRepository.findByCode("PREMIUM")).thenReturn(Optional.of(categoryPremium));
    when(fleetVehicleRepository.findByTenantWithFilters(tenant, "AVAILABLE", categoryPremium))
        .thenReturn(List.of(vehicle));
    when(vehicleMapper.toResponse(vehicle)).thenReturn(response);

    List<VehicleResponse> result = vehicleService.searchVehicles("redline-central", "AVAILABLE", "PREMIUM");

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().vin()).isEqualTo("VIN0000000TEST01");
    verify(fleetVehicleRepository).findByTenantWithFilters(tenant, "AVAILABLE", categoryPremium);
  }

  @Test
  void searchVehicles_withNoFilters_passesNullsToRepository() {
    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(fleetVehicleRepository.findByTenantWithFilters(tenant, null, null))
        .thenReturn(List.of());

    vehicleService.searchVehicles("redline-central", null, null);

    verify(fleetVehicleRepository).findByTenantWithFilters(eq(tenant), eq(null), eq(null));
  }

  @Test
  void searchVehicles_throwsTenantNotFoundException_whenTenantNotFound() {
    when(tenantRepository.findBySlug("unknown")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> vehicleService.searchVehicles("unknown", null, null))
        .isInstanceOf(TenantNotFoundException.class)
        .hasMessageContaining("unknown");
  }

  @Test
  void searchVehicles_throwsVehicleCategoryNotFoundException_whenCategoryNotFound() {
    when(tenantRepository.findBySlug("redline-central")).thenReturn(Optional.of(tenant));
    when(vehicleCategoryRepository.findByCode("NONEXISTENT")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> vehicleService.searchVehicles("redline-central", null, "NONEXISTENT"))
        .isInstanceOf(VehicleCategoryNotFoundException.class)
        .hasMessageContaining("NONEXISTENT");
  }
}