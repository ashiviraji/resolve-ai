
# ResolveAI - Database Design

## 1. Document Information

- Product: ResolveAI
- Version: 1.0
- Status: Draft
- Database: PostgreSQL
- Scope: Core MVP
- Tenancy Model: Shared Database, Shared Schema
- Migration Tool: Flyway
- ORM: Spring Data JPA / Hibernate

## 2. Design Objectives

- Maintain relational data integrity.
- Enforce organisation-level data isolation.
- Support role-based access control.
- Support the complete ticket lifecycle.
- Maintain business and security audit records.
- Support efficient searching and pagination.
- Enable future AI and event-driven integrations.
- Minimise unnecessary data duplication.

## 3. Naming Conventions

- Table names: plural snake_case.
- Column names: snake_case.
- Primary keys: id.
- Foreign keys: referenced_entity_id.
- Primary key constraints: pk_table_name.
- Foreign key constraints: fk_table_reference.
- Unique constraints: uq_table_columns.
- Indexes: idx_table_columns.
- Check constraints: chk_table_column.

## 4. Common Data Types

| Purpose | PostgreSQL Type |
|---|---|
| Primary identifier | UUID |
| Short text | VARCHAR |
| Long text | TEXT |
| Date and time | TIMESTAMPTZ |
| Boolean values | BOOLEAN |
| Flexible metadata | JSONB |
| Version number | BIGINT |
| Ticket sequence | BIGINT |

All timestamps shall represent absolute instants.
The application shall use UTC for processing
and convert timestamps for user display.

## 5. Entity Relationship Diagram

```mermaid
erDiagram
    ORGANISATIONS ||--o{ ORGANISATION_MEMBERSHIPS : contains
    USERS ||--o{ ORGANISATION_MEMBERSHIPS : joins
    ORGANISATION_MEMBERSHIPS ||--o{ MEMBERSHIP_ROLES : receives
    ROLES ||--o{ MEMBERSHIP_ROLES : defines
    USERS ||--o{ PLATFORM_USER_ROLES : receives
    ROLES ||--o{ PLATFORM_USER_ROLES : defines

    ORGANISATIONS ||--o{ DEPARTMENTS : contains
    DEPARTMENTS o|--o{ ORGANISATION_MEMBERSHIPS : groups

    ORGANISATIONS ||--o{ TEAMS : contains
    TEAMS ||--o{ TEAM_MEMBERS : includes
    ORGANISATION_MEMBERSHIPS ||--o{ TEAM_MEMBERS : joins

    ORGANISATIONS ||--o{ INVITATIONS : issues
    ORGANISATION_MEMBERSHIPS ||--o{ INVITATIONS : creates
    ROLES ||--o{ INVITATIONS : specifies

    USERS ||--o{ REFRESH_TOKENS : owns

    ORGANISATIONS ||--o{ TICKETS : owns
    ORGANISATION_MEMBERSHIPS ||--o{ TICKETS : requests
    ORGANISATION_MEMBERSHIPS o|--o{ TICKETS : assigned_to
    TEAMS o|--o{ TICKETS : handles

    TICKETS ||--o{ TICKET_COMMENTS : contains
    TICKETS ||--o{ TICKET_HISTORY : records
    ORGANISATION_MEMBERSHIPS ||--o{ TICKET_COMMENTS : writes
    ORGANISATION_MEMBERSHIPS o|--o{ TICKET_HISTORY : performs

    ORGANISATIONS o|--o{ AUDIT_LOGS : scopes
    USERS o|--o{ AUDIT_LOGS : performs
```

## 6. Table Definitions

### 6.1 organisations

Stores registered organisations.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| name | VARCHAR(150) | NOT NULL |
| slug | VARCHAR(100) | UNIQUE, NOT NULL |
| email | VARCHAR(255) | NOT NULL |
| status | VARCHAR(20) | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |
| version | BIGINT | NOT NULL |

Supported statuses:

- ACTIVE
- INACTIVE

### 6.2 users

Stores global user identities.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(255) | UNIQUE, NOT NULL |
| password_hash | VARCHAR(255) | NOT NULL |
| status | VARCHAR(20) | NOT NULL |
| last_login_at | TIMESTAMPTZ | Nullable |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |
| version | BIGINT | NOT NULL |

Supported statuses:

- ACTIVE
- INACTIVE
- LOCKED

Email addresses shall be normalised before
storage and uniqueness validation.

Passwords shall never be stored in plain text.

### 6.3 departments

Stores departments within an organisation.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| organisation_id | UUID | FK, NOT NULL |
| name | VARCHAR(100) | NOT NULL |
| description | TEXT | Nullable |
| active | BOOLEAN | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |

