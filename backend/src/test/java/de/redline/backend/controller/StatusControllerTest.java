package de.redline.backend.controller;

import de.redline.backend.dto.external.AiHealthDto;
import de.redline.backend.service.StatusService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StatusController.class)
class StatusControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private StatusService statusService;

  @Test
  void status_returns_200_with_ai_service_health() throws Exception {
    when(statusService.getAiServiceHealth())
        .thenReturn(new AiHealthDto("ok", true, "dev"));

    mockMvc.perform(get("/api/status")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("ok"))
        .andExpect(jsonPath("$.model_loaded").value(true));
  }
}
