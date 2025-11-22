# Core Banking System

Simple, containerized core banking API for accounts, balances, and transactions — with PostgreSQL and RabbitMQ.

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?logo=springboot&logoColor=white)
![Gradle](https://img.shields.io/badge/Build-Gradle-02303A?logo=gradle&logoColor=white)
![Docker](https://img.shields.io/badge/Container-Docker-2496ED?logo=docker&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/DB-PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/Messaging-RabbitMQ-FF6600?logo=rabbitmq&logoColor=white)

---

## Table of Contents
- [About](#about)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Run with Docker Compose](#run-with-docker-compose)
- [API Docs](#api-docs)
- [RabbitMQ UI](#rabbitmq-ui)
- [Stop and Clean Up](#stop-and-clean-up)
- [Local Development](#local-development)
- [Notes](#notes)
- [Additional Technical Choices](#additional-technical-choices)
- [Throughput Estimate (Transactions per Second)](#throughput-estimate-transactions-per-second)
- [Horizontal Scaling Considerations](#horizontal-scaling-considerations)
- [AI Usage (Disclosure)](#ai-usage-disclosure)

---

## About
- This is a simple core banking system that manages current accounts, their balances, and transaction history.
- The service also publishes domain events to RabbitMQ for downstream processing.

## Features
- Create accounts for customers and initialize balances in multiple currencies.
- Post transactions (IN/OUT) against an account; balances are updated atomically and validated (e.g., insufficient funds).
- Retrieve accounts, balances, and transactions.

## Tech Stack
- Java 21
- Spring Boot 3 (Web, Validation, Actuator)
- MyBatis (data access)
- MapStruct (DTO mapping)
- Liquibase (database migrations)
- PostgreSQL (data store)
- RabbitMQ (messaging)
- Springdoc OpenAPI (Swagger UI)
- Gradle (build)
- Docker and Docker Compose (containerized runtime)

## Run with Docker Compose
Prerequisites:
- Docker Desktop (or Docker Engine) installed and running.
- Docker Compose v2 (bundled with recent Docker Desktop versions).

Steps:
1) From the project root, build and start all services:

```bash
docker compose up --build -d
```

What this does:
- Starts PostgreSQL (port 5432) and RabbitMQ + Management UI (ports 5672, 15672).
- Builds the app image using the Dockerfile and starts the Spring Boot app on port 8080.
- Applies database schema automatically via Liquibase at app startup.

2) Verify the app is running:
- Health is not exposed as an endpoint, but you can open Swagger UI below; if it loads, the app is up.

## API Docs
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

You can try endpoints directly in Swagger UI (Authorize is not required for this demo).

## RabbitMQ UI
- http://localhost:15672
- Default credentials: guest / guest

## Stop and Clean Up
- Stop containers (keep images and volumes):

```bash
docker compose down
```

- Stop and remove containers, networks, and named volumes used by this stack:

```bash
docker compose down -v
```

## Local Development
- You can also run tests locally without Docker:

```bash
./gradlew test
```

- To run the app locally, you would need PostgreSQL and RabbitMQ available and the application properties pointing to them. The recommended and simplest path for running is Docker Compose as shown above.

## Notes
- Ports used by this stack:
  - App: 8080
  - PostgreSQL: 5432
  - RabbitMQ: 5672 (AMQP), 15672 (management UI)
- If ports are already in use on your machine, stop the conflicting services or change the published ports in docker-compose.yml.
- Liquibase applies the database schema at startup; no manual SQL is required.

## Additional Technical Choices
- Swagger / OpenAPI for API Testing
  - Swagger UI is used to explore and test REST endpoints directly from the browser. It provides clear API documentation and lets you quickly verify request/response structures.
  - Open in your browser:
    - Swagger UI: http://localhost:8080/swagger-ui/index.html
    - OpenAPI JSON: http://localhost:8080/v3/api-docs

- Liquibase for Versioned Database Migrations
  - Liquibase manages SQL/database migrations in a version-controlled way. On application startup, pending changesets are applied automatically.
  - This project currently uses a single changelog file: `src/main/resources/liquibase/changelog-master.xml`. The structure can be easily expanded by including multiple, specific changelog files (e.g., per feature or table group) from the master changelog. This ensures consistent schema evolution across environments.

- MapStruct for Entity–DTO Conversion
  - MapStruct is used to simplify data transformation between entities and DTOs. Instead of writing manual boilerplate mapping code, MapStruct generates it at compile time, improving maintainability and reducing errors.
  - See mapper interfaces under `src/main/java/com/tuum/core_banking_system/mapper/` (e.g., `AccountMapperStruct`, `TransactionMapperStruct`).

- Centralized Exception Handling (@ControllerAdvice)
  - A global ControllerAdvice (`GlobalExceptionHandler`) is used to convert exceptions (including those thrown by Jakarta validation and domain errors) into a consistent `ApiError` structure returned from the API.
  - See:
    - GlobalExceptionHandler: `src/main/java/com/tuum/core_banking_system/exception/GlobalExceptionHandler.java`
    - ApiError model: `src/main/java/com/tuum/core_banking_system/exception/ApiError.java`

## Throughput Estimate (Transactions per Second)
- Estimate: ~300–500 TPS for POST /transactions on a typical modern dev laptop (8 cores, 16 GB RAM, SSD) running the full Docker Compose stack (App + PostgreSQL + RabbitMQ).
- Definition: One “transaction” = a single POST /transactions that validates input, updates balance in PostgreSQL within a DB transaction, stores the row, and publishes an event to RabbitMQ.
- Caveats: Results vary with hardware, Docker resource limits, DB configuration, and contention patterns.
- Quick check: docker compose up, create an account, then load-test POST /transactions for ~60–120s with k6/wrk/ab; stop ramp-up when errors appear or latency spikes.

## Horizontal Scaling Considerations
- Keep instances stateless; externalize state to PostgreSQL and RabbitMQ (use Redis only if you add shared caching/coordination).
- Ensure idempotency for POST /transactions and for RabbitMQ consumers to tolerate retries and at-least-once delivery.
- Protect data integrity: short DB transactions, proper indexes, row-level locking/optimistic concurrency; size connection pools per replica.
- Messaging scale-out: add consumers, tune prefetch; avoid strict global ordering; consider the Outbox pattern for reliable publish.
- Shared cache (if used): prefer Redis over in-memory caches; define TTLs and invalidation to prevent stale data.
- Load balancing and health: run multiple replicas behind a LB; use readiness/liveness; avoid sticky sessions.
- Config and secrets: externalize via env/config server; manage secrets centrally.
- Observability: centralized logs, metrics, and tracing that work across replicas.
- Safe deploys and schema changes: rolling/blue-green and backward-compatible Liquibase migrations.

## AI Usage (Disclosure)
- AI assistance was used to create and iterate on this project end-to-end.
- Scope includes: application code, Liquibase migration scripts, configuration, tests, Docker/Docker Compose setup, and this README.
- Human review/integration was performed, but authoring and edits were primarily driven by AI.

---

<sub><a href="#core-banking-system">Back to top ↑</a></sub>
