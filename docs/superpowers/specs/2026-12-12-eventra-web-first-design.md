# EVENTRA Web-First Application Design

Date: 12 December 2026

## Intent

Build EVENTRA as a usable web application for SRC-managed event operations at UniKL MIIT. The web system must turn the approved documentation into working, testable flows while preserving the authority boundaries recorded in the decision register. Android remains a later companion client; this phase must prepare stable APIs for it without implementing or claiming the two Android-specific checkpoint use cases.

## Goals

- Deliver a separate React web client and Spring Boot REST API.
- Implement the confirmed web portions of the six EVENTRA modules in small end-to-end increments.
- Enforce permissions, state transitions and scope boundaries on the server.
- Preserve proposal revisions, task history, guide versions and inventory transactions instead of overwriting history.
- Support shared anonymous visitor QR check-in without creating visitor accounts or claiming verified physical footfall.
- Keep the backend ready for a later Android client through versioned JSON APIs.
- Produce automated tests and repeatable database migrations as features are added.

## Non-goals for this phase

- Android application, committee scanning on an Android device or Android equipment lookup.
- Formal university approval, signatures, budget approval, procurement or finance.
- Final business rules for proposal reviewers, physical equipment release, return closure, guide publication or SRC eligibility administration.
- Portfolio implementation until the proposed term-aware model is approved.
- Expanded event-day exceptions, offline synchronization, GPS, biometrics, AI planning or iOS.
- Claims that anonymous QR submissions represent unique visitors or verified physical presence.

## Constraints and source of truth

- Revised PRD, TRD, BSD, IPD and STP remain the product and test basis.
- Confirmed user amendments override candidate workflows.
- Unresolved authority rules remain configurable, provisional or disabled; they do not become accepted business behavior.
- Department Leader approval is implemented for inventory requests. Physical issue and return remain disabled until the responsible actors are confirmed.
- The project title remains unchanged.
- No Equipment Custodian role is introduced.

## Approaches considered

### Selected: separate React client and Spring Boot API

The React client owns browser routing, forms, tables and interaction states. Spring Boot owns authentication, authorization, validation, workflows, audit records and persistence. This gives a modern web experience and establishes the REST API required by the later Android client. The tradeoff is additional frontend tooling, cross-origin development configuration and more integration testing.

### Rejected: Spring MVC with Thymeleaf

This would be simpler to build and deploy, but it would not match the selected separate-frontend approach and would provide less direct preparation for the Android API client.

### Rejected: API-only first

This would accelerate backend modeling but would not produce the usable web application requested for the current phase.

## Technical architecture

### Repository layout

- `src/main/java/...`: Spring Boot API, organized by business feature.
- `src/main/resources/db/migration`: Flyway SQL migrations.
- `src/test/java/...`: backend unit, controller and integration tests.
- `frontend/`: React, TypeScript and Vite application.
- `frontend/src/features/`: feature-owned pages, components, API calls and tests.
- `frontend/src/app/`: routing, session state, shared layout and API client.

Backend packages are grouped by domain capability rather than one global controller/service/repository layer. Each feature exposes DTOs at the HTTP boundary and never serializes JPA entities directly.

### Backend

- Stable non-snapshot Spring Boot release compatible with Java 21.
- Spring Web MVC for versioned REST endpoints under `/api/v1`.
- Spring Security for authentication, CSRF protection and server-side authorization.
- Spring Data JPA for persistence.
- Flyway for schema migrations; `ddl-auto=validate` outside tests.
- MySQL for development and deployment.
- Jakarta Bean Validation for request validation.
- RFC 9457-style problem responses with stable application error codes.

### Frontend

- React with TypeScript.
- Vite for local development and production builds.
- React Router for route-level navigation and permission-aware sections.
- TanStack Query for server state, caching and mutation feedback.
- React Hook Form with schema validation for accessible forms.
- Vitest and React Testing Library for component and feature tests.
- Native CSS with a small token layer; no large component framework unless implementation evidence shows it saves more work than it adds.

### Authentication and browser security

The web client uses a server-managed session in a Secure, HttpOnly and SameSite cookie. The browser never stores a bearer token in local storage. State-changing requests include a CSRF token. Development uses the Vite proxy so the browser treats API calls as same-origin; production serves both applications behind one origin or reverse proxy. A separate token mechanism for Android is deferred to the Android phase.

Passwords use Spring Security's adaptive encoder. Login errors do not disclose whether an account exists. Session expiry, inactive accounts and insufficient permissions have distinct user-facing recovery paths while sharing safe server responses.

## Roles and authority model

