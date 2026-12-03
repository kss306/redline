package de.redline.backend.controller;

import de.redline.backend.dto.request.DataGeneratorRequest;
import de.redline.backend.dto.response.DataGeneratorResponse;
import de.redline.backend.service.DataGeneratorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DataGeneratorController.class)
class DataGeneratorControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DataGeneratorService dataGeneratorService;

  @Test
  void shouldReturn200WithGenerationStats() throws Exception {
    DataGeneratorResponse response = new DataGeneratorResponse(
        7, 35, 140, 7, 70, 28, 100, 100, 50, 532, 1234L);
    when(dataGeneratorService.generate(any())).thenReturn(response);

    mockMvc.perform(post("/api/generator/run")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "vehiclesPerTenant": 100,
                  "customersPerTenant": 100,
                  "bookingsPerTenant": 50,
                  "resetFirst": false
                }
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.tenantsCreated").value(7))
        .andExpect(jsonPath("$.vehiclesCreated").value(100))
        .andExpect(jsonPath("$.totalRecordsCreated").value(532))
        .andExpect(jsonPath("$.durationMs").value(1234));
  }

  @Test
  void shouldReturn400WhenVehiclesPerTenantIsZero() throws Exception {
    mockMvc.perform(post("/api/generator/run")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "vehiclesPerTenant": 0,
                  "customersPerTenant": 10,
                  "bookingsPerTenant": 5,
                  "resetFirst": false
                }
                """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn400WhenCustomersPerTenantIsZero() throws Exception {
    mockMvc.perform(post("/api/generator/run")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "vehiclesPerTenant": 10,
                  "customersPerTenant": 0,
                  "bookingsPerTenant": 5,
                  "resetFirst": false
                }
                """))
        .andExpect(status().isBadRequest());
  }
}