Unique constraints:

- organisation_id, name
- organisation_id, id

### 6.4 organisation_memberships

Associates users with organisations.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| organisation_id | UUID | FK, NOT NULL |
| user_id | UUID | FK, NOT NULL |
| department_id | UUID | FK, Nullable |
| status | VARCHAR(20) | NOT NULL |
| joined_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |
| version | BIGINT | NOT NULL |

Unique constraints:

- organisation_id, user_id
- organisation_id, id

Supported statuses:

- ACTIVE
- INACTIVE

Department references shall belong to
the same organisation.

Organisation administrators may deactivate
memberships but shall not deactivate the
global identity of a multi-organisation user.

### 6.5 roles

Stores predefined application roles.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| name | VARCHAR(50) | UNIQUE, NOT NULL |
| description | TEXT | Nullable |
| scope | VARCHAR(20) | NOT NULL |

Predefined roles:

- SUPER_ADMIN
- ORG_ADMIN
- SUPPORT_MANAGER
- SUPPORT_AGENT
- EMPLOYEE

Supported scopes:

- PLATFORM
- ORGANISATION

SUPER_ADMIN shall have PLATFORM scope.

All other predefined roles shall have
ORGANISATION scope.

### 6.6 membership_roles

Stores organisation-level role assignments.

| Column | Type | Constraint |
|---|---|---|
| organisation_id | UUID | FK, NOT NULL |
| membership_id | UUID | FK, NOT NULL |
| role_id | UUID | FK, NOT NULL |
| assigned_at | TIMESTAMPTZ | NOT NULL |

Composite primary key:

- membership_id, role_id

Only organisation-scoped roles may be assigned.

The membership must belong to the specified
organisation.

### 6.7 platform_user_roles

Stores platform-level role assignments.

| Column | Type | Constraint |
|---|---|---|
| user_id | UUID | FK, NOT NULL |
| role_id | UUID | FK, NOT NULL |
| assigned_at | TIMESTAMPTZ | NOT NULL |

Composite primary key:

- user_id, role_id

Only platform-scoped roles may be assigned.

Organisation administrators shall not have
permission to modify this table.

### 6.8 teams

Stores IT support teams.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| organisation_id | UUID | FK, NOT NULL |
| name | VARCHAR(100) | NOT NULL |
| description | TEXT | Nullable |
| active | BOOLEAN | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |

Unique constraints:

- organisation_id, name
- organisation_id, id

### 6.9 team_members

Associates organisation memberships with teams.

| Column | Type | Constraint |
|---|---|---|
| organisation_id | UUID | FK, NOT NULL |
| team_id | UUID | FK, NOT NULL |
| membership_id | UUID | FK, NOT NULL |
| member_type | VARCHAR(20) | NOT NULL |
| joined_at | TIMESTAMPTZ | NOT NULL |

Composite primary key:

- team_id, membership_id

Supported member types:

- MANAGER
- AGENT

Team and membership references shall belong
to the same organisation.

The membership shall have the corresponding
support role.

### 6.10 invitations

Stores employee invitations.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| organisation_id | UUID | FK, NOT NULL |
| email | VARCHAR(255) | NOT NULL |
| role_id | UUID | FK, NOT NULL |
| token_hash | VARCHAR(255) | UNIQUE, NOT NULL |
| invited_by | UUID | FK, NOT NULL |
| status | VARCHAR(20) | NOT NULL |
| expires_at | TIMESTAMPTZ | NOT NULL |
| accepted_at | TIMESTAMPTZ | Nullable |
| created_at | TIMESTAMPTZ | NOT NULL |

Supported statuses:

- PENDING
- ACCEPTED
- EXPIRED
- REVOKED

Invitation tokens shall be hashed,
time-limited and single-use.

Only organisation-scoped roles may be invited.

### 6.11 refresh_tokens

Stores authentication session information.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| user_id | UUID | FK, NOT NULL |
| family_id | UUID | NOT NULL |
| token_hash | VARCHAR(255) | UNIQUE, NOT NULL |
| replaced_by_id | UUID | FK, Nullable |
| expires_at | TIMESTAMPTZ | NOT NULL |
| revoked_at | TIMESTAMPTZ | Nullable |
| created_at | TIMESTAMPTZ | NOT NULL |

Refresh tokens shall be securely generated
and stored as hashes.

Token rotation shall revoke the previous token.

Token family identifiers shall support
refresh token reuse detection.

Protected requests shall independently validate
the user's active organisation membership.

### 6.12 tickets

