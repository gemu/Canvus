# ResellHub

Automates the flow from photo upload to multi-platform resale listing: AI-assisted attribute
detection, SEO title/description generation, a rough price suggestion, cross-platform listing
(eBay live; Vestiaire Collective prepared; Vinted/Depop/Kleinanzeigen stubbed), and automatic
delisting everywhere else once an item sells.

See [`spec/CLAUDE.md`](spec/Claude.md) and [`spec/MVP-SPEC.md`](spec/MVP-SPEC.md) for the full
product spec.

## Stack

- **Backend**: Spring Boot (Java 25, Gradle) — `backend/`
- **Frontend**: Vue 3 + TypeScript (Vite) — `frontend/`
- **Database**: PostgreSQL (Flyway migrations)
- **Object storage**: S3-compatible (MinIO for local dev)
- **Messaging**: ActiveMQ (JMS) for async jobs, Redis for job-status tracking
- **AI**: Anthropic API (Claude Vision + text)

## Local development

1. Copy the env template and fill in what you have (empty AI/eBay keys run in mock/graceful-failure mode):
   ```bash
   cp .env.example .env
   ```
2. Start the full stack:
   ```bash
   docker compose up --build
   ```
   - Frontend: http://localhost:5173
   - Backend API: http://localhost:8080/api
   - MinIO console: http://localhost:9001
3. Backend tests: `cd backend && ./gradlew test`
4. Frontend tests: `cd frontend && npm run test`

## Mock mode

Without `ANTHROPIC_API_KEY`, the AI layer returns deterministic canned attributes/title/
description/price suggestions so the full pipeline (upload → draft → listing → dashboard) is
demonstrable end-to-end. Without eBay credentials, the eBay adapter fails a listing attempt
with a clear, surfaced error instead of crashing.
