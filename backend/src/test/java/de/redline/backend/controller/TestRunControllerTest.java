package de.redline.backend.controller;

import de.redline.backend.dto.response.TestRunResponse;
import de.redline.backend.exception.TenantNotFoundException;
import de.redline.backend.exception.TestRunNotFoundException;
import de.redline.backend.service.LoadTestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TestRunController.class)
class TestRunControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private LoadTestService loadTestService;

  private TestRunResponse buildResponse() {
    return new TestRunResponse(1L, "redline-central", "COMPLETED",
        20, 5, 20, 0, 450L, 44.4, LocalDateTime.now(), LocalDateTime.now());
  }

  @Test
  void startTestRun_shouldReturn201WithTestRunResponse() throws Exception {
    when(loadTestService.startTestRun(any())).thenReturn(buildResponse());

    mockMvc.perform(post("/api/testrun")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "tenantSlug": "redline-central",
                  "sessionCount": 20,
                  "concurrency": 5
                }
                """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.testRunId").value(1))
        .andExpect(jsonPath("$.status").value("COMPLETED"))
        .andExpect(jsonPath("$.successCount").value(20))
        .andExpect(jsonPath("$.errorCount").value(0))
        .andExpect(jsonPath("$.throughputPerSecond").isNumber());
  }

  @Test
  void startTestRun_shouldReturn400_whenTenantSlugIsBlank() throws Exception {
    mockMvc.perform(post("/api/testrun")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "tenantSlug": "", "sessionCount": 20, "concurrency": 5 }
                """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void startTestRun_shouldReturn400_whenSessionCountIsZero() throws Exception {
    mockMvc.perform(post("/api/testrun")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "tenantSlug": "redline-central", "sessionCount": 0, "concurrency": 5 }
                """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void startTestRun_shouldReturn404_whenTenantNotFound() throws Exception {
    when(loadTestService.startTestRun(any()))
        .thenThrow(new TenantNotFoundException("unknown"));

    mockMvc.perform(post("/api/testrun")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "tenantSlug": "unknown", "sessionCount": 10, "concurrency": 2 }
                """))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("NOT_FOUND"));
  }

  @Test
  void getTestRun_shouldReturn200WithTestRunResponse() throws Exception {
    when(loadTestService.getTestRun(1L)).thenReturn(buildResponse());

    mockMvc.perform(get("/api/testrun/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.testRunId").value(1))
        .andExpect(jsonPath("$.successCount").value(20));
  }

  @Test
  void getTestRun_shouldReturn404_whenTestRunNotFound() throws Exception {
    when(loadTestService.getTestRun(99L))
        .thenThrow(new TestRunNotFoundException(99L));

    mockMvc.perform(get("/api/testrun/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("NOT_FOUND"));
  }
}