Stores IT service desk tickets.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| organisation_id | UUID | FK, NOT NULL |
| ticket_number | BIGINT | NOT NULL |
| title | VARCHAR(200) | NOT NULL |
| description | TEXT | NOT NULL |
| category | VARCHAR(50) | NOT NULL |
| priority | VARCHAR(20) | NOT NULL |
| status | VARCHAR(20) | NOT NULL |
| requester_id | UUID | FK, NOT NULL |
| assigned_to | UUID | FK, Nullable |
| team_id | UUID | FK, Nullable |
| resolution_notes | TEXT | Nullable |
| resolved_at | TIMESTAMPTZ | Nullable |
| closed_at | TIMESTAMPTZ | Nullable |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |
| version | BIGINT | NOT NULL |

Unique constraints:

- organisation_id, ticket_number
- organisation_id, id

Default status: OPEN

Default priority: MEDIUM

Supported priorities:

- LOW
- MEDIUM
- HIGH
- CRITICAL

Proposed categories:

- HARDWARE
- SOFTWARE
- NETWORK
- ACCESS
- SECURITY
- OTHER

Ticket numbers shall be generated using
a database sequence.

Ticket numbers may contain gaps.

Display reference example:

TKT-000001

Requester, assignee and team references
shall belong to the same organisation.

### 6.13 ticket_comments

Stores ticket conversations.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| organisation_id | UUID | FK, NOT NULL |
| ticket_id | UUID | FK, NOT NULL |
| author_id | UUID | FK, NOT NULL |
| content | TEXT | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |

Ticket and author references shall belong
to the same organisation.

Comments shall be accessible only to
authorised ticket participants.

### 6.14 ticket_history

Stores ticket lifecycle changes.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| organisation_id | UUID | FK, NOT NULL |
| ticket_id | UUID | FK, NOT NULL |
| changed_by | UUID | FK, Nullable |
| event_type | VARCHAR(50) | NOT NULL |
| field_name | VARCHAR(100) | Nullable |
| old_value | TEXT | Nullable |
| new_value | TEXT | Nullable |
| reason | TEXT | Nullable |
| created_at | TIMESTAMPTZ | NOT NULL |

Proposed event types:

- TICKET_CREATED
- TICKET_ASSIGNED
- TICKET_REASSIGNED
- STATUS_CHANGED
- PRIORITY_CHANGED
- TICKET_RESOLVED
- TICKET_CLOSED
- TICKET_REOPENED

History records shall be append-only
through normal application operations.

A nullable actor supports future
system-generated events.

### 6.15 audit_logs

Stores business and security audit events.

| Column | Type | Constraint |
|---|---|---|
| id | UUID | PK |
| organisation_id | UUID | FK, Nullable |
| actor_id | UUID | FK, Nullable |
| action | VARCHAR(100) | NOT NULL |
| resource_type | VARCHAR(50) | Nullable |
| resource_id | UUID | Nullable |
| metadata | JSONB | Nullable |
| correlation_id | VARCHAR(100) | Nullable |
| created_at | TIMESTAMPTZ | NOT NULL |

A nullable organisation identifier supports
platform-level audit events.

Audit logs shall not contain passwords,
raw tokens or unnecessary sensitive data.

## 7. Ticket Status Lifecycle

```mermaid
stateDiagram-v2
    [*] --> OPEN
    OPEN --> ASSIGNED
    ASSIGNED --> IN_PROGRESS
    IN_PROGRESS --> ON_HOLD
    ON_HOLD --> IN_PROGRESS
    IN_PROGRESS --> RESOLVED
    RESOLVED --> CLOSED
    RESOLVED --> REOPENED
    REOPENED --> ASSIGNED
    CLOSED --> [*]
```

Supported statuses:

- OPEN
- ASSIGNED
- IN_PROGRESS
- ON_HOLD
- RESOLVED
- CLOSED
- REOPENED

Business rules:

- New tickets start with OPEN status.
- Initial assignment changes status to ASSIGNED.
- Resolution requires resolution notes.
- Reopening requires a reason.
- Only authorised requesters may confirm resolution.
- Invalid status transitions shall be rejected.
- Every status transition shall be recorded.

The lifecycle shall be reviewed against
functional requirements before implementation.

## 8. Multi-Tenant Data Isolation

Every tenant-scoped table shall include
organisation_id.

Tenant-scoped queries shall include
the authenticated organisation identifier.

Composite foreign keys shall prevent
cross-tenant references.

Example:

```sql
ALTER TABLE organisation_memberships
ADD CONSTRAINT uq_membership_org_id
UNIQUE (organisation_id, id);

ALTER TABLE tickets
ADD CONSTRAINT fk_ticket_requester_tenant
FOREIGN KEY (organisation_id, requester_id)
REFERENCES organisation_memberships
    (organisation_id, id);
```

