# Architecture

## System overview

Three services communicate over HTTP within a Docker network. The frontend is served by nginx, which also proxies `/api/*` requests to the backend. The backend delegates inference requests to the ai-service and persists session data to PostgreSQL.

```mermaid
graph LR
    User(("User"))
    FE["Frontend\nReact 19 · Ant Design 6"]
    nginx["nginx\nReverse Proxy"]
    BE["Backend\nSpring Boot 4.2 · Java 25"]
    AI["AI Service\nFastAPI · Laya 0.5"]
    DB[("PostgreSQL 19")]

    User --> FE
    FE -- "HTTPS" --> nginx
    nginx -- "/api/*" --> BE
    BE -- "REST" --> AI
    BE -- "JPA" --> DB
```

## Request flow

A single decide request travels through every layer of the stack.

```mermaid
sequenceDiagram
    participant Browser
    participant Backend
    participant AIService
    participant Laya

    Browser->>Backend: POST /api/decide
    Backend->>AIService: POST /decide
    AIService->>Laya: router.predict(state, questions)
    Laya-->>AIService: { answers, routing }
    AIService-->>Backend: DecisionResponse
    Backend-->>Browser: { answers, modelUsed }
```

## Backend

The backend follows a strict layered architecture enforced by ArchUnit at test time.

```
de.redline.backend/
├── controller/     HTTP layer — request/response handling
├── service/        Business logic and orchestration
├── repository/     JPA repositories, organized by domain aggregate
│   ├── fleet/
│   ├── booking/
│   ├── customer/
│   ├── tenant/
│   ├── auth/
│   ├── config/
│   └── audit/
├── entity/         JPA entities, organized by domain aggregate
│   ├── fleet/      FleetVehicle, Make, Model, Category, Equipment, Damage, Inspection, Maintenance
│   ├── booking/    RentalBooking, Extra, Passenger, Accounting, ExtraService, Payment, Statement, Station, RatePlan
│   ├── customer/   Customer, LoyaltyTier
│   ├── tenant/     Tenant
│   ├── auth/       AppUser, Role, Permission, RolePermission, UserRoleAssignment
│   ├── config/     ConfigBundle, ConfigItem, AppConfigBundle, AppConfigItem
│   └── audit/      AuditLog
├── client/         External HTTP clients (ai-service)
├── dto/
│   ├── request/    Incoming DTOs from clients
│   ├── response/   Outgoing DTOs to clients
│   └── external/   DTOs for ai-service communication
├── mapper/         Entity <-> DTO conversion
├── exception/      Domain exceptions and GlobalExceptionHandler
└── config/         Spring beans, RestClient configuration
```

Layer dependency rules:

| Layer | May access |
|---|---|
| Controller | Service, DTO, Exception |
| Service | Repository, Client, Mapper, DTO, Entity, Exception |
| Repository | Entity |
| Client | DTO |
| Mapper | Entity, DTO |
| Entity, DTO, Exception, Config | None |

A Controller cannot import a Repository or Client directly. Any violation causes `mvn test` to fail.

## Frontend

The frontend uses a feature-based structure with a shared layer for cross-cutting concerns.

```
src/
├── features/
│   └── testbench/
│       ├── components/     Feature-local components
│       ├── hooks/          Feature-local hooks
│       └── TestbenchPage.tsx
├── shared/
│   ├── api/                Fetch functions — no React state
│   ├── components/         Shared components used across features
│   ├── hooks/              Shared hooks (e.g. useAiStatus)
│   └── types/              TypeScript interfaces for the API contract
├── App.tsx                 Router and layout
└── main.tsx                Entry point, BrowserRouter
```

Import rules: features may import from `shared/`, but not from other features. `shared/` has no knowledge of any feature.

---

*This document was written with AI assistance.*
