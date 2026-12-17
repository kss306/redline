# Development Setup

## Prerequisites

| Tool | Version | Notes |
|---|---|---|
| Docker Desktop | latest | required for all services |
| Java | 25 | for running the backend locally |
| Node.js | 26+ | for running the frontend locally |
| Python | 3.15+ | for running the ai-service locally |

## Running with Docker

The fastest way to get everything running:

```bash
docker compose up --build
```

| Service | URL |
|---|---|
| Frontend | http://localhost |
| Backend API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| AI Service | http://localhost:8000 |

The first startup takes longer because Laya downloads the model weights from HuggingFace Hub (~421 MB). The model is cached in a Docker volume (`hf_cache`) and will not be re-downloaded on subsequent starts.

## Running services individually

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

Requires a running PostgreSQL instance. The backend expects the following environment variables or falls back to the defaults in `application.properties`:

```
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/redlinedb
SPRING_DATASOURCE_USERNAME=redline
SPRING_DATASOURCE_PASSWORD=redline
AI_SERVICE_BASE_URL=http://localhost:8000
```

To start only PostgreSQL via Docker:

```bash
docker compose up postgres -d
```

### AI Service

```bash
cd ai-service
pip install -r requirements.txt
uvicorn app.main:app --reload
```

The service starts at `http://localhost:8000`. On first run, Laya downloads the model weights. Set `HF_HUB_CACHE` to control the cache location.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

The dev server starts at `http://localhost:5173`. It proxies `/api/*` requests to `http://localhost:8080` via the Vite config.

## Running tests

### Backend

```bash
cd backend
./mvnw test
```

Runs unit tests, `@WebMvcTest` slices, `@DataJpaTest` repository tests, and ArchUnit architecture tests. All database tests use **Testcontainers** — a real PostgreSQL container is started automatically. Docker must be running.

## Environment variables

| Variable | Service | Default | Description |
|---|---|---|---|
| `APP_VERSION` | backend, ai-service | `dev` | Injected at build time from Git tag |
| `SPRING_DATASOURCE_URL` | backend | `jdbc:postgresql://postgres:5432/redlinedb` | PostgreSQL connection URL |
| `AI_SERVICE_BASE_URL` | backend | `http://ai-service:8000` | Base URL for the ai-service |
| `HF_HUB_CACHE` | ai-service | `/app/.cache/huggingface` | HuggingFace model cache directory |

---

*This document was written with AI assistance.*
