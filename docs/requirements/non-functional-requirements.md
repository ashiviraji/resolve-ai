
# ResolveAI - Non-Functional Requirements

## 1. Document Information

- Product: ResolveAI
- Version: 1.0
- Status: Draft
- Reference: PRD.md
- Scope: Core MVP and future releases

## 2. Performance Requirements


| ID | Requirement |
|---|---|
| NFR-PERF-001 | Core REST APIs shall target a p95 response time below 500 ms under a defined test workload. |
| NFR-PERF-002 | The system shall support pagination for large datasets. |
| NFR-PERF-003 | Database queries shall be optimised using appropriate indexes. |
| NFR-PERF-004 | The MVP shall target support for 100 concurrent active users under a representative workload. |
| NFR-PERF-005 | Long-running AI operations shall support asynchronous processing where appropriate. |

## 3. Security Requirements

| ID | Requirement |
|---|---|
| NFR-SEC-001 | Passwords shall be securely hashed using BCrypt or Argon2id. |
| NFR-SEC-002 | Protected APIs shall require valid authentication. |
| NFR-SEC-003 | The system shall enforce role-based access control. |
| NFR-SEC-004 | The system shall prevent unauthorised cross-tenant data access. |
| NFR-SEC-005 | Production communication shall use HTTPS. |
| NFR-SEC-006 | Sensitive credentials shall not be committed to source control. |
| NFR-SEC-007 | User inputs shall be validated and safely processed. |
| NFR-SEC-008 | Authentication endpoints shall implement rate limiting. |
| NFR-SEC-009 | Sensitive information shall not appear in application logs. |
| NFR-SEC-010 | Application security shall be evaluated against relevant OWASP guidelines. |

## 4. Scalability Requirements

| ID | Requirement |
|---|---|
| NFR-SCAL-001 | The application shall follow a modular architecture. |
| NFR-SCAL-002 | Backend services shall support horizontal scaling where appropriate. |
| NFR-SCAL-003 | The system shall support independent deployment of the AI service. |
| NFR-SCAL-004 | Application instances shall avoid unnecessary local session state. |
| NFR-SCAL-005 | Future releases shall support event-driven communication. |

## 5. Reliability Requirements

| ID | Requirement |
|---|---|
| NFR-REL-001 | The system shall maintain transactional consistency for critical operations. |
| NFR-REL-002 | The application shall provide consistent error responses. |
| NFR-REL-003 | Services shall expose health-check endpoints. |
| NFR-REL-004 | External service calls shall implement appropriate timeouts. |
| NFR-REL-005 | Retryable operations shall use controlled retry mechanisms. |
| NFR-REL-006 | Retried operations shall prevent unintended duplicate processing. |
| NFR-REL-007 | Production deployment shall target 99.9% monthly availability. |

## 6. Maintainability Requirements

| ID | Requirement |
|---|---|
| NFR-MAIN-001 | Source code shall follow SOLID principles where applicable. |
| NFR-MAIN-002 | Application components shall have clearly defined responsibilities. |
| NFR-MAIN-003 | Public APIs shall be documented using OpenAPI. |
| NFR-MAIN-004 | Database schema changes shall use version-controlled migrations. |
| NFR-MAIN-005 | Application configuration shall be externalised. |
| NFR-MAIN-006 | Source code shall follow consistent coding standards. |
| NFR-MAIN-007 | Architectural decisions shall be documented using ADRs. |

## 7. Testing Requirements

| ID | Requirement |
|---|---|
| NFR-TEST-001 | Backend unit test coverage shall target at least 80% line coverage. |
| NFR-TEST-002 | Critical business workflows shall have integration tests. |
| NFR-TEST-003 | Authentication and authorisation shall have security tests. |
| NFR-TEST-004 | Tenant isolation shall be verified through automated tests. |
| NFR-TEST-005 | API performance shall be evaluated using load testing. |
| NFR-TEST-006 | Automated tests shall execute through CI pipelines. |

## 8. Usability Requirements

| ID | Requirement |
|---|---|
| NFR-UX-001 | The user interface shall support desktop and mobile screen sizes. |
| NFR-UX-002 | The application shall provide clear validation messages. |
| NFR-UX-003 | The application shall provide consistent navigation. |
| NFR-UX-004 | The application shall provide loading and error states. |
| NFR-UX-005 | The user interface shall target WCAG 2.2 AA accessibility. |

## 9. Observability Requirements

| ID | Requirement |
|---|---|
| NFR-OBS-001 | Backend services shall produce structured application logs. |
| NFR-OBS-002 | Requests shall support correlation identifiers. |
| NFR-OBS-003 | The system shall expose application health metrics. |
| NFR-OBS-004 | Production services shall support centralised monitoring. |
| NFR-OBS-005 | Distributed tracing shall be introduced when distributed services require it. |

## 10. Deployment Requirements

| ID | Requirement |
|---|---|
| NFR-DEP-001 | Application components shall support Docker containerisation. |
| NFR-DEP-002 | Local development shall support Docker Compose. |
| NFR-DEP-003 | CI/CD pipelines shall automate build and test processes. |
| NFR-DEP-004 | Development and production configurations shall be separated. |
| NFR-DEP-005 | Future cloud infrastructure shall be managed using Terraform. |

## 11. AI Quality and Safety Requirements

Applicable to Release 2.0 and later.

| ID | Requirement |
|---|---|
| NFR-AI-001 | AI-generated answers shall provide supporting knowledge-base citations where available. |
| NFR-AI-002 | The AI assistant shall respect organisation-level data isolation. |
| NFR-AI-003 | The system shall evaluate AI responses for accuracy and relevance. |
| NFR-AI-004 | Sensitive automated actions shall require human approval. |
| NFR-AI-005 | The system shall implement prompt injection mitigations. |
| NFR-AI-006 | AI provider usage and costs shall be monitored. |
| NFR-AI-007 | The AI assistant shall indicate when insufficient information is available. |
| NFR-AI-008 | AI ticket classification shall target at least 85% accuracy on a labelled evaluation dataset. |

## 12. Data Privacy Requirements

| ID | Requirement |
|---|---|
| NFR-DATA-001 | The system shall collect only necessary user information. |
| NFR-DATA-002 | Sensitive production data shall be encrypted at rest. |
| NFR-DATA-003 | Production databases shall support backup and recovery procedures. |
| NFR-DATA-004 | Organisation data shall remain logically isolated. |
| NFR-DATA-005 | Portfolio demonstrations shall use synthetic or anonymised data. |

## 13. Quality Targets

| Metric | Proposed Target |
|---|---|
| Core API p95 latency | Below 500 ms |
| Concurrent active users | 100 |
| Backend unit test line coverage | At least 80% |
| Production monthly availability | 99.9% |
| AI classification accuracy | At least 85% |
| AI citation coverage | At least 90% |
| Cross-tenant access violations in tests | Zero |

## 14. Validation

All quality targets are proposed engineering objectives.

Performance, availability, security and AI quality targets
must be validated using documented test environments,
representative workloads and evaluation datasets before
being reported as achieved results.
