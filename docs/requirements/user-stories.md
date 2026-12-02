
# ResolveAI - User Stories and Acceptance Criteria

## 1. Document Information

- Product: ResolveAI
- Version: 1.0
- Status: Draft
- Scope: Core MVP
- Methodology: Agile
- References:
  - PRD.md
  - functional-requirements.md
  - non-functional-requirements.md

## 2. User Story Format

As a [user role],
I want [functionality],
So that [business value].

Acceptance criteria follow the Given-When-Then format.

## 3. EPIC-01: Authentication and Security

### US-AUTH-001: Organisation Registration

As an organisation administrator,
I want to register my organisation,
So that my employees can use ResolveAI.

Priority: Must Have
Reference: FR-AUTH-001

Acceptance Criteria:

- Given valid organisation and administrator details,
  when registration is submitted,
  then an organisation and administrator account
  shall be created.

- Given an email address already in use,
  when registration is submitted,
  then the system shall reject the duplicate registration.

- Given invalid registration details,
  when registration is submitted,
  then validation errors shall be displayed.

### US-AUTH-002: User Login

As a registered user,
I want to log in securely,
So that I can access authorised features.

Priority: Must Have
References: FR-AUTH-002, FR-AUTH-003, FR-AUTH-008

Acceptance Criteria:

- Given valid credentials and an active account,
  when the user logs in,
  then authentication shall succeed.

- Given invalid credentials,
  when the user logs in,
  then authentication shall fail.

- Given a disabled account,
  when login is attempted,
  then access shall be denied.

### US-AUTH-003: Session Management

As an authenticated user,
I want my session to be managed securely,
So that I can continue using the application safely.

Priority: Must Have
References: FR-AUTH-004, FR-AUTH-006

Acceptance Criteria:

- Given a valid refresh token,
  when a token refresh is requested,
  then new tokens shall be issued and the previous
  refresh token shall be invalidated.

- Given an expired or revoked refresh token,
  when a refresh is requested,
  then the request shall be rejected.

- Given an authenticated session,
  when the user logs out,
  then the associated refresh token shall be revoked.

### US-AUTH-004: Role-Based Access

As an organisation administrator,
I want users to access only permitted features,
So that sensitive operations remain protected.

Priority: Must Have
Reference: FR-AUTH-005

Acceptance Criteria:

- Given a user with the required permission,
  when a protected operation is requested,
  then access shall be granted.

- Given an authenticated user without permission,
  when a protected operation is requested,
  then access shall be denied.

- Given a user from another organisation,
  when a tenant-scoped resource is requested,
  then access shall be denied without exposing
  the resource details.

### US-AUTH-005: Password Reset

As a registered user,
I want to reset my forgotten password,
So that I can recover access to my account.

Priority: Should Have
Reference: FR-AUTH-007

Acceptance Criteria:

- Password reset requests shall return a generic
  confirmation without revealing account existence.

- Reset tokens shall be time-limited and single-use.

- Expired or invalid reset tokens shall be rejected.

## 4. EPIC-02: Organisation Management

### US-ORG-001: Manage Organisation Details

As an organisation administrator,
I want to update my organisation details,
So that organisational information remains accurate.

Priority: Must Have
Reference: FR-ORG-002

Acceptance Criteria:

- Authorised administrators can update organisation details.
- Invalid organisation details shall be rejected.
- Administrators cannot modify another organisation.

### US-ORG-002: Tenant Data Isolation

As an organisation administrator,
I want my organisation's data to remain isolated,
So that confidential information is protected.

Priority: Must Have
References: FR-ORG-001, FR-ORG-003

Acceptance Criteria:

- Users shall access only authorised tenant resources.
- Cross-tenant resource requests shall be rejected.
- Ticket searches and dashboard results shall be
  restricted to the authorised organisation.

### US-ORG-003: Manage Organisation Status

As a platform administrator,
I want to activate or deactivate organisations,
So that I can manage platform access.

Priority: Must Have
Reference: FR-ORG-004

Acceptance Criteria:

- Only platform administrators can change organisation status.
- Deactivated organisations cannot perform normal operations.
- Historical organisation data shall be retained.

## 5. EPIC-03: User and Team Management

### US-USER-001: Invite Employees

As an organisation administrator,
I want to invite employees,
So that they can access ResolveAI.

Priority: Must Have
Reference: FR-USER-001

Acceptance Criteria:

- Administrators can create employee invitations.
- Invitations shall belong to the correct organisation.
- Invitation tokens shall expire and be single-use.
- Duplicate active memberships shall be prevented.

### US-USER-002: Assign User Roles

As an organisation administrator,
I want to assign permitted roles,
So that employees receive appropriate permissions.

Priority: Must Have
Reference: FR-USER-002

Acceptance Criteria:

- Administrators can assign authorised organisation roles.
- Organisation administrators cannot assign SUPER_ADMIN.
- Users cannot elevate their own privileges.
- Cross-tenant role assignments shall be rejected.

### US-USER-003: Manage Support Teams

As an organisation administrator,
I want to create and manage support teams,
So that tickets can be assigned efficiently.

Priority: Must Have
References: FR-USER-003, FR-USER-004

Acceptance Criteria:

- Administrators can create support teams.
- Support agents can be assigned to teams.
- Team members must belong to the same organisation.

### US-USER-004: Deactivate Users

As an organisation administrator,
I want to deactivate user accounts,
So that former employees cannot access the platform.

Priority: Must Have
Reference: FR-USER-006

Acceptance Criteria:

- Deactivated users shall be denied protected operations.
- Existing refresh tokens shall be revoked.
- Historical ticket records shall remain available.

