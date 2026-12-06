# ClaimPilot

An insurance claims platform built with Java and Spring Boot. It models how customers hold auto, health and home policies, file claims against them, and how adjusters approve or reject those claims.

> **Work in progress.** So far: the full database schema, and the customer and policy layers.

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 21+ |
| Framework | Spring Boot 4.2 (Spring Web MVC, Spring Data JPA, Validation, Actuator) |
| Persistence | Hibernate 7, PostgreSQL 17 |
| Schema migrations | Flyway |
| Build | Maven, via the Maven Wrapper |
| Local infrastructure | Docker Compose (PostgreSQL, pgAdmin) |

## What's built

- Project setup with PostgreSQL in Docker and an Actuator health check
- Flyway migrations for all five tables, with business rules enforced as database constraints
- `Customer` entity, repository and service (registration rejects duplicate emails)
- `Policy` entity with `PolicyType` and `PolicyStatus` enums and a many-to-one link to `Customer`

## Data model

```mermaid
erDiagram
  CUSTOMER ||--o{ POLICY : holds
  POLICY ||--o{ CLAIM : "filed against"
  CLAIM ||--o{ CLAIM_DOCUMENT : has
  CLAIM ||--o{ CLAIM_STATUS_HISTORY : tracks
  CUSTOMER {
    uuid id PK
    string first_name
    string last_name
    string email UK
    string phone
    date date_of_birth
  }
  POLICY {
    uuid id PK
    uuid customer_id FK
    string policy_number UK
    string type
    decimal coverage_limit
    decimal deductible
    date start_date
    date end_date
    string status
  }
  CLAIM {
    uuid id PK
    uuid policy_id FK
    string claim_number UK
    date incident_date
    string description
    decimal claimed_amount
    decimal approved_amount
    string status
    string rejection_reason
  }
  CLAIM_DOCUMENT {
    uuid id PK
    uuid claim_id FK
    string file_name
    string document_type
    string content_type
    long size_bytes
  }
  CLAIM_STATUS_HISTORY {
    uuid id PK
    uuid claim_id FK
    string from_status
    string to_status
    string note
  }
```

### Rules the database enforces

- Customer emails, policy numbers and claim numbers are unique.
- A policy must belong to an existing customer, must end after it starts, and must have a deductible below its coverage limit.
- Policy types and statuses, claim statuses and document types are limited to fixed lists.
- An approved amount must be positive and can't exceed the claimed amount; approved and paid claims must have one.
- A rejected claim must have a reason.
- Deleting a claim removes its documents and history; deleting a customer who still has policies is blocked.

## Getting started

### Prerequisites

- JDK 21 or newer
- Docker Desktop
- Git

### Run it

```bash
git clone https://github.com/rsirigadde23/claimPilot.git
cd claimPilot
docker compose up -d
./mvnw spring-boot:run
```

On Windows PowerShell, use `.\mvnw.cmd spring-boot:run` for the last command.

`docker compose up -d` starts PostgreSQL and pgAdmin. On the first start of the app, Flyway creates all the tables.

### Useful URLs

| URL | What it is |
|---|---|
| http://localhost:8080/actuator/health | Health check, including the database connection |
| http://localhost:5050 | pgAdmin, for browsing the database |

To connect pgAdmin, log in with `admin@example.com` / `admin`, then register a server with host `postgres`, port `5432`, and username and password `claimpilot`.

### Query the database from a terminal

```bash
docker exec -it claimpilot-db psql -U claimpilot -d claimpilot
```

### Reset the local database

This deletes all local data; Flyway rebuilds the tables on the next start.

```bash
docker compose down -v
docker compose up -d
```

## Project structure

```
src/main/java/com/claimpilot
├── ClaimpilotApplication.java
├── customer/        Customer entity, repository and service
└── policy/          Policy entity, enums and repository
src/main/resources
├── application.yaml
└── db/migration/    Flyway migrations V1 to V5
docker-compose.yml   PostgreSQL and pgAdmin for local development
```

## Design decisions

- **Package by feature.** Each feature keeps its entity, repository and service together.
- **Flyway owns the schema.** Hibernate runs with `ddl-auto: validate`, so an entity that doesn't match its table stops the app at startup. Applied migrations are never edited.
- **UUID primary keys**, plus readable, unique business numbers backed by database sequences.
- **Money as `NUMERIC(12,2)` and `BigDecimal`**, never floating point.
- **Enums stored as strings** with `@Enumerated(EnumType.STRING)`, matching the database's check constraints.
- **Lazy `@ManyToOne` relationships**, mapped in one direction only.
- **No setters on entities.** A new policy always starts as `ACTIVE`; later changes go through methods named after business actions.
- **Constructor injection** for every dependency.
- **`open-in-view` disabled**, so all data access stays inside the service layer.

## Author

Rushika Sirigadde · [GitHub](https://github.com/rsirigadde23)
## Author

Rushika Sirigadde · [GitHub](https://github.com/rsirigadde23)
