package de.redline.backend.controller;

import de.redline.backend.dto.request.DecideRequest;
import de.redline.backend.dto.response.DecideResponse;
import de.redline.backend.exception.AiServiceException;
import de.redline.backend.service.DecisionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DecisionController.class)
class DecisionControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DecisionService decisionService;

  @Test
  void decide_returns_200_with_response() throws Exception {
    when(decisionService.decide(any(DecideRequest.class)))
        .thenReturn(new DecideResponse(Map.of("kategorie", Map.of()), "multilingual"));

    mockMvc.perform(post("/api/decide")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                                {"state":"3 Personen","questions":{}}
                                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.modelUsed").value("multilingual"));
  }

  @Test
  void decide_returns_503_when_ai_service_unavailable() throws Exception {
    when(decisionService.decide(any(DecideRequest.class)))
        .thenThrow(new AiServiceException("ai-service request failed", new RuntimeException()));

    mockMvc.perform(post("/api/decide")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                                {"state":"3 Personen","questions":{}}
                                """))
        .andExpect(status().isServiceUnavailable());
  }
}