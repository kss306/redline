package de.redline.backend.client;

import de.redline.backend.dto.external.AiDecisionDto;
import de.redline.backend.dto.external.AiDecisionResponseDto;
import de.redline.backend.dto.external.AiHealthDto;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AiServiceClientTest {

  private MockRestServiceServer mockServer;
  private AiServiceClient aiServiceClient;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8000");
    mockServer = MockRestServiceServer.bindTo(builder).build();
    aiServiceClient = new AiServiceClient(builder.build());
  }

  @Test
  void health_returns_ok_status() {
    mockServer.expect(requestTo(containsString("/health")))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(
            """
            {"status":"ok","model_loaded":false,"version":"dev"}
            """,
            MediaType.APPLICATION_JSON));

    AiHealthDto result = aiServiceClient.health();

    assertThat(result.status()).isEqualTo("ok");
    assertThat(result.modelLoaded()).isFalse();
    assertThat(result.version()).isEqualTo("dev");
    mockServer.verify();
  }

  @Test
  void decide_returns_model_used() {
    mockServer.expect(requestTo(containsString("/decide")))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withSuccess(
            """
            {"answers":{"kategorie":{"choice":"suv"}},"model_used":"multilingual"}
            """,
            MediaType.APPLICATION_JSON));

    AiDecisionDto request = new AiDecisionDto("3 Personen, 500km", Map.of());
    AiDecisionResponseDto result = aiServiceClient.decide(request);

    assertThat(result.modelUsed()).isEqualTo("multilingual");
    assertThat(result.answers()).containsKey("kategorie");
    mockServer.verify();
  }
}