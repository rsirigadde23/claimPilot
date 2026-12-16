# ClaimPilot

An insurance claims platform built with Java and Spring Boot. It models how customers hold auto, health and home policies, file claims against them, and how adjusters review, approve, reject and pay those claims.

> **Work in progress.** So far: the full database schema, the domain model for customers, policies and claims (including the claim workflow and its audit history), the Customer REST API, and unit tests.

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 21+ |
| Framework | Spring Boot 4.2 (Spring Web MVC, Spring Data JPA, Bean Validation, Actuator) |
| Persistence | Hibernate 7, PostgreSQL 17 |
| Schema migrations | Flyway |
| API | REST with DTOs as Java records, MapStruct for mapping, springdoc-openapi (Swagger UI) |
| Testing | JUnit 6, AssertJ, Mockito |
| Build | Maven, via the Maven Wrapper |
| Local infrastructure | Docker Compose (PostgreSQL, pgAdmin) |

## What's built

- **Project setup:** PostgreSQL in Docker, an Actuator health check, and Flyway migrations for all five tables, with business rules enforced as database constraints.
- **Customers:** entity, repository and service. Emails are normalized (trimmed and lowercased) and must be unique.
- **Customer REST API:** create and fetch customers, with request validation and entity-to-DTO mapping, so entities never leave the service layer.
- **Policies:** entity with `PolicyType` and `PolicyStatus` enums and a many-to-one link to its customer. A new policy always starts as `ACTIVE`.
- **Claims:** entity with a status workflow enforced inside the entity itself, and a full audit trail: every status change is recorded in `claim_status_history`.
- **Query performance:** a fetch-join query that loads claims with their policies in one SQL statement, avoiding the N+1 query problem.
- **Tests:** unit tests for the claim workflow (including a full state-transition matrix) and Mockito tests for the customer service.

## Customer API

| Method | Endpoint | Result |
|---|---|---|
| `POST` | `/api/customers` | **201 Created** with a `Location` header and the new customer; **400** if the request is invalid |
| `GET` | `/api/customers/{id}` | **200** with the customer; **404** if no customer has that id |

Example request body:

```json
{
  "firstName": "Abc",
  "lastName": "xyz",
  "email": "Abc@Example.COM",
  "phone": "425-555-0100",
  "dateOfBirth": "2000-05-01"
}
```

The response stores the email as `asha@example.com`. Validation rules: all fields are required, the email must be a valid address, the phone number is at most 20 characters, and the date of birth must be in the past.

Try every endpoint interactively in Swagger UI at http://localhost:8080/swagger-ui.html.

## Claim workflow

A claim's status can only change through its business methods. Each method checks the current status first, and every change is written to the claim's history.

```mermaid
stateDiagram-v2
  [*] --> SUBMITTED
  SUBMITTED --> UNDER_REVIEW: startReview()
  UNDER_REVIEW --> APPROVED: approve(amount)
  UNDER_REVIEW --> REJECTED: reject(reason)
  APPROVED --> PAID: markPaid()
  REJECTED --> [*]
  PAID --> [*]
```

- An action in the wrong state (for example, paying a rejected claim) throws `IllegalStateException` and leaves the claim unchanged.
- Invalid input in the right state (approving more than the claimed amount, or rejecting without a reason) throws `IllegalArgumentException`.
- `REJECTED` and `PAID` are final states.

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

## Testing

| Test class | Type | What it covers |
|---|---|---|
| `ClaimTest` | Unit (JUnit, AssertJ) | Claim rules, plus a parameterized state-transition matrix: every status against every action, 4 allowed moves and 16 forbidden ones |
| `CustomerServiceTest` | Unit (JUnit, Mockito) | Registration and lookup logic, with the repository mocked so no database is needed |
| `ClaimpilotApplicationTests` | Integration | The whole application starts and connects to PostgreSQL |

Run all tests (Docker must be running, because the integration test needs the database):

```bash
./mvnw test
```

Run one test class, which needs no database for the unit tests:

```bash
./mvnw test -Dtest=ClaimTest
```

On Windows PowerShell, use `.\mvnw.cmd` instead of `./mvnw`.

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
| http://localhost:8080/swagger-ui.html | Swagger UI: interactive API documentation |
| http://localhost:8080/v3/api-docs | The OpenAPI specification as JSON |
| http://localhost:8080/actuator/health | Health check, including the database connection |
| http://localhost:5050 | pgAdmin, for browsing the database |

To connect pgAdmin, log in with `admin@example.com` / `admin`, then register a server with host `postgres`, port `5432`, and username and password `claimpilot`. These are local development credentials only.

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
├── customer/        Customer entity, repository, service, REST controller, DTOs and mapper
├── policy/          Policy entity, enums and repository
└── claim/           Claim entity with its workflow, status history and repository
src/main/resources
├── application.yaml
└── db/migration/    Flyway migrations V1 to V5
src/test/java/com/claimpilot
├── claim/           ClaimTest: claim rules and the state-transition matrix
└── customer/        CustomerServiceTest: service logic with Mockito
experimental/        Notes from learning experiments (dependency injection, N+1 queries)
docker-compose.yml   PostgreSQL and pgAdmin for local development
```

## Design decisions

- **Package by feature.** Each feature keeps its entity, repository, service and API classes together.
- **Flyway owns the schema.** Hibernate runs with `ddl-auto: validate`, so an entity that doesn't match its table stops the app at startup. Applied migrations are never edited.
- **UUID primary keys**, plus readable, unique business numbers backed by database sequences.
- **Money as `NUMERIC(12,2)` and `BigDecimal`**, never floating point.
- **Enums stored as strings** with `@Enumerated(EnumType.STRING)`, matching the database's check constraints.
- **Lazy `@ManyToOne` relationships**; the claim owns its status history as a one-to-many aggregate.
- **No setters on entities.** Initial states are set in the constructor (a new claim is always `SUBMITTED`), and changes go through methods named after business actions, which check the rules first.
- **DTOs at the API boundary.** Requests and responses are Java records, validated with Bean Validation and mapped with MapStruct; entities never leave the service layer.
- **Validation in three layers:** request format with Bean Validation, business rules in the service, and database constraints as the final safety net.
- **Constructor injection** for every dependency, which also makes services easy to unit test with mocks.
- **`open-in-view` disabled**, so all data access stays inside the service layer.
- **Tests from a test matrix.** Business rules are listed as a matrix first, then implemented at the cheapest level: plain JUnit for entity rules, Mockito for service logic.

## Author

Rushika Sirigadde · [GitHub](https://github.com/rsirigadde23)