# ResolveAI

### AI-Powered IT Service Desk & Workflow Automation Platform

![Status](https://img.shields.io/badge/Status-In%20Development-orange)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-Backend-green)
![Next.js](https://img.shields.io/badge/Next.js-Planned-black)
![Python](https://img.shields.io/badge/Python-AI%20Service%20Planned-blue)
![Tests](https://img.shields.io/badge/Tests-137%20Passing-brightgreen)
![License](https://img.shields.io/badge/License-MIT-green)

## Overview

ResolveAI is an AI-powered, multi-tenant IT service desk and workflow automation platform designed to streamline IT support operations, automate repetitive tasks and improve incident resolution through artificial intelligence.

The project combines enterprise software engineering, generative AI and cloud-native technologies. The current implementation provides the backend and tenant management foundation; AI and other product capabilities are planned.

## Project Objectives

- Reduce manual IT support workloads.
- Automate ticket classification and assignment.
- Provide intelligent, document-grounded AI assistance.
- Improve incident resolution efficiency.
- Support secure multi-tenant organisations.
- Build a scalable cloud-native SaaS platform.

## Features

- [x] Core organisation management REST APIs
- [ ] User authentication and role-based access control
- [ ] Tenant isolation and access enforcement
- [ ] IT support ticket management
- [ ] AI-powered support assistant
- [ ] Intelligent ticket classification
- [ ] RAG-based knowledge base
- [ ] Automated workflow management
- [ ] SLA tracking and notifications
- [ ] Real-time analytics dashboard
- [ ] Subscription and billing management
- [ ] Audit logging and monitoring

## Technology Stack

| Layer | Technology | Status |
|---|---|---|
| Backend | Java 21, Spring Boot | Implemented foundation |
| Database | PostgreSQL 17, Spring Data JPA, Hibernate, Flyway | Implemented |
| Backend testing | JUnit, Mockito, Testcontainers | Implemented |
| Containerisation | Docker, Docker Compose | Database implemented |
| Frontend | Next.js, TypeScript, Tailwind CSS | Planned |
| AI Service | Python, FastAPI | Planned |
| AI Framework | LangChain, LangGraph | Planned |
| Vector Database | pgvector | Planned |
| Messaging | Apache Kafka | Planned |
| Caching | Redis | Planned |
| Security | Spring Security, JWT | Planned |
| File Storage | AWS S3 | Planned |
| Payment | Stripe | Planned |
| Cloud | AWS | Planned |
| Infrastructure | Terraform | Planned |
| CI/CD | GitHub Actions | Planned |
| AI testing | Pytest | Planned |
| API Documentation | OpenAPI, Swagger | Planned |

## Proposed System Architecture

The initial MVP will use a modular Spring Boot backend and a separate Python AI service.

```mermaid
flowchart TD
    U[Users] --> F[Next.js Frontend]
    F --> B[Spring Boot Backend]
    B --> P[(PostgreSQL)]
    B --> A[Python AI Service]
    A --> L[LLM Provider]
```

The frontend, AI service and security integration are planned. The long-term architecture will extend this foundation with Kafka, Redis, pgvector, AWS S3 and background workflows.

## Project Structure

```text
resolve-ai/
├── frontend/
├── backend/
├── ai-service/
├── infrastructure/
│   └── docker/
├── docs/
├── .github/
├── .gitignore
├── LICENSE
└── README.md
```

The structure includes directories intended for future modules.

## Development Roadmap

- [x] Phase 1: Project Foundation
- [x] Phase 2: Backend Foundation and Exception Handling
- [x] Phase 3: Database Infrastructure
- [x] Phase 4: Tenant Management Implementation
- [ ] Phase 5: Authentication and Authorisation
- [ ] Phase 6: User and Role Management
- [ ] Phase 7: IT Support Ticket Management
- [ ] Phase 8: AI Service Integration
- [ ] Phase 9: Frontend Development
- [ ] Phase 10: Testing, CI/CD and Deployment

### Post-MVP Enhancements

- RAG-based knowledge base and vector search
- Kafka event-driven architecture and Redis caching
- Automated workflow engine
- SLA tracking and notifications
- Advanced analytics and observability
- Stripe subscription and billing
- Terraform infrastructure provisioning

## Engineering Principles

- Separation of concerns and layered architecture
- SOLID principles and domain-driven design
- Secure API development
- Automated testing and database integrity
- Continuous integration and delivery
- Responsible AI development
- Event-driven architecture for future enhancements

## Database Infrastructure

PostgreSQL 17 is configured through Docker Compose. Spring Boot uses Flyway-managed migrations, and integration tests run against isolated PostgreSQL instances using Testcontainers.

### Implemented Components

- PostgreSQL 17 and Docker Compose
- Spring Data JPA and Hibernate ORM
- Flyway
- Testcontainers and JUnit 5

### Local Database Setup

Ensure Docker Desktop is installed and running. From the repository root:

```powershell
cd infrastructure/docker
Copy-Item .env.example .env
```

Set a local value for `POSTGRES_PASSWORD` in `.env`. Use the same value for `DB_PASSWORD` when running the backend. The template contains placeholders, not real credentials. Docker Compose reads `.env` automatically.

```powershell
docker compose up -d
docker compose ps
```

### Database Connection

| Property | Value |
|---|---|
| Host | 127.0.0.1 |
| Host Port | 5434 |
| Container Port | 5432 |
| Database | resolveai_db |
| Username | resolveai_user |
| Password | Configured through environment variables |

### Spring Boot Profiles

- `local` (`application-local.yaml`): Uses the local PostgreSQL connection on port 5434 by default. `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` can override the defaults.
- `prod` (`application-prod.yaml`): Requires database connection values from the production environment.

The Docker Compose `.env` file is not automatically loaded by Spring Boot. Configure Spring variables in the backend shell or IDE run configuration.

From the repository root, run:

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE = "local"
$env:DB_URL = "jdbc:postgresql://127.0.0.1:5434/resolveai_db"
$env:DB_USERNAME = "resolveai_user"
$env:DB_PASSWORD = "<same local password set for POSTGRES_PASSWORD>"
.\mvnw.cmd spring-boot:run
```

Replace the password placeholder with your local password. No production credentials are included in the repository. The production profile is not evidence of a production deployment.

### Database Migrations

Flyway applies and validates versioned SQL migrations from `backend/src/main/resources/db/migration/`.

`V1__create_tenants_table.sql` creates the `tenants` table:

| Column | Definition |
|---|---|
| id | UUID primary key, generated by default |
| name | Required, maximum 150 characters |
| slug | Required, unique, maximum 100 characters |
| status | Required, defaults to ACTIVE; ACTIVE, INACTIVE or SUSPENDED |
| created_at | Required time-zone-aware timestamp, defaults to current time |
| updated_at | Required time-zone-aware timestamp, defaults to current time |

Hibernate uses `ddl-auto: validate` to validate entity mappings against the schema without creating or updating tables. Flyway migration validation is enabled.

## Tenant Management

Each tenant represents an organisation with a unique identifier, name, slug and operational status.

### Implemented Features

- Tenant creation and retrieval by UUID
- Tenant listing with pagination and status filtering
- Allowed-field sorting and deterministic secondary sorting by ID
- Tenant details and status updates
- Unique slug validation and concurrent duplicate request handling
- Transaction management
- Standardised API responses and centralised exception handling

### Tenant Status

| Status | Intended business meaning |
|---|---|
| ACTIVE | Organisation is operational |
| INACTIVE | Organisation is disabled |
| SUSPENDED | Organisation is temporarily restricted |

Status is currently persisted in the database. Access restrictions will be enforced during authentication and authorisation implementation.

### REST API Endpoints

Local base URL: `http://localhost:8080` (assuming the default Spring Boot port).

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/tenants` | Create a tenant |
| GET | `/api/v1/tenants` | Retrieve all tenants |
| GET | `/api/v1/tenants/{id}` | Retrieve a tenant by ID |
| PUT | `/api/v1/tenants/{id}` | Update tenant details |
| PATCH | `/api/v1/tenants/{id}/status` | Update tenant status |

### Pagination and Filtering

| Parameter | Default | Description |
|---|---|---|
| page | 0 | Zero-based page number |
| size | 20 | Page size, between 1 and 100 |
| status | Optional | Filter by tenant status |
| sortBy | createdAt | Sorting field |
| sortDirection | desc | asc or desc |

Supported sorting fields: `id`, `name`, `slug`, `status`, `createdAt`, `updatedAt`.

A secondary ascending sort by ID ensures deterministic ordering for an unchanged dataset when sorting by another field.

### Example API Requests

The following cURL commands can be imported into Postman or run in a Bash-compatible shell. For Windows PowerShell, use `curl.exe` and appropriate PowerShell line continuation syntax.

**Create Tenant** — expected `201 Created`

```bash
curl --location 'http://localhost:8080/api/v1/tenants' \
  --header 'Content-Type: application/json' \
  --data '{"name":"ABC Technologies","slug":"abc-technologies"}'
```

**Get All Tenants** — expected `200 OK`

```bash
curl --location 'http://localhost:8080/api/v1/tenants'
```

**Get All Tenants with Filters** — expected `200 OK`

```bash
curl --location 'http://localhost:8080/api/v1/tenants?page=0&size=10&status=ACTIVE&sortBy=name&sortDirection=asc'
```

**Get Tenant by ID** — expected `200 OK`

```bash
curl --location 'http://localhost:8080/api/v1/tenants/{id}'
```

**Update Tenant** — expected `200 OK`

```bash
curl --location --request PUT 'http://localhost:8080/api/v1/tenants/{id}' \
  --header 'Content-Type: application/json' \
  --data '{"name":"ABC Digital Solutions","slug":"abc-digital-solutions"}'
```

**Update Tenant Status** — expected `200 OK`

```bash
curl --location --request PATCH 'http://localhost:8080/api/v1/tenants/{id}/status' \
  --header 'Content-Type: application/json' \
  --data '{"status":"SUSPENDED"}'
```

Replace `{id}` with an existing tenant UUID returned by the create endpoint. Use a unique slug when creating or updating a tenant.

### Backend Architecture

```mermaid
flowchart TD
    C[REST Client] --> TC[Tenant Controller]
    TC --> PU[Pagination Utility]
    TC --> TS[Tenant Service]
    TS --> TM[Tenant Mapper]
    TS --> TR[Tenant Repository]
    TR --> DB[(PostgreSQL)]
    TS -. Business Exceptions .-> GE[Global Exception Handler]
    TC -. Request Validation .-> GE
    GE --> ER[Standard Error Response]
    TC --> AR[Standard API Response]
```

### Module Structure

```text
tenant/
├── controller/
├── dto/
├── entity/
├── enums/
├── exception/
├── mapper/
├── repository/
└── service/
```

### Engineering Highlights

- Constructor-based dependency injection
- Java records for request and response DTOs
- Jakarta Bean Validation
- Spring Data JPA and Hibernate ORM
- Declarative transaction management
- Database-level uniqueness enforcement
- Concurrent duplicate request handling
- Reusable pagination utilities
- Consistent API error responses

## Automated Testing

ResolveAI uses JUnit 5, Mockito and Testcontainers. Integration tests run against an isolated PostgreSQL 17 instance; Docker must be available.

The current test suite covers application context startup, Flyway migrations, database constraints, tenant repositories, DTO validation, mapping, service business logic, transactions, concurrent duplicate tenant creation, global exception handling and pagination validation.

From the repository root:

```powershell
cd backend
.\mvnw.cmd clean test
```

Latest verified result (29 December 2026):

| Metric | Result |
|---|---:|
| Tests executed | 137 |
| Passed | 137 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build status | SUCCESS |

Dedicated tenant controller tests are deferred. The regression result does not independently verify all REST endpoints; main endpoint verification is performed separately using Postman or cURL and remains to be confirmed.

## Security and Current Limitations

- Database credentials are managed through environment variables.
- Local `.env` files are excluded from version control; `.env.example` contains placeholders.
- PostgreSQL is exposed through the local loopback interface for development.
- Authentication, administrator authorisation and tenant-level isolation are pending.
- Tenant status does not yet enforce access restrictions.
- Large-offset pagination protection and dedicated controller tests are deferred.

**Keep tenant management APIs local until authentication and authorisation are implemented. Do not expose the current application publicly.**

## Project Status

ResolveAI is under active development. The backend foundation, database infrastructure and core tenant management implementation are complete, with 137 passing regression tests. Manual verification of the five tenant endpoints and pull request completion remain to be confirmed.

### Next Phase: Authentication and Authorisation

- Spring Security integration
- JWT authentication
- Password hashing using BCrypt
- Role-based access control
- User management
- Tenant isolation and status enforcement

### MVP Target

A secure, functional AI-powered IT service desk with organisation and user management, authentication, ticket management, AI classification and support recommendations, a Next.js frontend, Docker-based deployment and GitHub Actions CI/CD.

Advanced features are planned as post-MVP enhancements. The proposed architecture and technology stack represent the long-term vision, not a claim that all components are integrated or deployed.

## License

This project is licensed under the MIT License. See the LICENSE file for details.
