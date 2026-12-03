package de.redline.backend.exception;

public class CustomerNotFoundException extends RuntimeException {

  public CustomerNotFoundException(Long id) {
    super("Kunde nicht gefunden: " + id);
  }
}