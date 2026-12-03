package de.redline.backend.service.generator;

import de.redline.backend.entity.tenant.TenantEntity;

import java.util.Random;

public final class GeneratorConstants {

  public static final Random RNG = new Random(42L);

  public static final String[][] TENANT_DEFINITIONS = {
      {"Redline Central GmbH", "redline-central",  "DEU", "EUR", "Europe/Berlin"},
      {"Redline North GmbH",   "redline-north",    "DEU", "EUR", "Europe/Berlin"},
      {"Redline South GmbH",   "redline-south",    "DEU", "EUR", "Europe/Berlin"},
      {"Redline West AG",      "redline-west",     "CHE", "CHF", "Europe/Zurich"},
      {"Redline East s.r.o.",  "redline-east",     "CZE", "CZK", "Europe/Prague"},
      {"Redline Benelux BV",   "redline-benelux",  "NLD", "EUR", "Europe/Amsterdam"},
      {"Redline Alpine GmbH",  "redline-alpine",   "AUT", "EUR", "Europe/Vienna"}
  };

  public static final String[][] MAKE_DEFINITIONS = {
      {"NEXON", "Nexon Motors",    "DEU"},
      {"VELOX", "Velox Auto",      "DEU"},
      {"AURUM", "Aurum Cars",      "CHE"},
      {"DRIVA", "Driva",           "NLD"},
      {"ZENTO", "Zento Mobility",  "BEL"}
  };

  public static final String[][] MODEL_DEFINITIONS = {
      {"APEX",    "Apex",    "SEDAN"},
      {"CRUISER", "Cruiser", "SEDAN"},
      {"SUMMIT",  "Summit",  "SUV"},
      {"TOURING", "Touring", "WAGON"}
  };

  public static final String[] FIRST_NAMES = {
      "Alex", "Jordan", "Morgan", "Taylor", "Casey", "Riley", "Avery",
      "Quinn", "Sage", "Blake", "Reese", "Hayden", "Peyton", "Drew",
      "Logan", "Cameron", "Robin", "Jamie", "Ellis", "Dana"
  };

  public static final String[] LAST_NAMES = {
      "Miller", "Clarke", "Adams", "Torres", "Hayes", "Brooks", "Cooper",
      "Ward", "Morris", "Stone", "Hunt", "Baker", "Fisher", "Webb",
      "Grant", "Lane", "Fox", "Hart", "Cole", "Reed"
  };

  public static final String[] CITIES = {
      "Berlin", "Hamburg", "Frankfurt", "Cologne", "Stuttgart",
      "Leipzig", "Dresden", "Hanover", "Nuremberg", "Dortmund"
  };

  public static final String[] FUEL_TYPES    = {"PETROL", "DIESEL", "HYBRID", "ELECTRIC"};
  public static final String[] TRANSMISSIONS = {"MANUAL", "AUTOMATIC"};
  public static final String[] DRIVE_TYPES   = {"FWD", "RWD", "AWD"};

  public static final String[] COLORS = {
      "Pearl White", "Midnight Black", "Steel Grey",
      "Ocean Blue", "Racing Red", "Forest Green"
  };
  public static final String[] COLOR_CODES = {"W01", "B01", "G01", "U01", "R01", "F01"};

  public static final String[] VEHICLE_STATUSES = {
      "AVAILABLE", "AVAILABLE", "AVAILABLE", "AVAILABLE",
      "IN_USE", "IN_USE", "MAINTENANCE", "RETIRED"
  };

  public static String tenantPrefix(TenantEntity tenant) {
    return tenant.getSlug().replace("redline-", "").substring(0, 2).toUpperCase();
  }

  private GeneratorConstants() {}
}
