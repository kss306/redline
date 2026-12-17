package de.redline.backend.controller;

import de.redline.backend.dto.request.SessionCloseRequest;
import de.redline.backend.dto.request.SessionConnectRequest;
import de.redline.backend.dto.response.SessionStatusResponse;
import de.redline.backend.service.SessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
@RequiredArgsConstructor
public class SessionWebSocketController {

  private final SessionService sessionService;

  @MessageMapping("/session.open")
  @SendTo("/topic/sessions")
  public SessionStatusResponse openSession(@Valid SessionConnectRequest request) {
    log.info("WebSocket session.open: customerId={}, tenant={}",
        request.customerId(), request.tenantSlug());
    return sessionService.openSession(
        request.customerId(),
        request.tenantSlug(),
        request.clientInfo()
    );
  }

  @MessageMapping("/session.close")
  @SendTo("/topic/sessions")
  public SessionStatusResponse closeSession(@Valid SessionCloseRequest request) {
    log.info("WebSocket session.close: token={}", request.sessionToken());
    return sessionService.closeSession(request.sessionToken());
  }
}