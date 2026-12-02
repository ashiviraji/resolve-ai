
# ResolveAI - REST API Specification

## 1. Document Information

- Product: ResolveAI
- API Version: v1
- Document Version: 1.0
- Status: Draft
- API Style: REST
- Backend: Spring Boot
- Data Format: JSON
- Scope: Core MVP

## 2. API Design Objectives

- Provide consistent RESTful endpoints.
- Enforce authentication and authorisation.
- Maintain strict tenant isolation.
- Support frontend and backend separation.
- Provide standardised error responses.
- Support pagination, filtering and sorting.
- Maintain backward compatibility.
- Enable future AI and workflow integrations.

## 3. Base URL

Local development:

http://localhost:8080/api/v1

Production:

To be defined during deployment.

All production API communication shall use HTTPS.

## 4. API Naming Conventions

- Resource names shall use plural nouns.
- URL paths shall use lowercase letters.
- Multi-word resources shall use kebab-case.
- JSON properties shall use camelCase.
- Resource identifiers shall use UUID.
- Timestamps shall use ISO 8601.
- API versions shall appear in the URL.

Examples:

GET /api/v1/organisations
GET /api/v1/organisations/{orgId}/tickets

## 5. HTTP Methods

| Method | Purpose |
|---|---|
| GET | Retrieve resources |
| POST | Create resources or execute commands |
| PUT | Replace a resource |
| PATCH | Partially update a resource |
| DELETE | Remove a resource or association |

GET requests shall not modify business state.

## 6. Authentication and Authorisation

Protected endpoints require an access token.

Authorization: Bearer <access_token>

The authentication mechanism shall use:

- Short-lived JWT access tokens.
- Secure refresh tokens.
- Refresh token rotation.
- Refresh token reuse detection.
- Password hashing.
- Role-based access control.

Refresh tokens for browser clients should be
transported using Secure, HttpOnly cookies.

Cookie-based authentication endpoints shall
implement appropriate CSRF protections.

The server shall validate:

- Token signature.
- Token expiration.
- Token issuer and audience.
- User account status.
- Organisation membership status.
- Required permissions.
- Resource ownership.

Authentication alone shall not grant
access to organisation resources.

## 7. Tenant Isolation

Tenant-scoped endpoints shall use:

/api/v1/organisations/{orgId}/...

The organisation identifier in the URL
shall not be trusted without validation.

The backend shall verify that:

- The authenticated user belongs to the organisation.
- The membership is active.
- The organisation is active.
- The user has the required permissions.
- The requested resource belongs to the organisation.

All tenant-scoped database queries shall
include the validated organisation identifier.

Platform-level administrative operations
shall require explicit platform permissions.

## 8. Authentication APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | /auth/register | Register an organisation and initial administrator |
| POST | /auth/login | Authenticate a user |
| POST | /auth/refresh | Rotate refresh token |
| POST | /auth/logout | Revoke current session |
| POST | /auth/logout-all | Revoke all user sessions |
| POST | /auth/forgot-password | Request password reset |
| POST | /auth/reset-password | Reset password |
| GET | /auth/me | Retrieve authenticated user context |

Password reset endpoints shall use
time-limited, single-use tokens.

Password reset token persistence shall be
defined before implementation.

### 8.1 Registration Request

POST /api/v1/auth/register

```json
{
  "organisationName": "Acme Technologies",
  "organisationSlug": "acme-technologies",
  "firstName": "John",
  "lastName": "Smith",
  "email": "john@example.com",
  "password": "ExamplePassword123!"
}
```

Expected response: HTTP 201 Created

Organisation registration and initial
administrator creation shall be transactional.

### 8.2 Login Request

POST /api/v1/auth/login

```json
{
  "email": "john@example.com",
  "password": "ExamplePassword123!"
}
```

### 8.3 Login Response

HTTP 200 OK

```json
{
  "accessToken": "<jwt_access_token>",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "firstName": "John",
    "lastName": "Smith",
    "email": "john@example.com"
  }
}
```

The access token lifetime shown is illustrative.

The refresh token shall not be exposed
in the browser response body.

