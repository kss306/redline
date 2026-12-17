package de.redline.backend.controller;

import de.redline.backend.dto.request.SessionCloseRequest;
import de.redline.backend.dto.request.SessionConnectRequest;
import de.redline.backend.dto.response.SessionStatusResponse;
import de.redline.backend.service.SessionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionWebSocketControllerTest {

  @Mock
  private SessionService sessionService;

  @InjectMocks
  private SessionWebSocketController sessionWebSocketController;

  private SessionStatusResponse activeResponse;

  @BeforeEach
  void setUp() {
    activeResponse = new SessionStatusResponse(
        1L,
        "token-abc-123",
        42L,
        "redline-central",
        "ACTIVE",
        LocalDateTime.now(),
        null
    );
  }

  @Test
  void openSession_shouldDelegateToServiceAndReturnResponse() {
    SessionConnectRequest request = new SessionConnectRequest(42L, "redline-central", "Mozilla/5.0");
    when(sessionService.openSession(42L, "redline-central", "Mozilla/5.0"))
        .thenReturn(activeResponse);

    SessionStatusResponse result = sessionWebSocketController.openSession(request);

    assertThat(result).isEqualTo(activeResponse);
    verify(sessionService).openSession(42L, "redline-central", "Mozilla/5.0");
  }

  @Test
  void closeSession_shouldDelegateToServiceAndReturnClosedResponse() {
    SessionCloseRequest request = new SessionCloseRequest("token-abc-123");
    SessionStatusResponse closedResponse = new SessionStatusResponse(
        1L, "token-abc-123", 42L, "redline-central",
        "CLOSED", LocalDateTime.now().minusMinutes(10), LocalDateTime.now()
    );
    when(sessionService.closeSession("token-abc-123")).thenReturn(closedResponse);

    SessionStatusResponse result = sessionWebSocketController.closeSession(request);

    assertThat(result.status()).isEqualTo("CLOSED");
    assertThat(result.disconnectedAt()).isNotNull();
    verify(sessionService).closeSession("token-abc-123");
  }
}