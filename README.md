# redline

Architecture POC for AI-driven session and load testing, built on Spring Boot, FastAPI, and [Laya](https://github.com/NandhaKishorM/laya).

## Stack

| Service | Technology | Port |
|---|---|---|
| `frontend` | React 19, Ant Design 6, TypeScript 6, Vite 8 | 80 / 443 |
| `backend` | Spring Boot 4.2, Java 25, PostgreSQL, Lombok | 8080 |
| `ai-service` | FastAPI, Pydantic v2, Laya 0.5.x | 8000 |
| `postgres` | PostgreSQL 19 | 5432 |

## Architecture

```mermaid
graph LR
    User(("User"))
    FE["Frontend\nReact 19 · Ant Design 6"]
    BE["Backend\nSpring Boot 4.2 · Java 25"]
    AI["AI Service\nFastAPI · Laya 0.5"]
    DB[("PostgreSQL 19")]

    User --> FE
    FE -- "/api/*" --> BE
    BE -- "REST" --> AI
    BE -- "JPA" --> DB
```

## Quick start

```bash
docker compose up --build
```

Frontend at `http://localhost`, Swagger UI at `http://localhost:8080/swagger-ui.html`.

## Technical notes

**Laya** is a non-autoregressive decision model. Given a text input and predefined answer options, it returns a calibrated probability distribution over those options in a single forward pass. No token generation involved.

The backend uses **ArchUnit** to enforce package-level dependency rules as tests. Controllers cannot depend on repositories, clients cannot depend on services. Violations fail `mvn test`.

The frontend separates fetch functions (`shared/api`), async state (custom hooks), and rendering (components). Ant Design 6 provides all UI components.

## Docs

- [Architecture](docs/architecture.md)
- [Development setup](docs/development.md)
- [API reference](docs/api.md)

## Roadmap

LangChain / LangGraph integration: Laya decision nodes as routing steps in LangGraph graphs, chaining structured decisions without an LLM call per step.

Session-based load testing with WebSocket status streaming and PostgreSQL persistence.
