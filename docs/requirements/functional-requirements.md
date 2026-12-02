
# ResolveAI - Functional Requirements

## 1. Document Information

- Product: ResolveAI
- Version: 1.0
- Status: Draft
- Reference: PRD.md
- Scope: Core MVP

## 2. Requirement Priority

- Must Have: Essential for the MVP.
- Should Have: Important but not release-blocking.
- Could Have: Optional enhancement.

## 3. Authentication and Authorisation

| ID | Requirement | Priority |
|---|---|---|
| FR-AUTH-001 | The system shall allow organisation administrators to register an organisation and administrator account. | Must Have |
| FR-AUTH-002 | The system shall authenticate users using email and password. | Must Have |
| FR-AUTH-003 | The system shall issue JWT access tokens after successful authentication. | Must Have |
| FR-AUTH-004 | The system shall support secure refresh token rotation. | Must Have |
| FR-AUTH-005 | The system shall enforce role-based access control. | Must Have |
| FR-AUTH-006 | The system shall support logout and refresh token revocation. | Must Have |
| FR-AUTH-007 | The system shall support secure password reset. | Should Have |
| FR-AUTH-008 | The system shall reject authentication attempts from disabled accounts. | Must Have |

### Business Rules

- Passwords must never be stored in plain text.
- Access tokens must have an expiration time.
- Users cannot assign privileged roles to themselves.
- Protected operations require authentication and authorisation.
- Organisation membership must be validated on every tenant-scoped request.

## 4. Organisation Management

| ID | Requirement | Priority |
|---|---|---|
| FR-ORG-001 | The system shall support multiple organisations. | Must Have |
| FR-ORG-002 | Organisation administrators shall manage organisation details. | Must Have |
| FR-ORG-003 | The system shall isolate data between organisations. | Must Have |
| FR-ORG-004 | Platform administrators shall activate or deactivate organisations. | Must Have |
| FR-ORG-005 | Organisation administrators shall configure departments. | Should Have |

### Business Rules

- Every organisation shall have a unique identifier.
- Tenant-scoped resources shall belong to an organisation.
- Organisation users cannot access another organisation's data.
- Deactivated organisations cannot perform normal business operations.

## 5. User and Team Management

| ID | Requirement | Priority |
|---|---|---|
| FR-USER-001 | Organisation administrators shall invite employees. | Must Have |
| FR-USER-002 | Organisation administrators shall assign permitted user roles. | Must Have |
| FR-USER-003 | Organisation administrators shall create support teams. | Must Have |
| FR-USER-004 | Organisation administrators shall assign support agents to teams. | Must Have |
| FR-USER-005 | Users shall update their personal profiles. | Should Have |
| FR-USER-006 | Organisation administrators shall deactivate user accounts. | Must Have |

### Supported Roles

- SUPER_ADMIN
- ORG_ADMIN
- SUPPORT_MANAGER
- SUPPORT_AGENT
- EMPLOYEE

### Business Rules

- Only authorised administrators can manage user roles.
- Team members must belong to the same organisation.
- Deactivated users cannot access protected resources.
- Historical ticket records must remain available when a user is deactivated.

## 6. Ticket Management

| ID | Requirement | Priority |
|---|---|---|
| FR-TKT-001 | Employees shall create support tickets. | Must Have |
| FR-TKT-002 | The system shall generate a unique ticket reference within each organisation. | Must Have |
| FR-TKT-003 | Users shall provide a title, description and category when creating tickets. | Must Have |
| FR-TKT-004 | Authorised users shall configure ticket priority. | Must Have |
| FR-TKT-005 | Support managers shall assign tickets to teams and agents. | Must Have |
| FR-TKT-006 | Support agents shall update assigned ticket statuses. | Must Have |
| FR-TKT-007 | Authorised users shall add ticket comments. | Must Have |
| FR-TKT-008 | Users shall view tickets according to their permissions. | Must Have |
| FR-TKT-009 | The system shall maintain ticket status history. | Must Have |
| FR-TKT-010 | Users shall search and filter accessible tickets. | Must Have |
| FR-TKT-011 | The system shall support ticket attachments. | Should Have |
| FR-TKT-012 | Authorised users shall reopen resolved tickets. | Should Have |
| FR-TKT-013 | The system shall support pagination for ticket listings. | Must Have |

### Ticket Statuses

- OPEN
- ASSIGNED
- IN_PROGRESS
- PENDING
- RESOLVED
- CLOSED
- REOPENED

### Ticket Priorities

- LOW
- MEDIUM
- HIGH
- CRITICAL

### Ticket Categories

- Hardware
- Software
- Network and Connectivity
- Account and Access
- Security
- Email and Communication
- Other

### Business Rules

- Every ticket must belong to an organisation.
- Every ticket must have a creator.
- Newly created tickets shall have OPEN status.
- Tickets shall default to MEDIUM priority.
- Assigned agents must belong to the same organisation.
- Employees can access their own tickets.
- Support agents can access tickets assigned to them.
- Support managers can access tickets within their managed scope.
- Invalid status transitions shall be rejected.
- Resolution notes are required when resolving a ticket.
- Status changes shall be recorded with actor and timestamp.
- Ticket records shall not be permanently deleted through normal user operations.

## 7. Dashboard

| ID | Requirement | Priority |
|---|---|---|
| FR-DASH-001 | The system shall display the total number of accessible tickets. | Must Have |
| FR-DASH-002 | The system shall display ticket counts by status. | Must Have |
| FR-DASH-003 | The system shall display ticket counts by priority. | Must Have |
| FR-DASH-004 | The system shall display recent ticket activities. | Must Have |
| FR-DASH-005 | Users shall filter dashboard data by date range. | Should Have |
| FR-DASH-006 | Dashboard data shall respect role and organisation permissions. | Must Have |

## 8. Future Release Requirements

### Release 2.0

- Knowledge base management.
- Document ingestion and vector search.
- RAG-based AI support assistant.
- AI-powered ticket classification.
- Intelligent workflow automation.
- Human approval for sensitive automated actions.

### Release 3.0

- SLA tracking and escalation.
- Event-driven notifications.
- Advanced reporting.
- Stripe subscription management.
- Redis caching.
- Advanced audit logging and monitoring.
- Cloud deployment.

## 9. Requirement Traceability

Each functional requirement shall be mapped to:

- User stories.
- Acceptance criteria.
- API endpoints.
- Implementation components.
- Automated test cases.

## 10. Acceptance

A requirement is considered implemented when its
acceptance criteria are satisfied, relevant automated
tests pass, and technical documentation is updated.