- `SYSTEM_ADMIN`: account administration and technical configuration. This does not automatically confer institutional approval authority.
- `PROGRAM_DIRECTOR`: event organizer for assigned events.
- `HIGH_COMMITTEE`: event-scoped operational role with only explicitly granted capabilities.
- `DEPARTMENT_LEADER`: manages assigned event departments, members, tasks, attendance setup, borrowing decisions and reports.
- `COMMITTEE_MEMBER`: works on assigned tasks and submits borrowing requests.
- `VISITOR`: not an account role; anonymous access is limited to an enabled visitor check-in token.

Every protected decision checks both role and active resource assignment. UI visibility improves usability but never substitutes for backend authorization.

## Resolved first-release design calls

These choices keep the first web release implementable without presenting unresolved institutional rules as approved:

- **Administrator bootstrap:** On an empty database, the deployment may create one technical `SYSTEM_ADMIN` only when explicit bootstrap environment values are supplied. The account must change its temporary password at first sign-in. The administrator creates and resets other prototype accounts. Public registration, email delivery and self-service password recovery are deferred.
- **Event creation:** An eligible Program Director may create a `DRAFT` operational event independently of proposal approval. The event remains a planning container; this does not claim review, readiness or formal authorization. Any readiness transition stays disabled until confirmed.
- **Proposal attachments:** The first web release stores attachment metadata and an external or controlled reference only. Binary upload, malware scanning and managed file storage are deferred.
- **Committee templates:** Migration data provides one editable-in-development default template. Applying it creates an independent event copy. Template administration screens are later scope.
- **Appointments:** The Program Director appoints High Committee members and Department Leaders for the event. A Department Leader assigns Committee Members within their own department. High Committee delegation remains disabled until an explicit capability rule is approved.
- **Visitor submissions:** The public endpoint uses server-side rate limiting only. It does not create a browser fingerprint or claim deduplication. Prototype records contain synthetic data and remain until the test dataset is reset; production use is blocked until a raw-record retention period is approved.
- **Web milestone:** `Web Phase 1 Complete` means all seven web slices in this design are integrated and meet their tests. It is not labelled `60% complete`, because UC-13 and UC-21 still require the later Android client.

## Web navigation and experience

Authenticated users enter a persistent application shell with:

- Event switcher showing the currently selected event and assignment.
- Primary navigation for Dashboard, Proposals, Committee, Attendance, Inventory, Reports and Administration, filtered by capability.
- Page header showing event, department or system scope before the user acts.
- Status and error messages that describe the result and next action.

The visual language follows the existing documentation: dark forest green for primary structure, sage for positive or informational surfaces, cream backgrounds and restrained red for blocking warnings. All text and controls must meet practical WCAG 2.2 AA contrast, keyboard and focus requirements. Tables reflow to cards or controlled horizontal scrolling on narrow screens; important actions remain visible without relying on colour alone.

## Functional slices

### 1. Secure foundation and accounts

- Replace the snapshot project baseline with a stable Spring Boot build.
- Add database migrations, environment-based configuration and safe local defaults.
- Implement sign-in, sign-out, current-session lookup and protected React routes.
- Seed development-only demonstration accounts through an explicit profile, never production startup. Allow the one-time technical administrator bootstrap only through explicit deployment environment values on an empty database.
- Enforce inactive-account and assignment checks.

SRC eligibility administration remains provisional. The initial administrator can manage technical account state but the interface labels eligibility authority as unconfirmed.

### 2. Proposal records and revisions

- Create and edit a proposal draft.
- Capture title, objectives, dates, venue, attendance estimate, schedule summary, committee arrangement, budget summary and attachment metadata.
- Submit a new immutable revision without overwriting earlier content.
- Display a revision timeline and status history.
- Store attachment metadata and a controlled reference; binary file handling is not part of this phase.

Review comments, reviewer identities and outcome transitions are stored by the model but final review actions stay disabled or explicitly provisional until authority is confirmed.

### 3. Committee structure and tasks

- Apply a reusable committee template as an independent event copy.
- Assign High Committee, Department Leader and Committee Member users within the event.
- Create, assign and update tasks with one accountable assignee, optional collaborators, deadline, priority and status.
- Preserve material assignment, deadline and status changes in task history.
- Prevent cross-event and cross-department access.

The first release seeds one default committee template. The Program Director appoints High Committee members and Department Leaders; each Department Leader assigns Committee Members within their own department.

Department customization remains part of the final web scope but is not required for the revised 60% checkpoint.

### 4. Attendance and anonymous visitor check-in

- Generate and manage committee QR credential records through the web, ready for later Android scanning.
- Generate a shared anonymous visitor QR instance with open and close times.
- Serve a mobile-friendly public check-in page with event name, privacy notice and one check-in action.
- Store QR instance and timestamp without name, email, student number or phone number.
- Display results as `Visitor QR check-in submissions`, never unique visitors or physical footfall.
- Reject invalid, closed, revoked or throttled tokens without exposing private event information.
- Apply server-side rate limiting without browser fingerprinting or a unique-person claim. Prototype submissions are removed by test-data reset; production activation waits for an approved retention period.

