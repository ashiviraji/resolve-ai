
# Product Requirements Document (PRD)

## 1. Product Information

- Product Name: ResolveAI
- Product Type: Enterprise SaaS Platform
- Domain: IT Service Management (ITSM)
- Version: 1.0
- Status: Draft
- Development Methodology: Agile

## 2. Product Vision

ResolveAI aims to simplify enterprise IT support through
intelligent ticket management, artificial intelligence,
knowledge retrieval and automated business workflows.

## 3. Problem Statement

Organisations frequently experience challenges such as:

- High volumes of repetitive IT support requests.
- Manual ticket classification and assignment.
- Delayed incident resolution.
- Fragmented technical documentation.
- Limited visibility into support team performance.
- Inefficient escalation and notification processes.

ResolveAI aims to address these challenges through a
centralised, AI-powered service management platform.

## 4. Target Customers

- Small and medium-sized enterprises.
- Internal IT support departments.
- Managed IT service providers.
- Technology companies.

## 5. Product Objectives

- Centralise IT support operations.
- Reduce repetitive manual support activities.
- Improve ticket resolution efficiency.
- Enable intelligent self-service support.
- Provide secure multi-tenant access.
- Improve operational visibility through analytics.

## 6. User Roles

### Super Admin
- Manage registered organisations.
- Monitor platform usage.
- Manage subscription plans.

### Organisation Admin
- Manage organisation settings.
- Manage users and permissions.
- Configure support teams.

### IT Support Manager
- Assign and escalate tickets.
- Monitor team performance.
- Manage service-level agreements.

### IT Support Agent
- View assigned tickets.
- Investigate and resolve incidents.
- Update ticket status.
- Access the knowledge base.

### Employee
- Create support tickets.
- Track ticket progress.
- Communicate with support agents.
- Interact with the AI assistant.

## 7. Minimum Viable Product (MVP)

### Authentication and Authorisation

- User registration and login.
- JWT-based authentication.
- Role-based access control.
- Password management.

### Organisation Management

- Organisation registration.
- Employee management.
- Support team management.
- Tenant-level data isolation.

### Ticket Management

- Create and update tickets.
- Assign tickets to support agents.
- Define categories and priorities.
- Manage ticket status transitions.
- Add comments.
- View ticket history.

### Dashboard

- Total ticket count.
- Open and resolved tickets.
- Tickets by priority.
- Tickets by status.
- Recent support activities.

## 8. Future Product Features

### AI Integration

- RAG-based AI support assistant.
- Document ingestion and vector search.
- AI-powered ticket classification.
- Automated solution recommendations.
- Agentic workflow automation.

### Enterprise Features

- SLA management.
- Event-driven notifications.
- Advanced reporting.
- Stripe subscription management.
- Audit logging.
- Cloud deployment.

## 9. Non-Functional Requirements

### Security
- Secure password hashing.
- Authentication and authorisation.
- Organisation-level data isolation.
- Input validation.
- Protection against common web vulnerabilities.

### Performance
- Efficient database queries.
- Pagination for large datasets.
- Target p95 latency below 500 ms for core APIs
  under a defined test workload.

### Scalability
- Modular application architecture.
- Support for horizontal scaling.
- Asynchronous processing where appropriate.

### Maintainability
- SOLID principles.
- Modular code organisation.
- Automated testing.
- Comprehensive technical documentation.

### Reliability
- Consistent error handling.
- Transaction management.
- Application logging.
- Health monitoring.

## 10. Proposed Success Metrics

| Metric | Target |
|---|---|
| Core API p95 response time | Below 500 ms |
| Backend unit test coverage | At least 80% |
| AI classification accuracy | At least 85% |
| Cross-tenant access violations in security tests | Zero |
| AI responses with supporting citations | At least 90% |

These are proposed engineering targets, not measured results.
Workloads and evaluation datasets will be defined during testing.

## 11. Product Roadmap

### Release 1.0 - Core MVP
- Authentication
- Organisation management
- Ticket management
- Dashboard

### Release 2.0 - AI Integration
- Knowledge base
- RAG assistant
- AI ticket classification
- Workflow automation

### Release 3.0 - Enterprise SaaS
- Kafka event streaming
- Redis caching
- SLA management
- Subscription management
- Advanced analytics
- AWS deployment

## 12. Project Constraints

- Developed initially by an individual developer.
- Limited cloud infrastructure budget.
- External AI provider usage costs.
- Incremental feature delivery.
- Security and privacy requirements.

## 13. Definition of Done

A feature is considered complete when:

- Acceptance criteria are satisfied.
- Source code is implemented.
- Relevant automated tests pass.
- Security requirements are satisfied.
- Technical documentation is updated.
- Code is committed to GitHub.
