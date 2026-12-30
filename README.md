# Dawaza Backend — Multi-Pharmacy Marketplace API

REST backend for **Dawaza**, built with **Java 25**, **Spring Boot 4.2**, **Spring Modulith**, **Spring Data JPA**, **Flyway**, and **PostgreSQL**.

## Prerequisites

- Java 25 (JDK 25)
- Docker / Docker Compose (for local PostgreSQL and Testcontainers)

## Running Locally

```bash
# Start PostgreSQL (optional — spring-boot-docker-compose also manages compose.yaml automatically)
docker compose up -d

# Run the application
./mvnw spring-boot:run
```

## Development Commands

```bash
# Run tests (uses Testcontainers PostgreSQL)
./mvnw test

# Package the application JAR
./mvnw package -DskipTests
```
