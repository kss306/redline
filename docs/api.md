# API Reference

The backend exposes a REST API at port `8080`. An interactive version is available at `http://localhost:8080/swagger-ui.html` when the service is running.

## Backend

### GET /api/status

Returns the health status of the ai-service, including whether the Laya model has finished loading.

**Response**

```json
{
  "status": "ok",
  "model_loaded": true,
  "version": "0.2.0"
}
```

| Field | Type | Description |
|---|---|---|
| `status` | `string` | `"ok"` when the ai-service is reachable |
| `model_loaded` | `boolean` | `true` once Laya has loaded the model weights |
| `version` | `string` | App version from the `APP_VERSION` env var, `"dev"` by default |

### POST /api/generator/run

Generates test data for all 7 tenants. Idempotent — safe to run multiple times.

**Request body**

```json
{
  "vehiclesPerTenant": 10,
  "customersPerTenant": 20,
  "bookingsPerTenant": 30,
  "resetFirst": false
}
```

| Field | Type | Default | Description |
|---|---|---|---|
| `vehiclesPerTenant` | `integer` | `10` | Fleet vehicles to create per tenant |
| `customersPerTenant` | `integer` | `20` | Customers to create per tenant |
| `bookingsPerTenant` | `integer` | `30` | Bookings to create per tenant |
| `resetFirst` | `boolean` | `false` | Deletes all existing data before generating |

**Response**

```json
{
  "tenantsProcessed": 7,
  "vehiclesCreated": 70,
  "customersCreated": 140,
  "bookingsCreated": 210,
  "durationMs": 1843
}
```

### GET /api/vehicles

Returns fleet vehicles for a tenant, with optional filters.

**Query parameters**

| Parameter | Required | Description |
|---|---|---|
| `tenantSlug` | yes | Tenant identifier, e.g. `redline-central` |
| `status` | no | Filter by vehicle status, e.g. `AVAILABLE`, `IN_USE`, `MAINTENANCE` |
| `category` | no | Filter by category code, e.g. `PREMIUM`, `ECONOMY` |

**Response** — array of vehicle objects, empty array if no results.

```json
[
  {
    "id": 1,
    "vin": "NEXON0000000000001",
    "make": "Nexon Motors",
    "model": "Cruiser",
    "category": "Premium",
    "categoryCode": "PREMIUM",
    "currentStatus": "AVAILABLE",
    "registrationPlate": "M-RL-1234",
    "modelYear": 2024,
    "colorName": "Pearl White",
    "fuelType": "PETROL",
    "transmission": "AUTOMATIC",
    "seatCount": 5
  }
]
```

**Errors**

| Status | Error code | Cause |
|---|---|---|
| `400` | — | `tenantSlug` parameter missing |
| `404` | `NOT_FOUND` | Tenant or category does not exist |

### POST /api/bookings

Creates a new rental booking. Returns `201 Created` with a `Location` header pointing to the new resource.

**Request body**

```json
{
  "tenantSlug": "redline-central",
  "customerId": 42,
  "categoryCode": "PREMIUM",
  "pickupStationCode": "MUC-AIRPORT",
  "returnStationCode": "MUC-AIRPORT",
  "scheduledPickupAt": "2026-12-20T10:00:00",
  "scheduledReturnAt": "2026-12-23T10:00:00"
}
```

| Field | Required | Description |
|---|---|---|
| `tenantSlug` | yes | Tenant identifier |
| `customerId` | yes | Internal customer ID |
| `categoryCode` | yes | Requested vehicle category |
| `pickupStationCode` | yes | Pickup station code within the tenant |
| `returnStationCode` | yes | Return station code within the tenant |
| `scheduledPickupAt` | yes | ISO 8601 datetime |
| `scheduledReturnAt` | no | ISO 8601 datetime |

**Response** — `201 Created`, `Location: /api/bookings/{id}`

