
# ResolveAI - High-Level System Design

## 1. Document Information

- Product: ResolveAI
- Version: 1.0
- Status: Draft
- Document Type: High-Level Design (HLD)
- Architecture: Evolutionary Architecture
- Domain: IT Service Management (ITSM)

## 2. Architecture Objectives

The architecture shall support:

- Multi-tenant SaaS operations.
- Secure authentication and authorisation.
- Strict tenant data isolation.
- Modular and maintainable business logic.
- Independent AI service deployment.
- Future event-driven communication.
- Automated testing and deployment.
- Cloud-native infrastructure evolution.

## 3. Architecture Strategy

ResolveAI shall initially use a modular monolith
architecture for the core business application.

Business capabilities shall be separated into
well-defined modules with explicit boundaries.

Future releases shall introduce independent services
where justified by scalability, deployment or
business requirements.

## 4. System Context

```mermaid
flowchart TD
    EMP[Employee]
    AGT[Support Agent]
    MGR[Support Manager]
    ADM[Organisation Admin]
    SA[Platform Admin]

    EMP --> UI
    AGT --> UI
    MGR --> UI
    ADM --> UI
    SA --> UI

    UI[Next.js Web Application]
    API[Spring Boot Backend]
    DB[(PostgreSQL)]

    UI -->|HTTPS REST API| API
    API --> DB
```

## 5. MVP Container Architecture

```mermaid
flowchart TD
    U[Users] --> FE[Next.js Frontend]

    FE -->|REST API| BE

    subgraph BE[Spring Boot Application]
        SEC[Security and Tenant Context]
        AUTH[Authentication Module]
        ORG[Organisation Module]
        USER[User Management Module]
        TEAM[Team Management Module]
        TKT[Ticket Management Module]
        DASH[Dashboard Module]
        AUDIT[Audit Module]

        SEC --> AUTH
        SEC --> ORG
        SEC --> USER
        SEC --> TEAM
        SEC --> TKT
        SEC --> DASH
        SEC --> AUDIT
    end

    BE --> DB[(PostgreSQL)]
```

## 6. Component Responsibilities

| Component | Responsibility |
|---|---|
| Frontend | User interface and API integration |
| Authentication | Registration, login and token lifecycle |
| Organisation | Tenant registration and management |
| User Management | Users, roles and invitations |
| Team Management | Support teams and memberships |
| Ticket Management | Ticket lifecycle and assignment |
| Dashboard | Permission-aware operational metrics |
| Audit | Business and security activity records |
| PostgreSQL | Persistent relational data storage |

## 7. Backend Architecture

The backend shall use a package-by-feature structure.

Each business module shall separate API,
application, domain and infrastructure concerns
where appropriate.

Proposed structure:

```text
backend/
  src/
    main/
      java/
        com/resolveai/
          ResolveAiApplication.java
          auth/
          organisation/
          user/
          team/
          ticket/
          dashboard/
          audit/
          security/
          shared/
      resources/
        db/migration/
        application.yml
    test/
      java/
        com/resolveai/
```

Example ticket module:

```text
ticket/
  api/
    controller/
    dto/
  application/
    service/
  domain/
    model/
    repository/
  infrastructure/
    persistence/
```

Modules shall communicate through defined
application interfaces rather than directly
accessing another module's persistence layer.

## 8. Frontend Architecture

```text
frontend/
  src/
    app/
    components/
    features/
      auth/
      organisations/
      users/
      teams/
      tickets/
      dashboard/
    lib/
    hooks/
    types/
```

The frontend shall provide:

- Responsive user interfaces.
- Role-aware navigation.
- Reusable UI components.
- Form validation.
- API error handling.
- Loading and empty states.
- Secure authentication integration.

Frontend role checks shall not replace
backend authorisation.

## 9. Multi-Tenant Architecture

The MVP shall use a shared database and
shared schema tenancy model.

Tenant-scoped records shall contain an
organisation identifier.

Tenant isolation shall be enforced through:

