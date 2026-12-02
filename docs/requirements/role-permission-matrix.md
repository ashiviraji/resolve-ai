
# ResolveAI - Role and Permission Matrix

## 1. Document Information

- Product: ResolveAI
- Version: 1.0
- Status: Draft
- Scope: Core MVP
- Security Model: Role-Based Access Control (RBAC)

## 2. Purpose

This document defines the roles, permissions,
resource ownership rules and tenant isolation
requirements for ResolveAI.

## 3. Supported Roles

| Role | Scope | Description |
|---|---|---|
| SUPER_ADMIN | Platform | Platform administration |
| ORG_ADMIN | Organisation | Organisation administration |
| SUPPORT_MANAGER | Organisation / Team | IT support management |
| SUPPORT_AGENT | Assigned resources | Ticket investigation and resolution |
| EMPLOYEE | Own resources | IT support requests |

## 4. Permission Legend

- Y: Permission granted within the applicable scope.
- N: Permission denied.
- Own: Resources owned or created by the user.
- Assigned: Resources assigned to the user.
- Team: Resources within managed support teams.
- Tenant: Resources within the user's organisation.

## 5. Platform Management

| Permission | SUPER_ADMIN | ORG_ADMIN | SUPPORT_MANAGER | SUPPORT_AGENT | EMPLOYEE |
|---|---|---|---|---|---|
| View registered organisations | Y | N | N | N | N |
| Activate organisation | Y | N | N | N | N |
| Deactivate organisation | Y | N | N | N | N |
| View platform metrics | Y | N | N | N | N |
| Manage platform settings | Y | N | N | N | N |

## 6. Organisation Management

| Permission | SUPER_ADMIN | ORG_ADMIN | SUPPORT_MANAGER | SUPPORT_AGENT | EMPLOYEE |
|---|---|---|---|---|---|
| View organisation details | Y | Tenant | Tenant | Tenant | Tenant |
| Update organisation details | N | Tenant | N | N | N |
| Manage departments | N | Tenant | N | N | N |
| View organisation users | N | Tenant | Team | N | N |
| Invite users | N | Tenant | N | N | N |
| Assign organisation roles | N | Tenant | N | N | N |
| Deactivate users | N | Tenant | N | N | N |
| Create support teams | N | Tenant | N | N | N |
| Manage team membership | N | Tenant | N | N | N |
| View support teams | N | Tenant | Team | Own membership | N |

## 7. Ticket Management

| Permission | SUPER_ADMIN | ORG_ADMIN | SUPPORT_MANAGER | SUPPORT_AGENT | EMPLOYEE |
|---|---|---|---|---|---|
| Create ticket | N | Y | Y | Y | Y |
| View tickets | N | Tenant | Team | Assigned / Own | Own |
| Search tickets | N | Tenant | Team | Assigned / Own | Own |
| Assign ticket | N | Tenant | Team | N | N |
| Reassign ticket | N | Tenant | Team | N | N |
| Update priority | N | Tenant | Team | N | N |
| Update operational status | N | Tenant | Team | Assigned | N |
| Add comments | N | Tenant | Team | Assigned / Own | Own |
| Resolve ticket | N | Tenant | Team | Assigned | N |
| Confirm resolution | N | Own | Own | Own | Own |
| Reopen resolved ticket | N | Tenant | Team / Own | Assigned / Own | Own |
| View ticket history | N | Tenant | Team | Assigned / Own | Own |
| Permanently delete ticket | N | N | N | N | N |

## 8. Dashboard Permissions

| Permission | SUPER_ADMIN | ORG_ADMIN | SUPPORT_MANAGER | SUPPORT_AGENT | EMPLOYEE |
|---|---|---|---|---|---|
| Platform dashboard | Y | N | N | N | N |
| Organisation dashboard | N | Tenant | N | N | N |
| Team dashboard | N | Tenant | Team | N | N |
| Assigned ticket dashboard | N | N | N | Assigned | N |
| Personal ticket dashboard | N | Own | Own | Own | Own |

## 9. Permission Identifiers