Equivalent composite constraints shall
be applied to tenant-scoped references
for teams, departments, comments,
assignments and ticket history.

Application-level authorisation shall
validate resource ownership and team scope.

Database constraints alone do not provide
complete tenant isolation for reads.

PostgreSQL row-level security may be
evaluated as an additional protection layer.

## 9. Indexing Strategy

| Table | Index Columns |
|---|---|
| organisation_memberships | user_id, status |
| membership_roles | role_id |
| team_members | organisation_id, membership_id |
| tickets | organisation_id, status |
| tickets | organisation_id, priority |
| tickets | organisation_id, assigned_to, status |
| tickets | organisation_id, requester_id, created_at |
| tickets | organisation_id, team_id, status |
| tickets | organisation_id, created_at, id |
| ticket_comments | organisation_id, ticket_id, created_at |
| ticket_history | organisation_id, ticket_id, created_at |
| audit_logs | organisation_id, created_at |
| refresh_tokens | user_id, revoked_at |
| refresh_tokens | family_id |
| invitations | organisation_id, email, status |

Primary key and unique constraints already
create supporting indexes in PostgreSQL.

Additional indexes shall be validated using
EXPLAIN ANALYZE and representative workloads.

Unnecessary indexes shall be avoided.

## 10. Transaction Management

The following operations shall be transactional:

- Organisation registration.
- Initial administrator creation.
- Invitation acceptance.
- Ticket creation and history recording.
- Ticket assignment and history recording.
- Ticket status updates.
- Refresh token rotation.
- Role assignment and audit recording.

Failed operations shall roll back related
database changes where atomicity is required.

## 11. Concurrency Management

Optimistic locking shall be implemented
using a version column for mutable
business entities where appropriate.

Spring Data JPA shall use the @Version
annotation.

Concurrent ticket updates shall not
silently overwrite existing changes.

Conflicting updates may return
HTTP 409 Conflict.

Critical invariants, such as maintaining
at least one active organisation administrator,
shall use appropriate transactional locking.

## 12. Database Migration Strategy

Flyway shall manage database migrations.

Proposed migration structure:

```text
backend/src/main/resources/db/migration/
    V1__create_identity_and_tenant_tables.sql
    V2__create_roles_and_assignments.sql
    V3__create_departments_and_teams.sql
    V4__create_invitations_and_tokens.sql
    V5__create_ticket_tables.sql
    V6__create_audit_logs.sql
    V7__create_indexes.sql
    V8__seed_default_roles.sql
```

Migration ordering shall respect
foreign key dependencies.

Applied migrations shall not be modified.

New schema changes shall use new
versioned migrations.

Hibernate schema management shall use
ddl-auto=validate outside isolated
test configurations.

## 13. Data Retention

- Users and memberships shall support deactivation.
- Organisations shall support deactivation.
- Tickets shall not be permanently deleted
  through normal user operations.
- Ticket history shall remain available.
- Expired tokens shall support scheduled cleanup.
- Audit retention policies shall be configurable.
- Privacy-related deletion and anonymisation
  shall follow a controlled process.

## 14. Future Release Tables

Release 2.0:

- knowledge_articles
- knowledge_documents
- document_chunks
- document_embeddings
- ai_conversations
- ai_messages
- ai_classification_results
- workflow_definitions
- workflow_executions
- outbox_events
- processed_events

Release 3.0:

- sla_policies
- sla_tracking
- notifications
- subscriptions
- subscription_plans
- billing_transactions

Future tables are not part of the
initial database implementation.

## 15. Database Testing

Database integration tests shall verify:

- Primary and foreign key constraints.
- Unique constraints.
- Tenant isolation.
- Invalid cross-tenant references.
- Transaction rollback.
- Optimistic locking.
- Flyway migration execution.
- Ticket lifecycle consistency.
- Pagination and filtering.
- Refresh token rotation.
- Role assignment restrictions.

Testcontainers shall provide PostgreSQL
instances for integration testing.

## 16. Design Decisions

- PostgreSQL is the primary relational database.
- UUID identifiers are used for core entities.
- User identities are separated from memberships.
- Platform and organisation roles are separated.
- Shared-schema multi-tenancy is used for the MVP.
- Composite foreign keys protect tenant integrity.
- Ticket history is append-only.
- Flyway manages schema evolution.
- AI and event-driven tables are deferred.

## 17. Validation

This document represents the proposed
database design.

The schema shall be refined during API
design and backend implementation.

All constraints, indexes and security
requirements shall be validated using
automated integration tests.
