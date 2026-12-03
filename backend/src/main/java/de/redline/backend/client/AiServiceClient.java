package de.redline.backend.client;

import de.redline.backend.dto.external.AiDecisionDto;
import de.redline.backend.dto.external.AiDecisionResponseDto;
import de.redline.backend.dto.external.AiHealthDto;
import de.redline.backend.exception.AiServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiServiceClient {

  private final RestClient aiServiceRestClient;

  public AiHealthDto health() {
    try {
      return aiServiceRestClient.get()
          .uri("/health")
          .retrieve()
          .body(AiHealthDto.class);
    } catch (RestClientException e) {
      log.error("ai-service health check failed: {}", e.getMessage());
      throw new AiServiceException("ai-service not reachable", e);
    }
  }

  public AiDecisionResponseDto decide(AiDecisionDto request) {
    try {
      return aiServiceRestClient.post()
          .uri("/decide")
          .contentType(MediaType.APPLICATION_JSON)
          .body(request)
          .retrieve()
          .body(AiDecisionResponseDto.class);
    } catch (HttpClientErrorException e) {
      log.error("ai-service 4xx: {} — {}", e.getStatusCode(), e.getResponseBodyAsString());
      throw new AiServiceException("ai-service request failed", e);
    } catch (RestClientException e) {
      log.error("ai-service unreachable: {}", e.getMessage());
      throw new AiServiceException("ai-service request failed", e);
    }
  }
}