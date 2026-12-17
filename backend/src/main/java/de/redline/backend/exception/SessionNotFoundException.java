package de.redline.backend.exception;

public class SessionNotFoundException extends RuntimeException {

  public SessionNotFoundException(String sessionToken) {
    super("Session nicht gefunden: " + sessionToken);
  }
}