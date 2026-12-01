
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

## Project Status

Currently under active development.

The architecture, technology stack and features described
above represent the planned product scope.

## License

This project is licensed under the MIT License.
See the LICENSE file for details.