Committee attendance scanning is not implemented in the web-first phase unless later approved as a temporary browser-camera workflow. The API contract and credential data are prepared for Android.

### 5. Inventory request and decision

- Manage inventory owners and countable item records with QR references.
- Submit event-linked borrowing requests.
- Allow only the assigned Department Leader to approve or reject a request.
- Prevent self-approval and cross-department decisions.
- Show inventory and request history.

Physical handover, issue, return and damaged/missing closure actions remain disabled until the responsible actors and prior High Committee step are confirmed. The web phase may display the pending boundary but must not simulate an approved actor.

### 6. Reporting and knowledge transfer

- Create a department report using event, department and task evidence.
- Propose a guide change from the report.
- Preserve the proposed content and source report.

Guide publication and creation of the next immutable published version remain disabled until the reviewer and publisher are confirmed. Historical binding is still enforced in the data model and tests.

## Data design

The revised BSD guides the schema. Initial migrations introduce identity, accounts, events, assignments and audit support. Later migrations add proposal revisions, committee copies, departments, tasks and history, QR instances and submissions, inventory requests and decisions, reports and guide-change proposals.

Identifiers exposed in URLs use non-sequential public IDs where token guessing creates risk. QR tokens are cryptographically random; only a hash is stored where the raw token is not needed again. Unique constraints protect proposal revision numbers, active assignments, committee credential scope and idempotent visitor submissions where an approved anti-abuse key is used.

Every transactional workflow records actor, time and outcome. Audit data must not contain passwords, session identifiers, raw QR secrets or unnecessary visitor data.

## API principles

- JSON endpoints are versioned under `/api/v1`.
- Request and response DTOs are explicit and validated.
- List endpoints are paginated and sorted with allowed fields only.
- Error responses contain HTTP status, stable code, readable message and field errors where applicable.
- State transitions use purpose-specific operations such as `/submit`, `/approve` and `/reject` instead of unrestricted entity replacement.
- Authorization is checked inside the application service handling the action.
- Optimistic locking or transaction-level protection is used where concurrent decisions could corrupt state.

## Testing strategy

Backend work follows test-first development:

- Domain and service tests for validation, transitions and authorization.
- MVC tests for HTTP contracts, CSRF, authentication and problem responses.
- Repository and migration integration tests against MySQL-compatible behavior.
- End-to-end API tests for each implemented use case.

Frontend work also follows test-first development:

- Component tests for form validation, loading, empty, success and error states.
- Route tests for signed-out, insufficient-permission and valid-assignment behavior.
- API contract fixtures generated from or checked against the backend OpenAPI document.
- A small browser smoke suite for login and the current vertical slice.

A use case is complete only when its positive path, main rejection path, authorization, persistent result, traceability and demonstration evidence are present. Web completion does not count UC-13 Android committee scanning or UC-21 Android equipment lookup as passed.

## Delivery sequence

1. Stabilize the build and create the React application shell.
2. Deliver authentication and event-scoped navigation.
3. Deliver proposal draft and immutable submission revision.
4. Deliver committee template, assignments and tasks.
5. Deliver anonymous visitor QR setup and public check-in.
6. Deliver inventory catalogue, request and Department Leader decision.
7. Deliver department report and guide-change proposal.
8. Run integrated authorization, usability, accessibility and deployment checks.
9. Add Android authentication, committee scanning and equipment lookup in a later separately approved phase.

Each slice must leave the application runnable and demonstrable. The database, backend endpoint, React page, permission checks and tests for that slice ship together.

Completing steps 1 through 8 is reported as `Web Phase 1 Complete`. The project is not reported as meeting the STP 60% checkpoint until the two selected Android use cases also pass their required evidence.

## Deployment model

Development runs Vite and Spring Boot separately, with Vite proxying `/api` to the backend. Production builds static React assets and deploys them behind the same origin as the API, either through a reverse proxy or a Spring-served static bundle selected during the hosting gate. Secrets and database credentials are provided through environment variables or approved secret configuration, never committed files.

## Decisions left to the builder

- Exact component file names and CSS organization within the stated feature boundaries.
- Choice of a small QR generation library after dependency and license review.
- Whether production static assets are served by Spring or a reverse proxy, after the hosting environment is inspected.
- Testcontainers versus an approved MySQL test service for integration tests, based on available Docker support.
- Exact pagination defaults and responsive breakpoints, provided they remain documented and accessible.

## Approval required before related features

- Proposal reviewer, accepted outcomes and readiness gate.
- Physical release actor, prior High Committee acceptance and owner evidence.
- Return acceptance and damaged or missing closure authority.
- Guide reviewer and publisher.
- SRC eligibility administrator.
- Visitor raw-record retention and optional duplicate-limiting key.
- Portfolio authority and model activation.

