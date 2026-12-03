package de.redline.backend.exception;

public class VehicleCategoryNotFoundException extends RuntimeException {

  public VehicleCategoryNotFoundException(String code) {
    super("Fahrzeugkategorie nicht gefunden: " + code);
  }
}