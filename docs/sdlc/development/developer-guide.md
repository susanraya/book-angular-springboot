# Developer Guide

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start status -->
_Up to date._
<!-- sdlc:auto:end status -->

<!-- sdlc:auto:start source -->
Generated from commit `b37dcb9` · model `claude-sonnet-5`
<!-- sdlc:auto:end source -->

<!-- sdlc:auto:start overview -->
book-angular-springboot is a generated personal-bookshelf app with two independently buildable pieces in one repo: an Angular 22 frontend (built with Vite via the Analog plugin) that implements all approved screens against seeded sample data, and a Spring Boot 4.1 (Java 21) backend that currently only exposes a health check and has no approved architecture yet. The intended data store is PostgreSQL 16, with the backend falling back to an in-memory H2 database when no DATABASE_URL is set. The frontend's typed API client (frontend/src/api/) is generated from the backend's OpenAPI document via a Maven test runner (OpenApiExport).
<!-- sdlc:auto:end overview -->

<!-- sdlc:auto:start prerequisites -->
- Node.js (for npm, Vite, Angular 22 tooling)
- Java 21
- Maven wrapper (bundled as backend/mvnw, no separate Maven install required)
- Docker and Docker Compose (for the PostgreSQL 16 service in docker-compose.yml)
- PostgreSQL 16 (via the provided docker-compose db service, or a local instance)
<!-- sdlc:auto:end prerequisites -->

<!-- sdlc:auto:start setup -->
1. Clone the repository
2. Copy .env.example to .env and fill in any required values
3. Start the database: docker compose up -d db
4. cd frontend && npm install
5. cd backend && sh mvnw -q dependency:go-offline (optional, pre-fetches dependencies)
6. Run the backend: cd backend && sh mvnw spring-boot:run
7. In another terminal, run the frontend: cd frontend && npm run dev
<!-- sdlc:auto:end setup -->

<!-- sdlc:auto:start run -->
| Name | Command | Description |
|---|---|---|
| frontend dev | `npm run dev` | Starts the Vite dev server for the Angular (Analog) frontend |
| frontend build | `npm run build` | Ahead-of-time compiles the Angular app and bundles it for production (minified with terser) |
| frontend preview | `npm run preview` | Serves the production build locally |
| frontend typecheck | `npm run typecheck` | Runs the Angular compiler (ngc) over the app and templates with no emit |
| generate API client | `npm run gen:api` | Runs the backend's OpenApiExport test to produce openapi.json, then regenerates frontend/src/api/schema.ts with openapi-typescript |
| backend run | `sh mvnw spring-boot:run` | Starts the Spring Boot backend (run from backend/) |
| backend format | `sh mvnw spotless:apply` | Applies Google Java Format and removes unused imports (run from backend/) |
<!-- sdlc:auto:end run -->

<!-- sdlc:auto:start structure -->
| Path | Purpose |
|---|---|
| `frontend` | Angular 22 app (Vite/Analog): approved screens, UI library, generated API client |
| `frontend/src` | Application source: lib utilities (api.ts, ui.ts, icons.ts, screen-base.ts, navigate.ts), api/ client and schema, main.ts bootstrap, index.css brand tokens |
| `frontend/e2e` | Playwright end-to-end specs and support helpers (e.g. admin.ts) |
| `backend` | Spring Boot (Java 21, Maven) service; currently only a health endpoint and stub infrastructure |
| `backend/src` | Main and test Java sources: Application entry point, HealthController, DatabaseUrlEnvironmentPostProcessor, WebConfig, Stubs, and their tests |
| `backend/docker` | HealthCheck.java, compiled into the Docker image for the container healthcheck (no curl/wget available in the runtime image) |
| `backend/.mvn` | Maven wrapper configuration (maven-wrapper.properties) |
| `.devcontainer` | Dev container configuration for a consistent local/editor environment |
<!-- sdlc:auto:end structure -->

<!-- sdlc:auto:start conventions -->
- Frontend: one Angular component per approved screen; shared helpers live under frontend/src/lib/ (ui.ts, icons.ts, screen-base.ts, navigate.ts)
- All frontend API calls go through the generated client in frontend/src/api/client.ts, never raw fetch; the client is regenerated from the backend's OpenAPI doc via npm run gen:api
- Frontend component tests sit beside the component they cover (x.component.ts / x.component.spec.ts) and run under Vitest with jsdom
- Frontend uses zoneless change detection (provideZonelessChangeDetection) and Angular's router configured in app.component.ts
- Backend formatting and style are enforced by Spotless (Google Java Format) and Checkstyle (backend/checkstyle.xml), both run as Maven goals
- Backend JPA uses globally quoted identifiers and halts on DDL errors (hibernate.hbm2ddl.halt_on_error) rather than silently logging schema problems
- Backend falls back to an in-memory H2 database when no DATABASE_URL is present, so it can run end-to-end with no external database
<!-- sdlc:auto:end conventions -->

<!-- sdlc:auto:start testing -->
| Name | Command | Description |
|---|---|---|
| frontend unit tests | `npm run test` | Runs Vitest component tests (TestBed) under jsdom, with JUnit and coverage (v8, json-summary) reports |
| frontend e2e | `npm run test:e2e` | Runs Playwright specs from frontend/e2e; builds/serves the Angular app and boots the Spring Boot backend locally unless E2E_BASE_URL is set |
| install e2e browser | `npm run test:e2e:install` | Installs the Chromium browser Playwright needs |
| frontend lint | `npm run lint` | Runs ESLint over the whole frontend app (CI gate) |
| backend tests | `sh mvnw test` | Runs backend unit/integration tests (JUnit, including *IT classes) with JaCoCo coverage |
| backend style checks | `sh mvnw checkstyle:check spotless:check` | Verifies backend code against Checkstyle rules and Spotless formatting |
<!-- sdlc:auto:end testing -->

<!-- sdlc:auto:start troubleshooting -->
| Problem | Solution |
|---|---|
| Backend fails to start or connect to a database | Ensure docker compose up -d db is running and DATABASE_URL (if set) points to it; with no DATABASE_URL the backend falls back to an in-memory H2 database automatically |
| npm run gen:api fails or produces an empty schema | Make sure the backend builds cleanly first (it runs sh mvnw test -Dtest=OpenApiExport from backend/); check backend/pom.xml dependencies (springdoc-openapi) are resolvable |
| Docker image's HEALTHCHECK command fails | The runtime image has no curl/wget/python; it uses the compiled backend/docker/HealthCheck.java via the aisdlc-health script -- don't replace it with a shell tool that isn't installed |
| Playwright e2e tests time out waiting for services | The webServer config builds the backend (mvn package) and frontend (npm run build) on first run, which can take minutes in a cold environment; increase patience or run npm run build manually first |
| Port 5432 already in use when starting docker compose | Stop any local PostgreSQL instance or change the host port mapping in docker-compose.yml |
<!-- sdlc:auto:end troubleshooting -->