## 6. EPIC-04: Ticket Management

### US-TKT-001: Create Support Ticket

As an employee,
I want to create a support ticket,
So that I can report an IT issue.

Priority: Must Have
References: FR-TKT-001, FR-TKT-002, FR-TKT-003

Acceptance Criteria:

- Given valid ticket details,
  when the employee submits a ticket,
  then a ticket shall be created with a unique reference.

- New tickets shall have OPEN status.

- New tickets shall default to MEDIUM priority.

- Missing required fields shall produce validation errors.

- The ticket shall belong to the employee's organisation.

### US-TKT-002: View and Search Tickets

As an employee,
I want to view and search my support tickets,
So that I can track their progress.

Priority: Must Have
References: FR-TKT-008, FR-TKT-010, FR-TKT-013

Acceptance Criteria:

- Employees shall view only their own tickets.
- Ticket listings shall support pagination.
- Users can filter accessible tickets by status and priority.
- Unauthorised tickets shall not appear in search results.

### US-TKT-003: Assign Tickets

As a support manager,
I want to assign tickets to support agents,
So that incidents can be investigated efficiently.

Priority: Must Have
Reference: FR-TKT-005

Acceptance Criteria:

- Managers can assign tickets within their managed scope.
- Assigned agents must belong to the same organisation.
- Assigned agents must belong to the selected support team.
- Initial assignment shall update OPEN tickets to ASSIGNED.
- Assignment changes shall be recorded.

### US-TKT-004: Update Ticket Status

As a support agent,
I want to update ticket status,
So that users can track resolution progress.

Priority: Must Have
References: FR-TKT-006, FR-TKT-009

Acceptance Criteria:

- Agents can update tickets assigned to them.
- Only valid status transitions shall be accepted.
- Invalid transitions shall be rejected.
- Status changes shall record the actor and timestamp.

### US-TKT-005: Add Ticket Comments

As an authorised ticket participant,
I want to add comments,
So that I can communicate about the reported issue.

Priority: Must Have
Reference: FR-TKT-007

Acceptance Criteria:

- Authorised participants can add non-empty comments.
- Comments shall record their author and creation time.
- Unauthorised users cannot access or create comments.

### US-TKT-006: Resolve Tickets

As a support agent,
I want to resolve assigned tickets,
So that completed incidents are recorded.

Priority: Must Have
Reference: FR-TKT-006

Acceptance Criteria:

- Resolution notes shall be mandatory.
- Valid resolution requests shall set status to RESOLVED.
- Resolution details shall be recorded in ticket history.
- Unauthorised resolution requests shall be rejected.

### US-TKT-007: Close and Reopen Tickets

As an employee,
I want to confirm or reopen a resolved ticket,
So that unresolved issues can receive further support.

Priority: Should Have
Reference: FR-TKT-012

Acceptance Criteria:

- Employees can confirm resolution of their own tickets.
- Confirmed tickets shall transition to CLOSED.
- Authorised users can reopen RESOLVED tickets.
- Reopening shall require a reason.
- Reopening shall be recorded in ticket history.

### US-TKT-008: Manage Ticket Priority

As a support manager,
I want to update ticket priority,
So that urgent incidents receive appropriate attention.

Priority: Must Have
Reference: FR-TKT-004

Acceptance Criteria:

- Supported priorities are LOW, MEDIUM, HIGH and CRITICAL.
- Only authorised users can change priority.
- Invalid priority values shall be rejected.

### US-TKT-009: View Ticket History

As an authorised ticket participant,
I want to view ticket history,
So that I can understand previous changes.

Priority: Must Have
Reference: FR-TKT-009

Acceptance Criteria:

- Ticket history shall display recorded status changes.
- History entries shall include actor and timestamp.
- Normal users cannot modify historical entries.

## 7. EPIC-05: Dashboard

### US-DASH-001: View Dashboard Metrics

As a support manager,
I want to view ticket statistics,
So that I can monitor support operations.

Priority: Must Have
References: FR-DASH-001, FR-DASH-002, FR-DASH-003

Acceptance Criteria:

- The dashboard shall display total accessible tickets.
- Tickets shall be grouped by status and priority.
- Metrics shall respect organisation and role permissions.
- Empty datasets shall display zero values.

### US-DASH-002: View Recent Activities

As an authorised user,
I want to view recent ticket activities,
So that I can monitor relevant updates.

Priority: Must Have
References: FR-DASH-004, FR-DASH-006

Acceptance Criteria:

- Recent activities shall be displayed chronologically.
- Activities shall respect user permissions.
- Cross-tenant activities shall never be displayed.

## 8. Future Release Stories

Release 2.0:

- Manage knowledge-base articles.
- Upload and index technical documents.
- Ask questions through the RAG assistant.
- Receive AI-generated ticket classifications.
- Receive recommended troubleshooting steps.
- Configure automated workflows.
- Approve sensitive AI-generated actions.

Release 3.0:

- Configure SLA policies.
- Escalate overdue tickets.
- Receive event-driven notifications.
- Manage subscription plans.
- View advanced analytics.

## 9. Definition of Done

A user story is complete when:

- Acceptance criteria are satisfied.
- Business logic is implemented.
- Unit and integration tests pass.
- Authorisation and tenant isolation are verified.
- API documentation is updated where applicable.
- Changes are reviewed and merged into main.

## 10. Scope Notes

This document defines the initial core MVP backlog.

Optional requirements such as attachments, departments,
profile editing and dashboard date filters will receive
additional stories before implementation.

Acceptance criteria will be refined during sprint planning
and technical design.
