# Dawaza Backend — Multi-Pharmacy Marketplace API

Standalone REST backend for **Dawaza**, built with **Java 25**, **Spring Boot 4.2.1**, **Spring Modulith 2.2.0**, **Spring Data JPA**, **Flyway**, **Spring Security (OAuth2 Resource Server)**, and **PostgreSQL**.

## Prerequisites

- **Java 25 LTS** (JDK 25)
- **Docker** / **Docker Compose** (for local PostgreSQL and Testcontainers integration tests)

## Local Setup

1. Copy the example environment file and export variables before running Spring Boot (Spring Boot does not load `.env` files automatically; Docker Compose reads `.env` automatically):

   ```bash
   cp .env.example .env
   set -a && source .env && set +a
   ```

2. Start PostgreSQL:

   ```bash
   docker compose up -d
   ```

3. Run the backend (uses the `local` profile by default):

   ```bash
   ./mvnw spring-boot:run
   ```

## Environment Variables

| Variable               | Default                                         | Description                                      |
| ---------------------- | ----------------------------------------------- | ------------------------------------------------ |
| `SPRING_PROFILES_ACTIVE` | `local` (default profile)                     | Active Spring profile (`local`, `test`, etc.)    |
| `SERVER_PORT`          | `8080`                                          | HTTP server port                                 |
| `DB_URL`               | `jdbc:postgresql://localhost:5432/dawaza`       | PostgreSQL JDBC URL                              |
| `DB_USERNAME`          | `dawaza`                                        | PostgreSQL username                              |
| `DB_PASSWORD`          | _(empty in base, `dawaza` in `local`)_          | PostgreSQL password                              |
| `JWT_JWK_SET_URI`      | `http://localhost:8081/.well-known/jwks.json` (in `local`) | JWKS endpoint for JWT signature validation |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI` | _(unset)_ | OIDC issuer URI for production JWT validation |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173`                         | Comma-separated allowed origins (never `*`)      |

## Running Tests

```bash
# Run all unit, architecture, web, and Testcontainers integration tests
./mvnw test -B

# Package the application JAR
./mvnw package -DskipTests -B
```

Integration tests (`DawazaBackendApplicationTests`, `DatabaseMigrationTests`) use **Testcontainers** (`postgres:17-alpine`) and do not depend on a local PostgreSQL instance.

On pull requests, GitHub Actions CI (`Test & Build`) detects changed files to avoid unnecessary work:
- **Docs/metadata-only changes**: skips Maven setup, tests, and packaging.
- **Module/test-only changes**: runs `ModularityTests` plus tests for the affected module(s) (skipping packaging if only tests changed).
- **Build/core/platform/migration changes & `main` pushes**: runs the full test suite and packages the JAR.

## Database Migration Conventions

- Schema management is handled exclusively by **Flyway** (`spring.jpa.hibernate.ddl-auto=validate`).
- Place versioned SQL migrations in `src/main/resources/db/migration/` using `V<version>__<description>.sql` (e.g., `V1__init.sql`).
- Never modify an already-applied migration; add a new versioned migration instead.

## Module Architecture

The application is structured as a **Spring Modulith** modular monolith under `in.mysteriouszero.dawaza_backend`:

- Domain modules: `identity`, `pharmacy`, `storefront`, `catalog`, `order`, `payment`, `notification`, `audit`
- Open infrastructure module: `platform` (security, CORS, health, RFC 9457 error handling)

### Dependency Rules

- Each domain module exposes its public contract in `<module>.api` (`@NamedInterface("api")`) and encapsulates implementation in `<module>.internal`.
- Modules must not access another module's `internal` package or create circular dependencies.
- Architectural boundaries are enforced by `ModularityTests` (`ApplicationModules.of(...).verify()`).

## API Conventions

- All REST endpoints are versioned under `/api/v1`.
- Error responses follow **RFC 9457 Problem Details** (`application/problem+json`) via `GlobalExceptionHandler`.
- Health & readiness endpoints:
  - `GET /api/v1/health` (public)
  - `GET /actuator/health`, `GET /actuator/health/liveness`, `GET /actuator/health/readiness`, `GET /actuator/info` (public)
- All other `/api/v1/**` endpoints require authentication (HTTP-only `SameSite=Lax` cookie + `X-XSRF-TOKEN` CSRF header for browser sessions, or `Authorization: Bearer <jwt>` for mobile clients).
- Canonical RBAC roles: `CUSTOMER`, `PHARMACY_OWNER`, `PHARMACIST`, `PLATFORM_ADMIN`.