- Authenticated tenant context.
- Active organisation membership validation.
- Tenant-scoped repository queries.
- Resource ownership validation.
- Tenant-aware database constraints.
- Automated cross-tenant security tests.

Client-supplied tenant identifiers shall
not be trusted without validation.

Database row-level security may be evaluated
as an additional defence mechanism.

## 10. Authentication and Authorisation

The application shall use:

- Spring Security.
- Secure password hashing.
- Short-lived JWT access tokens.
- Refresh token rotation and revocation.
- Role-based permissions.
- Method-level authorisation.
- Tenant and resource scope validation.

Refresh tokens shall be stored securely.

The browser authentication design shall
consider XSS and CSRF protections.

## 11. Core Ticket Creation Flow

```mermaid
sequenceDiagram
    actor Employee
    participant UI as Next.js
    participant API as Spring Boot
    participant Security
    participant DB as PostgreSQL

    Employee->>UI: Submit ticket
    UI->>API: POST /api/v1/tickets
    API->>Security: Validate authentication and scope
    Security-->>API: Authorised
    API->>API: Validate ticket details
    API->>DB: Save ticket and history transactionally
    DB-->>API: Ticket persisted
    API-->>UI: 201 Created
    UI-->>Employee: Display ticket reference
```

## 12. Data Management

PostgreSQL shall be the primary database.

Flyway shall manage database migrations.

The data layer shall support:

- Referential integrity.
- Tenant-aware uniqueness constraints.
- Appropriate indexes.
- Transaction management.
- Pagination.
- Audit timestamps.
- Optimistic locking where appropriate.

Critical business operations shall maintain
transactional consistency.

## 13. API Architecture

The backend shall expose versioned REST APIs.

Base path:

/api/v1

API design shall include:

- Resource-oriented endpoints.
- Appropriate HTTP methods.
- Consistent HTTP status codes.
- Request and response DTOs.
- Input validation.
- Standardised error responses.
- Pagination and filtering.
- OpenAPI documentation.

## 14. Future AI Architecture

Release 2.0 shall introduce an independent
Python-based AI service.

Proposed components:

- FastAPI.
- LangChain.
- LangGraph where workflow orchestration is needed.
- LLM provider abstraction.
- Embedding generation.
- PostgreSQL with pgvector.
- Tenant-aware document retrieval.
- AI evaluation and guardrails.

```mermaid
flowchart TD
    BE[Spring Boot Backend]
    AI[Python FastAPI Service]
    RAG[RAG Pipeline]
    VDB[(pgvector)]
    LLM[LLM Provider]
    KB[Knowledge Base Documents]

    BE -->|Authenticated REST| AI
    AI --> RAG
    KB -->|Indexing Pipeline| VDB
    RAG -->|Tenant-filtered retrieval| VDB
    RAG --> LLM
    LLM --> RAG
    RAG --> AI
    AI --> BE
```

AI capabilities shall include:

- Ticket classification.
- Ticket summarisation.
- Knowledge-base question answering.
- Suggested troubleshooting steps.
- Workflow recommendations.

AI-generated recommendations shall not
execute sensitive actions without approval.

## 15. Future Event-Driven Architecture

Apache Kafka shall be introduced when
asynchronous workflows are implemented.

Proposed domain events:

- TicketCreated
- TicketAssigned
- TicketStatusChanged
- TicketResolved
- TicketClosed
- TicketClassified
- SLAThresholdExceeded

```mermaid
flowchart LR
    TKT[Ticket Module]
    OUT[(Transactional Outbox)]
    PUB[Outbox Publisher]
    K[Apache Kafka]
    AI[AI Consumer]
    WF[Workflow Consumer]
    NOT[Notification Consumer]

    TKT --> OUT
    OUT --> PUB
    PUB --> K
    K --> AI
    K --> WF
    K --> NOT
```

Event processing shall consider:

