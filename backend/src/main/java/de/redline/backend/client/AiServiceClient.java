package de.redline.backend.client;

import de.redline.backend.dto.external.AiDecisionDto;
import de.redline.backend.dto.external.AiDecisionResponseDto;
import de.redline.backend.dto.external.AiHealthDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class AiServiceClient {

  private final RestClient aiServiceRestClient;

  public AiHealthDto health() {
    return aiServiceRestClient.get()
        .uri("/health")
        .retrieve()
        .body(AiHealthDto.class);
  }

  public AiDecisionResponseDto decide(AiDecisionDto request) {
    return aiServiceRestClient.post()
        .uri("/decide")
        .body(request)
        .retrieve()
        .body(AiDecisionResponseDto.class);
  }
}