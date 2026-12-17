package de.redline.backend.exception;

public class TestRunNotFoundException extends RuntimeException {

  public TestRunNotFoundException(Long id) {
    super("Test-Run nicht gefunden: " + id);
  }
}