Permissions shall have stable identifiers.

### Platform

- platform:organisation:read
- platform:organisation:activate
- platform:organisation:deactivate
- platform:metrics:read

### Organisation

- organisation:read
- organisation:update
- department:manage
- user:read
- user:invite
- user:role:assign
- user:deactivate
- team:create
- team:manage
- team:read

### Ticket

- ticket:create
- ticket:read
- ticket:search
- ticket:assign
- ticket:priority:update
- ticket:status:update
- ticket:comment:create
- ticket:resolve
- ticket:close
- ticket:reopen
- ticket:history:read

### Dashboard

- dashboard:platform:read
- dashboard:organisation:read
- dashboard:team:read
- dashboard:personal:read

## 10. Tenant Isolation Rules

- Every tenant-scoped resource shall have an
  organisation identifier.

- The authenticated user's active organisation
  membership shall be validated on every
  tenant-scoped request.

- Tenant identifiers supplied by clients shall
  not be trusted without server-side validation.

- Database queries shall enforce tenant scope.

- Resource ownership and assignment shall be
  validated before performing protected operations.

- Cross-tenant access shall be denied.

- Search results, dashboard metrics and future
  AI knowledge retrieval shall respect tenant scope.

- Platform administrators shall not automatically
  receive access to tenant business data.

## 11. Authorisation Rules

- Access shall be denied by default.

- Permissions shall be enforced on the backend.

- Frontend visibility controls shall not replace
  backend authorisation.

- Users shall not elevate their own privileges.

- Organisation administrators shall not assign
  SUPER_ADMIN privileges.

- The last active organisation administrator
  shall not be deactivated or demoted without
  transferring administrative responsibility.

- Disabled users and deactivated organisations
  shall be denied protected operations.

- Role changes shall take effect on subsequent
  protected requests.

- Sensitive administrative operations shall
  be recorded in security audit logs.

## 12. Proposed Spring Security Implementation

- Spring Security
- JWT access tokens
- Secure refresh token rotation
- Method-level authorisation
- Custom permission evaluation
- Tenant context resolution
- Resource ownership validation
- Centralised access-denied handling

JWT claims shall not be the sole source of
authorisation for permissions that may change
during an active session.

## 13. HTTP Security Responses

| Status | Meaning |
|---|---|
| 401 Unauthorized | Missing or invalid authentication |
| 403 Forbidden | Authenticated but insufficient permissions |
| 404 Not Found | Resource unavailable or outside accessible scope |

## 14. Security Test Scenarios

| ID | Scenario | Expected Result |
|---|---|---|
| SEC-001 | Unauthenticated protected request | 401 |
| SEC-002 | Employee attempts to assign ticket | 403 |
| SEC-003 | Agent accesses another agent's ticket that they do not own | Denied |
| SEC-004 | User accesses another tenant's ticket | 404 |
| SEC-005 | Organisation admin assigns SUPER_ADMIN | Denied |
| SEC-006 | Disabled user accesses protected API | Denied |
| SEC-007 | Deactivated organisation accesses protected API | Denied |
| SEC-008 | Employee modifies another employee's ticket | Denied |
| SEC-009 | Manager assigns agent from another organisation | Denied |
| SEC-010 | Dashboard contains another tenant's data | Test failure |
| SEC-011 | User attempts self-privilege escalation | Denied |
| SEC-012 | Platform admin reads tenant tickets without permission | Denied |
| SEC-013 | User accesses resource after permission removal | Denied |
| SEC-014 | Last organisation admin is deactivated | Denied |

## 15. Future Security Enhancements

- Multi-factor authentication.
- Single sign-on using OAuth 2.0 and OpenID Connect.
- Fine-grained permission management.
- Advanced security audit reporting.
- AI-specific access control.
- Tenant-aware vector database retrieval.
- Human approval for sensitive AI actions.

## 16. Design Decisions

The MVP uses predefined roles combined with
resource ownership, team membership and tenant
validation.

Custom organisation-defined roles are deferred
to a future release.

The permission matrix shall be reviewed during
API design and validated through automated
security integration tests.
