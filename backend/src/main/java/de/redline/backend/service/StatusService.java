package de.redline.backend.service;

import de.redline.backend.client.AiServiceClient;
import de.redline.backend.dto.external.AiHealthDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatusService {

  private final AiServiceClient aiServiceClient;

  public AiHealthDto getAiServiceHealth() {
    return aiServiceClient.health();
  }
}
