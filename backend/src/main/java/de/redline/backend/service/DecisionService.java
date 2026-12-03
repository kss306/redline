package de.redline.backend.service;

import de.redline.backend.client.AiServiceClient;
import de.redline.backend.dto.external.AiDecisionDto;
import de.redline.backend.dto.request.DecideRequest;
import de.redline.backend.dto.response.DecideResponse;
import de.redline.backend.exception.AiServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

@Service
@RequiredArgsConstructor
public class DecisionService {

  private final AiServiceClient aiServiceClient;

  public DecideResponse decide(DecideRequest request) {
    try {
      var aiResponse = aiServiceClient.decide(
          new AiDecisionDto(request.state(), request.questions())
      );
      return new DecideResponse(aiResponse.answers(), aiResponse.modelUsed());
    } catch (RestClientException e) {
      throw new AiServiceException("ai-service request failed", e);
    }
  }
}
