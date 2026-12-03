package de.redline.backend.exception;

public class TenantNotFoundException extends RuntimeException {

  public TenantNotFoundException(String slug) {
    super("Tenant nicht gefunden: " + slug);
  }
}