## 9. User Profile APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | /users/me | Retrieve current profile |
| PATCH | /users/me | Update current profile |
| POST | /users/me/change-password | Change password |
| GET | /users/me/organisations | List accessible organisations |

Users shall only modify permitted
profile attributes.

Role assignments and account status
shall not be editable through profile APIs.

## 10. Organisation APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | /organisations | List organisations (platform admin) |
| GET | /organisations/{orgId} | Retrieve organisation |
| PATCH | /organisations/{orgId} | Update organisation |
| POST | /organisations/{orgId}/deactivate | Deactivate organisation |
| POST | /organisations/{orgId}/activate | Activate organisation |

Organisation activation and deactivation
shall require platform-level permissions.

Organisation administrators shall only
manage their authorised organisation.

## 11. Organisation Membership APIs

Base path:

/organisations/{orgId}/members

| Method | Endpoint | Description |
|---|---|---|
| GET | /members | List organisation members |
| GET | /members/{memberId} | Retrieve membership |
| PATCH | /members/{memberId} | Update membership details |
| PUT | /members/{memberId}/roles | Replace role assignments |
| POST | /members/{memberId}/deactivate | Deactivate membership |
| POST | /members/{memberId}/activate | Activate membership |

Endpoints in this section are relative
to /organisations/{orgId}.

Only authorised administrators shall
manage membership roles.

Organisation administrators shall not
assign platform-level roles.

The system shall prevent removal of
the final active organisation administrator.

## 12. Department APIs

Base path:

/organisations/{orgId}/departments

| Method | Relative Path | Description |
|---|---|---|
| GET | / | List departments |
| POST | / | Create department |
| GET | /{departmentId} | Retrieve department |
| PATCH | /{departmentId} | Update department |
| POST | /{departmentId}/deactivate | Deactivate department |

Department names shall be unique
within an organisation.

## 13. Support Team APIs

Base path:

/organisations/{orgId}/teams

| Method | Relative Path | Description |
|---|---|---|
| GET | / | List support teams |
| POST | / | Create support team |
| GET | /{teamId} | Retrieve support team |
| PATCH | /{teamId} | Update support team |
| GET | /{teamId}/members | List team members |
| POST | /{teamId}/members | Add team member |
| DELETE | /{teamId}/members/{memberId} | Remove team member |
| POST | /{teamId}/deactivate | Deactivate support team |

Team members shall belong to
the same organisation.

Team membership shall require
appropriate support permissions.

## 14. Invitation APIs

Base path:

/organisations/{orgId}/invitations

| Method | Relative Path | Description |
|---|---|---|
| GET | / | List invitations |
| POST | / | Create invitation |
| POST | /{invitationId}/resend | Resend invitation |
| POST | /{invitationId}/revoke | Revoke invitation |

Public invitation acceptance:

POST /auth/invitations/accept

Invitation tokens shall be:

- Securely generated.
- Stored as hashes.
- Time-limited.
- Single-use.

Resending an invitation shall invalidate
the previous token.

## 15. Ticket Management APIs

Base path:

/organisations/{orgId}/tickets

| Method | Relative Path | Description |
|---|---|---|
| POST | / | Create ticket |
| GET | / | List authorised tickets |
| GET | /{ticketId} | Retrieve ticket |
| PATCH | /{ticketId} | Update permitted ticket fields |
| POST | /{ticketId}/assign | Assign or reassign ticket |
| POST | /{ticketId}/transitions | Change ticket status |
| GET | /{ticketId}/comments | Retrieve comments |
| POST | /{ticketId}/comments | Add comment |
| GET | /{ticketId}/history | Retrieve ticket history |

### 15.1 Create Ticket

POST /organisations/{orgId}/tickets

```json
{
  "title": "Unable to connect to VPN",
  "description": "VPN connection fails when working remotely.",
  "category": "NETWORK",
  "priority": "MEDIUM"
}
```

The requester shall be derived from
the authenticated membership.

The client shall not supply requesterId
or override the organisation context.

### 15.2 Create Ticket Response