- Transactional outbox pattern.
- At-least-once delivery.
- Idempotent consumers.
- Controlled retries.
- Dead-letter topics.
- Event schema versioning.
- Correlation identifiers.
- Tenant context validation.

Ticket data and corresponding outbox records
shall be persisted in the same transaction.

## 16. Caching Strategy

Redis may be introduced when performance
measurements justify caching.

Potential use cases:

- Frequently accessed reference data.
- Dashboard aggregations.
- Distributed rate limiting.

Cache keys shall include tenant scope
where applicable.

The caching strategy shall define TTL,
invalidation and consistency requirements.

## 17. Local Deployment

```mermaid
flowchart TD
    DEV[Developer Browser]

    subgraph Local[Local Development Environment]
        FE[Next.js - Port 3000]
        BE[Spring Boot - Port 8080]
        DB[(PostgreSQL - Port 5432)]

        FE --> BE
        BE --> DB
    end

    DEV --> FE
```

Docker Compose shall support local
infrastructure provisioning.

Frontend and backend applications may
initially run directly on the host.

Database ports shall not be publicly exposed
in production environments.

## 18. Proposed AWS Deployment

Future production-like deployment:

- Amazon CloudFront.
- Application Load Balancer.
- Amazon ECS with Fargate.
- Amazon RDS for PostgreSQL.
- Amazon S3 for document storage.
- AWS Secrets Manager.
- Amazon CloudWatch.
- Amazon ElastiCache when Redis is required.
- Amazon MSK when Kafka is required.

Terraform shall manage infrastructure
where practical.

Kubernetes may be evaluated in a later
release if deployment complexity requires it.

## 19. CI/CD Architecture

```mermaid
flowchart LR
    DEV[Feature Branch]
    PR[Pull Request]
    CI[GitHub Actions]
    TEST[Build and Test]
    MAIN[Main Branch]
    IMG[Container Image]
    DEP[Deployment]

    DEV --> PR
    PR --> CI
    CI --> TEST
    TEST -->|Successful checks and review| MAIN
    MAIN --> IMG
    IMG --> DEP
```

CI pipelines shall include:

- Backend compilation.
- Unit and integration tests.
- Frontend linting and build.
- Dependency security checks.
- Container image builds.

Deployment automation shall be introduced
after the application is functional.

## 20. Observability

The application shall support:

- Structured application logging.
- Request correlation identifiers.
- Spring Boot Actuator.
- Health and readiness endpoints.
- Application metrics.
- Prometheus and Grafana integration.
- Distributed tracing when required.

Sensitive data shall not be included
in application logs.

## 21. Architecture Evolution

| Release | Architecture |
|---|---|
| V1.0 | Modular monolith and PostgreSQL |
| V2.0 | Independent AI service and RAG |
| V2.0 | Kafka-based asynchronous workflows |
| V2.0 | Redis caching where justified |
| V3.0 | Cloud-native deployment and advanced analytics |

## 22. Architecture Risks

| Risk | Mitigation |
|---|---|
| Cross-tenant data leakage | Tenant-scoped queries and security tests |
| Premature microservices | Start with a modular monolith |
| AI hallucinations | Grounded retrieval and evaluation |
| Duplicate event processing | Idempotent consumers |
| Event publishing failures | Transactional outbox |
| Cloud infrastructure cost | Budget limits and local development |
| Excessive project scope | Incremental MVP delivery |
| Stale cached data | TTL and invalidation policies |

## 23. Architecture Decisions

Architecture Decision Records shall document
significant technical decisions.

Initial proposed ADRs:

- ADR-001: Modular monolith architecture.
- ADR-002: Shared-schema multi-tenancy.
- ADR-003: Authentication and token management.
- ADR-004: PostgreSQL as primary database.
- ADR-005: Independent Python AI service.
- ADR-006: Event-driven workflow architecture.

## 24. Validation

This document represents the proposed
architecture of ResolveAI.

Architecture decisions shall be validated
through implementation, automated testing,
security testing and performance evaluation.

Planned components shall not be represented
as implemented functionality until verified.