```json
{
  "id": 100,
  "bookingRef": "RL-2026-A1B2C3D4",
  "bookingStatus": "CONFIRMED",
  "customerId": 42,
  "customerName": "Max Mustermann",
  "categoryCode": "PREMIUM",
  "pickupStationCode": "MUC-AIRPORT",
  "returnStationCode": "MUC-AIRPORT",
  "scheduledPickupAt": "2026-12-20T10:00:00",
  "scheduledReturnAt": "2026-12-23T10:00:00",
  "totalAmountEur": null
}
```

**Errors**

| Status | Error code | Cause |
|---|---|---|
| `400` | `VALIDATION_FAILED` | Missing required fields |
| `404` | `NOT_FOUND` | Tenant, customer, category, or station not found |

### GET /api/customers/{customerId}/bookings

Returns all bookings for a customer, sorted by creation date descending.

**Path parameter** — `customerId`: internal customer ID.

**Response** — array of booking objects in the same shape as the `POST /api/bookings` response. Empty array if the customer has no bookings.

**Errors**

| Status | Error code | Cause |
|---|---|---|
| `404` | `NOT_FOUND` | Customer does not exist |

### POST /api/decide

Sends a state and a set of Laya questions to the ai-service and returns structured decisions.

**Request body**

```json
{
  "state": "Ich wurde zweimal abgebucht.",
  "questions": {
    "kategorie": {
      "type": "choice",
      "instructions": "In welche Kategorie fällt diese Anfrage?",
      "criteria": {
        "billing": "Rechnungen, Zahlungen, Erstattungen",
        "technical": "Technische Probleme, Bugs, Ausfälle",
        "general": "Allgemeine Anfragen und sonstiges"
      }
    },
    "dringlichkeit": {
      "type": "score",
      "instructions": "Wie dringend ist die Anfrage?",
      "criteria": ["niedrig", "mittel", "hoch"]
    },
    "eskalation": {
      "type": "noul",
      "instructions": "Muss diese Anfrage eskaliert werden?"
    }
  }
}
```

**Question types**

| Type | `criteria` shape | Returns |
|---|---|---|
| `choice` | `Record<string, string>` — option key to description | `choice: string`, `probabilities: Record<string, number>` |
| `score` | `string[]` — ordered scale labels | `score: float` (0-based index into the criteria array) |
| `noul` | not required | `noul: float` — likelihood of "yes" between 0 and 1 |

**Response**

```json
{
  "answers": {
    "kategorie": {
      "choice": "billing",
      "probabilities": {
        "billing": 0.9980,
        "technical": 0.0012,
        "general": 0.0008
      },
      "prediction_set": ["billing"],
      "abstain": false,
      "route": "auto"
    },
    "dringlichkeit": {
      "score": 1.97,
      "abstain": false,
      "route": "auto"
    },
    "eskalation": {
      "noul": 0.391,
      "abstain": false,
      "route": "auto"
    }
  },
  "modelUsed": "multilingual"
}
```

| Field | Description |
|---|---|
| `route` | `"auto"` if the model is confident enough to act on; `"review"` if the result should be checked manually |
| `abstain` | `true` if the model refused to answer |
| `prediction_set` | Conformal set of plausible options at 90% confidence — single-element means unambiguous |
| `modelUsed` | Which Laya checkpoint handled the request |

**Errors**

| Status | Error code | Cause |
|---|---|---|
| `503` | `AI_SERVICE_UNAVAILABLE` | The ai-service did not respond |

```json
{
  "timestamp": "2026-12-03T10:00:00Z",
  "status": 503,
  "error": "AI_SERVICE_UNAVAILABLE",
  "message": "ai-service request failed"
}
```

## AI Service

The ai-service runs on port `8000` and can be called directly during development.

### GET /health

```json
{
  "status": "ok",
  "model_loaded": true,
  "version": "dev"
}
```

### POST /decide

Same request and response shape as the backend `POST /api/decide`, but uses snake_case for the response fields (`model_used` instead of `modelUsed`). The backend maps this automatically before returning to the frontend.

---

*This document was written with AI assistance.*