HTTP 201 Created

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440001",
  "ticketNumber": "TKT-000001",
  "title": "Unable to connect to VPN",
  "description": "VPN connection fails when working remotely.",
  "category": "NETWORK",
  "priority": "MEDIUM",
  "status": "OPEN",
  "assignedTo": null,
  "version": 0,
  "createdAt": "2026-12-02T01:00:00Z"
}
```

The Location response header shall
identify the newly created resource.

Ticket creation and initial history
recording shall be transactional.

### 15.3 Ticket Assignment

POST /organisations/{orgId}/tickets/{ticketId}/assign

```json
{
  "assigneeId": "550e8400-e29b-41d4-a716-446655440002",
  "teamId": "550e8400-e29b-41d4-a716-446655440003",
  "version": 0
}
```

The backend shall validate:

- Assignee membership.
- Support team membership.
- Organisation ownership.
- Assignment permissions.
- Current ticket status.
- Ticket version.

Initial assignment shall transition
the ticket to ASSIGNED.

### 15.4 Ticket Status Transition

POST /organisations/{orgId}/tickets/{ticketId}/transitions

```json
{
  "targetStatus": "IN_PROGRESS",
  "reason": "Investigation started",
  "version": 1
}
```

Resolution example:

```json
{
  "targetStatus": "RESOLVED",
  "resolutionNotes": "Updated VPN configuration.",
  "version": 2
}
```

Invalid state transitions shall
be rejected with HTTP 409 Conflict.

Resolution requires resolution notes.

Reopening requires a reason.

Every successful transition shall
create a ticket history record.

### 15.5 Ticket Comments

POST /organisations/{orgId}/tickets/{ticketId}/comments

```json
{
  "content": "The VPN issue is currently under investigation."
}
```

The comment author shall be derived
from the authenticated membership.

Only authorised ticket participants
shall access ticket comments.

## 16. Dashboard APIs

Base path:

/organisations/{orgId}/dashboard

| Method | Relative Path | Description |
|---|---|---|
| GET | /summary | Retrieve ticket summary |
| GET | /ticket-status | Retrieve status distribution |
| GET | /ticket-priority | Retrieve priority distribution |
| GET | /team-workload | Retrieve team workload |

Dashboard results shall respect
the authenticated user's access scope.

Employees shall only receive
metrics for their authorised tickets.

## 17. Audit Log APIs

Base path:

/organisations/{orgId}/audit-logs

| Method | Relative Path | Description |
|---|---|---|
| GET | / | List authorised audit events |
| GET | /{auditId} | Retrieve audit event |

Audit records shall be read-only
through normal application APIs.

Sensitive credentials and tokens
shall never appear in audit responses.

## 18. Pagination, Filtering and Sorting

Example:

GET /organisations/{orgId}/tickets?page=0&size=20&status=OPEN&priority=HIGH&sort=createdAt,desc

Default pagination:

- page: 0
- size: 20
- Maximum page size: 100

Example response:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0
}
```

Allowed ticket filters:

- status
- priority
- category
- assignedTo
- requesterId
- teamId
- createdFrom
- createdTo

Supported sorting fields shall
be explicitly allowlisted.

Pagination shall use stable ordering
with a unique identifier as a tie-breaker.

Filtering shall not bypass authorisation.

## 19. HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Successful request |
| 201 | Resource created |
| 204 | Successful request without response body |
| 400 | Invalid request or validation failure |
| 401 | Missing or invalid authentication |
| 403 | Insufficient permissions |
| 404 | Resource not found or inaccessible |
| 409 | Business or concurrency conflict |
| 429 | Rate limit exceeded |
| 500 | Unexpected server error |
| 503 | Service temporarily unavailable |

Cross-tenant resource lookups shall
return a consistent response without
revealing protected resource existence.

## 20. Standard Error Response

The API shall follow RFC 9457 Problem Details.

Content-Type: application/problem+json

```json
{
  "type": "about:blank",
  "title": "Validation Failed",
  "status": 400,
  "detail": "One or more request fields are invalid.",
  "instance": "/api/v1/organisations/example/tickets",
  "errorCode": "VALIDATION_ERROR",
  "correlationId": "req-123456",
  "errors": [
    {
      "field": "title",
      "message": "Title must not be blank."
    }
  ]
}
```

Proposed application error codes:

