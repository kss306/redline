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
