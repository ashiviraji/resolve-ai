
# ResolveAI

### AI-Powered IT Service Desk & Workflow Automation Platform

![Status](https://img.shields.io/badge/Status-In%20Development-orange)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-Backend-green)
![Next.js](https://img.shields.io/badge/Next.js-Frontend-black)
![Python](https://img.shields.io/badge/Python-AI%20Service-blue)
![License](https://img.shields.io/badge/License-MIT-green)

## Overview

ResolveAI is an AI-powered, multi-tenant IT service desk
and workflow automation platform designed to streamline
IT support operations, automate repetitive tasks, and
improve incident resolution through artificial intelligence.

The platform combines enterprise software engineering,
generative AI, event-driven architecture, and cloud-native
technologies to deliver an intelligent IT support solution.

## Project Objectives

- Reduce manual IT support workloads.
- Automate ticket classification and assignment.
- Provide intelligent, document-grounded AI assistance.
- Improve incident resolution efficiency.
- Support secure multi-tenant organisations.
- Build a scalable cloud-native SaaS platform.

## Planned Features

- [ ] User authentication and role-based access control
- [ ] Multi-tenant organisation management
- [ ] IT support ticket management
- [ ] AI-powered support assistant
- [ ] RAG-based knowledge base
- [ ] Intelligent ticket classification
- [ ] Automated workflow management
- [ ] SLA tracking and notifications
- [ ] Real-time analytics dashboard
- [ ] Subscription and billing management
- [ ] Audit logging and monitoring

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | Next.js, TypeScript, Tailwind CSS |
| Backend | Java 21, Spring Boot |
| AI Service | Python, FastAPI |
| AI Framework | LangChain, LangGraph |
| Database | PostgreSQL |
| Vector Database | pgvector |
| Messaging | Apache Kafka |
| Caching | Redis |
| Security | Spring Security, JWT |
| File Storage | AWS S3 |
| Payment | Stripe |
| Containerisation | Docker |
| Cloud | AWS |
| Infrastructure | Terraform |
| CI/CD | GitHub Actions |
| Testing | JUnit, Mockito, Testcontainers, Pytest |
| API Documentation | OpenAPI, Swagger |

## Proposed System Architecture

```mermaid
flowchart TD
    U[Users] --> F[Next.js Frontend]
    F --> B[Spring Boot Backend]
    B --> A[Python AI Service]
    B --> P[(PostgreSQL)]
    B --> R[(Redis)]
    B --> K[Apache Kafka]
    A --> V[(pgvector)]
    A --> L[LLM Provider]
    A --> S[AWS S3]
    K --> W[Background Workflows]
```

## Project Structure

```text
resolve-ai/
├── frontend/
├── backend/
├── ai-service/
├── infrastructure/
├── docs/
├── .github/
├── docker-compose.yml
├── .gitignore
├── LICENSE
└── README.md
```

## Development Roadmap

- [ ] Phase 1: Project Foundation
- [ ] Phase 2: Authentication and Organisation Management
- [ ] Phase 3: Ticket Management
- [ ] Phase 4: AI and RAG Integration
- [ ] Phase 5: Workflow Automation
- [ ] Phase 6: Analytics and SaaS Billing
- [ ] Phase 7: Testing and Cloud Deployment

## Engineering Principles

- Clean Architecture
- SOLID Principles
- Domain-Driven Design
- Event-Driven Architecture
- Secure API Development
- Automated Testing
- Continuous Integration and Delivery
- Responsible AI Development


## Database Infrastructure

The database foundation is implemented: PostgreSQL 17 is configured through Docker Compose, Spring Boot uses Flyway-managed migrations, and integration tests run against PostgreSQL using Testcontainers. This does not mean the planned product features or production deployment are implemented.

### Implemented Components

- PostgreSQL 17
- Docker Compose
- Spring Data JPA
- Hibernate ORM
- Flyway
- Testcontainers
- JUnit 5

### Local Database Setup

From the repository root, ensure Docker Desktop is installed and running, then create the local environment file from the checked-in template:

```powershell
cd infrastructure/docker
Copy-Item .env.example .env
```

Set a local value for `POSTGRES_PASSWORD` in `.env`; use the same value for `DB_PASSWORD` when running the backend. `.env.example` contains placeholders, not real credentials, and Docker Compose reads `.env` automatically.

Start PostgreSQL and check its status:

```powershell
docker compose up -d
docker compose ps
```

### Database Connection

The local connection uses:

| Property | Value |
|---|---|
| Host | 127.0.0.1 |
| Host Port | 5434 |
| Container Port | 5432 |
| Database | resolveai_db |
| Username | resolveai_user |
| Password | Configured through environment variables |

### Spring Boot Profiles

Spring Boot configuration is split between shared `application.yaml` settings and these implemented profiles:

- `local` (`application-local.yaml`) — Uses the local PostgreSQL connection on port 5434 by default; `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` can override the defaults.
- `prod` (`application-prod.yaml`) — Requires `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` from the production environment.

The `.env` file is for Docker Compose and is not automatically loaded by Spring Boot. Configure the Spring variables in the backend shell or IDE run configuration. For example, from the repository root in PowerShell:

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE = "local"
$env:DB_URL = "jdbc:postgresql://127.0.0.1:5434/resolveai_db"
$env:DB_USERNAME = "resolveai_user"
$env:DB_PASSWORD = "<same local password set for POSTGRES_PASSWORD>"
.\mvnw.cmd spring-boot:run
```

Replace the `DB_PASSWORD` placeholder with the local password you configured. Use the `prod` profile and production database values when running against a production database; no production credentials are included in the repository.

### Database Migrations

Flyway applies and validates versioned SQL migrations from:

`backend/src/main/resources/db/migration/`

`V1__create_tenants_table.sql` creates the `tenants` table with:

- `id`: UUID primary key, generated by default.
- `name`: required, up to 150 characters.
- `slug`: required, up to 100 characters and unique.
- `status`: required, defaults to `ACTIVE`, and permits only `ACTIVE`, `INACTIVE`, or `SUSPENDED`.
- `created_at` and `updated_at`: required time-zone-aware timestamps, defaulting to the current time.

Hibernate uses `ddl-auto: validate` to check the database schema against the application mapping without creating or updating tables. Flyway migrations are enabled with migration validation.

### Automated Testing

The integration tests use Testcontainers to run against an isolated PostgreSQL 17 instance and verify application context startup, Flyway migrations, and tenant constraints. Docker must be available to run the integration tests.

From the repository root:

```powershell
cd backend
.\mvnw.cmd clean test
```

Latest verified result: **12 passed, 0 failures, 0 errors, 0 skipped**.

### Security

- Database credentials are managed through environment variables.
- Local `.env` files are excluded from version control.
- `.env.example` provides a configuration template without real credentials.
- PostgreSQL is exposed through the local loopback interface for development.

## Project Status

Currently under active development.

The architecture, technology stack and features described
above represent the planned product scope.

The database infrastructure described above is implemented. The user-facing product features listed under Planned Features remain planned.

## License

This project is licensed under the MIT License.
See the LICENSE file for details.