- VALIDATION_ERROR
- AUTHENTICATION_FAILED
- ACCESS_DENIED
- RESOURCE_NOT_FOUND
- DUPLICATE_RESOURCE
- INVALID_STATUS_TRANSITION
- CONCURRENT_MODIFICATION
- RATE_LIMIT_EXCEEDED
- INTERNAL_SERVER_ERROR

Internal stack traces shall not
be exposed to API consumers.

## 21. Request Validation

Jakarta Bean Validation shall
validate request DTOs.

Validation rules shall include:

- Required fields.
- Email format.
- String length restrictions.
- Supported enumeration values.
- UUID format.
- Pagination boundaries.
- Business-specific constraints.

Database entities shall not be
directly exposed as API responses.

Separate request and response DTOs
shall be used.

## 22. Concurrency Control

Mutable ticket operations shall
include the expected resource version.

The backend shall compare the
expected version with the current version.

JPA optimistic locking shall protect
against concurrent database updates.

Conflicting operations shall return
HTTP 409 Conflict.

Clients shall retrieve the latest
resource before retrying a conflicting update.

## 23. Idempotency

Retry-sensitive operations shall
support idempotency where required.

Future implementation may use:

Idempotency-Key: <unique-request-key>

Idempotency records shall be scoped
to the authenticated actor and tenant.

Duplicate requests with conflicting
payloads shall be rejected.

Idempotency persistence and expiry
shall be designed before implementation.

## 24. API Security

Security controls shall include:

- HTTPS in production.
- JWT authentication.
- Role-based access control.
- Resource-level authorisation.
- Tenant isolation.
- Request validation.
- Secure password hashing.
- Refresh token rotation.
- Restricted CORS configuration.
- Appropriate CSRF protection.
- Rate limiting.
- Sensitive data redaction.

The API shall not expose:

- Password hashes.
- Raw refresh tokens.
- Invitation token hashes.
- Internal exception details.
- Other organisations' resources.

## 25. API Observability

Each request shall have a correlation ID.

Logs shall include appropriate:

- Correlation identifier.
- HTTP method.
- Endpoint.
- Response status.
- Request duration.
- Organisation context where appropriate.

Passwords, credentials and sensitive
request payloads shall not be logged.

Spring Boot Actuator shall provide
controlled health and metrics endpoints.

## 26. API Documentation

OpenAPI shall document:

- Available endpoints.
- Request schemas.
- Response schemas.
- Authentication requirements.
- Validation constraints.
- Error responses.
- Example requests and responses.

Proposed development endpoints:

- /swagger-ui/index.html
- /v3/api-docs

Production access to API documentation
shall be restricted where appropriate.

## 27. API Testing Strategy

Testing shall include:

- Controller unit tests.
- Service unit tests.
- Repository integration tests.
- Authentication tests.
- Role-based authorisation tests.
- Cross-tenant access tests.
- Request validation tests.
- Pagination and filtering tests.
- Ticket lifecycle tests.
- Concurrent update tests.
- API contract tests.

Proposed testing tools:

- JUnit 5
- Mockito
- MockMvc
- Testcontainers
- REST Assured

## 28. Future AI APIs

Planned for a later release:

POST /organisations/{orgId}/ai/chat
POST /organisations/{orgId}/ai/classify-ticket
POST /organisations/{orgId}/ai/suggest-resolution

Future AI endpoints shall enforce
the same tenant isolation requirements.

AI-generated recommendations shall
not automatically execute privileged
operations without appropriate controls.

## 29. Future Workflow APIs

Planned for a later release:

GET /organisations/{orgId}/workflows
POST /organisations/{orgId}/workflows
POST /organisations/{orgId}/workflows/{workflowId}/execute
GET /organisations/{orgId}/workflow-executions

Workflow execution shall support
authorisation, auditability and
appropriate human approval controls.

## 30. Definition of Done

- Endpoints align with functional requirements.
- Request and response contracts are documented.
- Authentication requirements are defined.
- Role permissions are validated.
- Tenant isolation is enforced.
- Error responses are consistent.
- OpenAPI documentation is generated.
- Automated API tests pass.
- Security tests pass.
- API changes are reviewed.

## 31. Design Status

This document defines the proposed
ResolveAI API contract.

Endpoint contracts shall be refined
during implementation.

API implementation and automated
validation are currently pending.
