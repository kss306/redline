package de.redline.backend.exception;

public class RentalStationNotFoundException extends RuntimeException {

  public RentalStationNotFoundException(String code) {
    super("Station nicht gefunden: " + code);
  }
}