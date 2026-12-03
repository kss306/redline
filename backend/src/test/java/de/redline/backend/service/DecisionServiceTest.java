package de.redline.backend.service;

import de.redline.backend.client.AiServiceClient;
import de.redline.backend.dto.external.AiDecisionDto;
import de.redline.backend.dto.external.AiDecisionResponseDto;
import de.redline.backend.dto.request.DecideRequest;
import de.redline.backend.dto.response.DecideResponse;
import de.redline.backend.exception.AiServiceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DecisionServiceTest {

  @Mock
  private AiServiceClient aiServiceClient;

  @InjectMocks
  private DecisionService decisionService;

  @Test
  void decide_returns_response_from_ai_service() {
    var aiResponse = new AiDecisionResponseDto(
        Map.of("kategorie", Map.of("choice", "suv")),
        "multilingual"
    );
    when(aiServiceClient.decide(any(AiDecisionDto.class))).thenReturn(aiResponse);

    DecideResponse result = decisionService.decide(
        new DecideRequest("3 Personen, 500km", Map.of())
    );

    assertThat(result.modelUsed()).isEqualTo("multilingual");
    assertThat(result.answers()).containsKey("kategorie");
  }

  @Test
  void decide_throws_ai_service_exception_when_client_fails() {
    when(aiServiceClient.decide(any(AiDecisionDto.class)))
        .thenThrow(new RestClientException("connection refused"));

    assertThatThrownBy(() -> decisionService.decide(
        new DecideRequest("3 Personen, 500km", Map.of())
    ))
        .isInstanceOf(AiServiceException.class)
        .hasMessageContaining("ai-service");
  }
}