# Contributing to Dawaza Backend

Thank you for contributing to the **Dawaza** multi-pharmacy marketplace backend!

## Tech Stack

- **Framework:** Spring Boot 4.2 + Spring Modulith
- **Language:** Java 25
- **Database:** PostgreSQL + Flyway + Spring Data JPA
- **Security:** Spring Security + OAuth2 Resource Server
- **Build Tool:** Maven Wrapper (`./mvnw`)
- **Testing:** JUnit 5 + Testcontainers (PostgreSQL) + Spring Modulith Test

## Local Setup

Start PostgreSQL via Docker Compose and run the application:

```bash
docker compose up -d
./mvnw spring-boot:run
```

## Before Opening a Pull Request

Run the full verification suite locally:

```bash
./mvnw test
./mvnw package -DskipTests
```

## Architectural Guidelines

- Organize domain capabilities as **Spring Modulith** modules under `in.mysteriouszero.dawaza_backend`.
- Keep cross-module communication explicit via module APIs or domain events rather than reaching into another module's internal packages or repositories.
- Manage all schema changes through versioned Flyway migrations under `src/main/resources/db/migration/`.
