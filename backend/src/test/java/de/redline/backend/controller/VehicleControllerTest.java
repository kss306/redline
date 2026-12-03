package de.redline.backend.controller;

import de.redline.backend.dto.response.VehicleResponse;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.exception.VehicleCategoryNotFoundException;
import de.redline.backend.service.VehicleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VehicleController.class)
class VehicleControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockitoBean private VehicleService vehicleService;

  @Test
  void searchVehicles_returns200_withResults() throws Exception {
    var vehicle = new VehicleResponse(1L, "VIN0000000TEST01", "Nexon Motors", "Cruiser",
        "Premium", "PREMIUM", "AVAILABLE", "M-RL-1234", 2024,
        "Pearl White", "PETROL", "AUTOMATIC", (short) 5);

    when(vehicleService.searchVehicles("redline-central", "AVAILABLE", "PREMIUM"))
        .thenReturn(List.of(vehicle));

    mockMvc.perform(get("/api/vehicles")
            .param("tenantSlug", "redline-central")
            .param("status", "AVAILABLE")
            .param("category", "PREMIUM"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].vin").value("VIN0000000TEST01"))
        .andExpect(jsonPath("$[0].currentStatus").value("AVAILABLE"))
        .andExpect(jsonPath("$[0].categoryCode").value("PREMIUM"));
  }

  @Test
  void searchVehicles_returns200_emptyList_whenNoResults() throws Exception {
    when(vehicleService.searchVehicles("redline-central", null, null))
        .thenReturn(List.of());

    mockMvc.perform(get("/api/vehicles")
            .param("tenantSlug", "redline-central"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isEmpty());
  }

  @Test
  void searchVehicles_returns400_whenTenantSlugMissing() throws Exception {
    mockMvc.perform(get("/api/vehicles"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void searchVehicles_returns404_whenTenantNotFound() throws Exception {
    when(vehicleService.searchVehicles("unknown", null, null))
        .thenThrow(new TenantNotFoundException("unknown"));

    mockMvc.perform(get("/api/vehicles")
            .param("tenantSlug", "unknown"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("NOT_FOUND"));
  }

  @Test
  void searchVehicles_returns404_whenCategoryNotFound() throws Exception {
    when(vehicleService.searchVehicles("redline-central", null, "INVALID"))
        .thenThrow(new VehicleCategoryNotFoundException("INVALID"));

    mockMvc.perform(get("/api/vehicles")
            .param("tenantSlug", "redline-central")
            .param("category", "INVALID"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("NOT_FOUND"));
  }
}