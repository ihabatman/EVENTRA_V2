# EVENTRA Web Phase 1 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a working React and Spring Boot EVENTRA web application covering the seven approved web slices without claiming the deferred Android use cases.

**Architecture:** A React TypeScript client calls a versioned Spring Boot REST API. Spring Security sessions, feature-scoped services, Flyway migrations and MySQL persistence keep authorization and history rules on the server. Each task delivers a tested vertical slice across database, API and browser UI.

**Tech Stack:** Java 21, Spring Boot 4.1.1, Maven, Spring Security, Spring Data JPA, Flyway, MySQL 8.4, React, TypeScript, Vite, React Router, TanStack Query, React Hook Form, Vitest and React Testing Library.

**Spec:** `docs/superpowers/specs/2026-12-12-eventra-web-first-design.md`

## Global Constraints

- Use Java 21 and a stable, non-snapshot Spring Boot release.
- Keep the React frontend in `frontend/`; do not add Android code in this plan.
- Expose DTOs under `/api/v1`; never serialize JPA entities directly.
- Use server-managed HttpOnly session cookies and CSRF protection; never store bearer tokens in browser local storage.
- Enforce authorization in application services as well as HTTP routing.
- Use Flyway migrations and `ddl-auto=validate`; do not use automatic schema update.
- Preserve proposal revisions, task history and business decisions as append-only history where specified.
- Keep proposal review, physical release/return, guide publication, SRC eligibility authority, portfolio and event-day exceptions provisional or disabled.
- Label visitor results `Visitor QR check-in submissions`; do not claim uniqueness or physical presence.
- No real passwords, tokens or student/visitor data in source, migrations, fixtures or screenshots.
- The current folder is not a Git repository. Perform the listed verification gates; commit steps begin only if repository metadata is later provided or initialized with user approval.

## Review Focus

1. Cross-event and cross-department identifiers must return a safe denial without revealing another event's data; Task 4 and every later slice test this.
2. Concurrent or repeated submissions must not duplicate immutable revisions, visitor decisions or inventory approvals; Tasks 5, 7 and 8 test idempotency and constraints.
3. Expired sessions and CSRF failures must preserve unsaved form data where practical and show a recovery action; Tasks 2 and 3 test this.
4. Blank, oversized and malformed input must produce field-specific errors without database writes; Tasks 3 through 9 test request and form boundaries.
5. Empty, loading, permission-denied and backend-unavailable states must remain usable and keyboard accessible; Tasks 2 through 10 test these states.

---

### Task 1: Stable backend and migration foundation

**Files:**
- Modify: `pom.xml`
- Repair or replace: `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`
- Modify: `src/main/resources/application.properties`
- Create: `src/main/resources/application-local.yml`
- Create: `src/main/resources/application-test.yml`
- Create: `src/main/resources/db/migration/V1__identity_event_audit.sql`
- Create: `src/main/java/my/edu/uniklmiit/eventra/shared/api/ApiProblem.java`
- Create: `src/main/java/my/edu/uniklmiit/eventra/shared/api/ApiExceptionHandler.java`
- Modify: `src/test/java/my/edu/uniklmiit/eventra/EventraApplicationTests.java`
- Create: `src/test/java/my/edu/uniklmiit/eventra/MigrationSmokeTest.java`

**Interfaces:**
- Consumes: Java 21, local MySQL 8.4 for manual verification.
- Produces: reproducible Maven build, Flyway-managed schema, test profile and stable JSON problem format.

- [ ] **Step 1: Write failing context, migration and safe-error tests**
  - `contextLoadsWithTestProfile()` expects no external MySQL dependency.
  - `flywayCreatesInitialTables()` expects accounts, events, assignments and audit tables.
  - `invalidRequestUsesStableProblemShape()` expects `status`, `code`, `message` and `fieldErrors`.
- [ ] **Step 2: Run `mvnw.cmd test` and record the expected wrapper/build/test failures.**
- [ ] **Step 3: Replace the snapshot POM with Spring Boot 4.1.1 and add web, security, validation, JPA, Flyway MySQL, MySQL runtime, H2 test, test and security-test dependencies.**
- [ ] **Step 4: Repair the Maven wrapper and create environment-based local/test configuration with no committed password.**
- [ ] **Step 5: Add `V1__identity_event_audit.sql` and the shared problem response handler.**
- [ ] **Step 6: Run `mvnw.cmd test`; expect all Task 1 tests to pass.**

### Task 2: React application shell and accessible API states

**Files:**
- Create: `frontend/package.json`, `frontend/package-lock.json`, `frontend/tsconfig.json`, `frontend/vite.config.ts`, `frontend/index.html`
- Create: `frontend/src/main.tsx`, `frontend/src/app/App.tsx`, `frontend/src/app/router.tsx`
- Create: `frontend/src/app/api/client.ts`, `frontend/src/app/queryClient.ts`
- Create: `frontend/src/app/layout/AppShell.tsx`, `frontend/src/app/layout/AppShell.css`
- Create: `frontend/src/styles/tokens.css`, `frontend/src/styles/global.css`
- Create: `frontend/src/test/setup.ts`
- Test: `frontend/src/app/layout/AppShell.test.tsx`, `frontend/src/app/api/client.test.ts`

**Interfaces:**
- Consumes: `/api/v1` problem shape from Task 1.
- Produces: responsive shell, router, typed API client and standard loading/empty/error components.

- [ ] **Step 1: Write failing tests for keyboard navigation, visible event scope, loading state, permission denial, backend outage and CSRF retry behavior.**
- [ ] **Step 2: Run `npm test -- --run` in `frontend`; expect missing application failures.**
- [ ] **Step 3: Scaffold React TypeScript with Vite and install only the libraries listed in the plan header.**
- [ ] **Step 4: Implement `ApiClient.request<T>(path, options): Promise<T>` with credentials, CSRF header support and problem parsing.**
- [ ] **Step 5: Implement the application shell, responsive navigation and shared state components using the forest, sage, cream and warning tokens.**
- [ ] **Step 6: Run `npm test -- --run`, `npm run lint` and `npm run build`; expect all to pass.**

### Task 3: Session authentication and technical administrator bootstrap

**Files:**
- Create: `src/main/java/my/edu/uniklmiit/eventra/identity/*`
- Create: `src/main/java/my/edu/uniklmiit/eventra/security/SecurityConfiguration.java`
- Create: `src/main/java/my/edu/uniklmiit/eventra/security/CurrentUser.java`
- Create: `src/main/resources/db/migration/V2__account_security.sql`
- Test: `src/test/java/my/edu/uniklmiit/eventra/identity/AuthenticationServiceTest.java`
- Test: `src/test/java/my/edu/uniklmiit/eventra/identity/SessionControllerTest.java`
- Create: `frontend/src/features/auth/*`
- Test: `frontend/src/features/auth/LoginPage.test.tsx`, `frontend/src/features/auth/ProtectedRoute.test.tsx`

**Interfaces:**
- Consumes: shared API problem format and React API client.
- Produces: `POST /api/v1/session`, `DELETE /api/v1/session`, `GET /api/v1/session`, `GET /api/v1/csrf`; authenticated `SessionUser` with roles and assignments.

- [ ] **Step 1: Write failing backend tests for valid login, generic invalid login, inactive account, forced password change, logout, CSRF rejection and empty-database bootstrap conditions.**
- [ ] **Step 2: Run the focused backend tests and confirm expected failures.**
- [ ] **Step 3: Implement account entities, adaptive password encoding, session endpoints, bootstrap runner and security configuration.**
- [ ] **Step 4: Run the focused backend tests; expect them to pass.**
- [ ] **Step 5: Write failing React tests for login validation, expired session recovery, protected routes and permission-denied feedback.**
- [ ] **Step 6: Run the focused frontend tests and confirm expected failures.**
- [ ] **Step 7: Implement login, logout, session query and protected route behavior.**
- [ ] **Step 8: Run backend and frontend full suites.**

### Task 4: Draft events, assignments and event-scoped navigation

**Files:**
- Refactor: `src/main/java/my/edu/uniklmiit/eventra/event/*`
- Remove after replacement: `src/main/java/my/edu/uniklmiit/eventra/HelloController.java`
- Create: `src/main/resources/db/migration/V3__event_assignments.sql`
- Test: `src/test/java/my/edu/uniklmiit/eventra/event/EventServiceTest.java`
- Test: `src/test/java/my/edu/uniklmiit/eventra/event/EventControllerTest.java`
- Create: `frontend/src/features/events/*`
- Test: `frontend/src/features/events/EventSwitcher.test.tsx`, `frontend/src/features/events/CreateEventPage.test.tsx`

**Interfaces:**
- Consumes: authenticated user from Task 3.
- Produces: `GET/POST /api/v1/events`, `GET /api/v1/events/{publicId}`, assignment-aware `EventSummary`, current-event React context.

- [ ] **Step 1: Write failing tests proving Program Directors create only `DRAFT` events and unassigned users cannot read them.**
- [ ] **Step 2: Add failing tests for blank/oversized fields, duplicate public IDs and cross-event enumeration.**
- [ ] **Step 3: Run focused backend tests and confirm expected failures.**
- [ ] **Step 4: Refactor the event entity behind DTOs and implement `EventService.createDraft(CreateEventCommand, CurrentUser)`.**
- [ ] **Step 5: Run backend tests; expect them to pass.**
- [ ] **Step 6: Write failing React tests for event creation, empty assignments and event switching.**
- [ ] **Step 7: Implement event pages and scope-aware navigation, then run frontend tests and build.**

### Task 5: Proposal draft and immutable submission revisions

**Files:**
- Create: `src/main/java/my/edu/uniklmiit/eventra/proposal/*`
- Create: `src/main/resources/db/migration/V4__proposal_revisions.sql`
- Test: `src/test/java/my/edu/uniklmiit/eventra/proposal/ProposalServiceTest.java`
- Test: `src/test/java/my/edu/uniklmiit/eventra/proposal/ProposalControllerTest.java`
- Create: `frontend/src/features/proposals/*`
- Test: `frontend/src/features/proposals/ProposalEditor.test.tsx`, `frontend/src/features/proposals/RevisionTimeline.test.tsx`

**Interfaces:**
- Consumes: event assignment and current-event context.
- Produces: proposal draft CRUD, `POST /api/v1/events/{eventId}/proposal/submissions`, revision timeline and attachment-metadata records.

- [ ] **Step 1: Write failing service tests for draft editing, immutable sequential revisions, repeated submission protection and unauthorized event access.**
- [ ] **Step 2: Write failing controller tests for field limits, date relationships and metadata-only attachments.**
- [ ] **Step 3: Run focused backend tests and confirm failures.**
- [ ] **Step 4: Implement proposal aggregate, revision snapshot, application service and DTO endpoints without reviewer actions.**
- [ ] **Step 5: Run backend tests; expect them to pass.**
- [ ] **Step 6: Write failing React tests for saved draft feedback, validation, submission confirmation and read-only past revisions.**
- [ ] **Step 7: Implement proposal pages and run frontend tests and build.**

### Task 6: Committee template, assignments and task history

**Files:**
- Create: `src/main/java/my/edu/uniklmiit/eventra/committee/*`
- Create: `src/main/java/my/edu/uniklmiit/eventra/task/*`
- Create: `src/main/resources/db/migration/V5__committee_tasks.sql`
- Test: `src/test/java/my/edu/uniklmiit/eventra/committee/CommitteeServiceTest.java`
- Test: `src/test/java/my/edu/uniklmiit/eventra/task/TaskServiceTest.java`
- Create: `frontend/src/features/committee/*`, `frontend/src/features/tasks/*`
- Test: `frontend/src/features/committee/CommitteePage.test.tsx`, `frontend/src/features/tasks/TaskBoard.test.tsx`

**Interfaces:**
- Consumes: users, events and assignments.
- Produces: apply-default-template operation, Program Director appointments, Department Leader member assignment, task CRUD and task-history queries.

- [ ] **Step 1: Write failing tests for independent template copies, Program Director appointment boundaries and Department Leader own-department membership.**
- [ ] **Step 2: Write failing tests for one accountable task assignee, optional collaborators, history append and cross-department denial.**
- [ ] **Step 3: Run focused backend tests and confirm failures.**
- [ ] **Step 4: Implement committee and task application services with server-side scope checks.**
- [ ] **Step 5: Run backend tests; expect them to pass.**
- [ ] **Step 6: Write and run failing React tests for template application, assignment forms, task filters and error states.**
- [ ] **Step 7: Implement committee and task pages, then run frontend tests and build.**

### Task 7: Visitor QR setup and anonymous public check-in

**Files:**
- Create: `src/main/java/my/edu/uniklmiit/eventra/attendance/*`
- Create: `src/main/resources/db/migration/V6__visitor_qr.sql`
- Test: `src/test/java/my/edu/uniklmiit/eventra/attendance/VisitorCheckInServiceTest.java`
- Test: `src/test/java/my/edu/uniklmiit/eventra/attendance/PublicCheckInControllerTest.java`
- Create: `frontend/src/features/attendance/*`
- Create: `frontend/src/features/public-check-in/*`
- Test: `frontend/src/features/attendance/VisitorQrPage.test.tsx`, `frontend/src/features/public-check-in/PublicCheckInPage.test.tsx`

**Interfaces:**
- Consumes: event organizer assignment.
- Produces: QR instance management, opaque public token resolution, `POST /api/v1/public/check-ins/{token}` and submission summaries.

- [ ] **Step 1: Write failing tests for cryptographically random tokens, stored token hashes, open/closed/revoked windows and safe invalid-token responses.**
- [ ] **Step 2: Write failing tests proving no visitor identity fields, rate-limit rejection and no uniqueness claim.**
- [ ] **Step 3: Run focused backend tests and confirm failures.**
- [ ] **Step 4: Implement QR instance, token hashing, public check-in service and rate limiter with injectable clock.**
- [ ] **Step 5: Run backend tests; expect them to pass.**
- [ ] **Step 6: Write failing React tests for privacy notice, one-action submission, closed QR and `Visitor QR check-in submissions` labels.**
- [ ] **Step 7: Implement organizer and public pages, QR rendering and responsive states; run frontend tests and build.**

### Task 8: Inventory catalogue, borrowing request and Department Leader decision

**Files:**
- Create: `src/main/java/my/edu/uniklmiit/eventra/inventory/*`
- Create: `src/main/resources/db/migration/V7__inventory_requests.sql`
- Test: `src/test/java/my/edu/uniklmiit/eventra/inventory/InventoryServiceTest.java`
- Test: `src/test/java/my/edu/uniklmiit/eventra/inventory/BorrowRequestServiceTest.java`
- Create: `frontend/src/features/inventory/*`
- Test: `frontend/src/features/inventory/InventoryCatalogue.test.tsx`, `frontend/src/features/inventory/BorrowRequestPage.test.tsx`

**Interfaces:**
- Consumes: event, department and account assignments.
- Produces: inventory owner/item APIs, request submission, Department Leader approve/reject operations and read-only decision history.

- [ ] **Step 1: Write failing tests for valid quantities, inactive items, cross-event requests and catalogue authorization.**
- [ ] **Step 2: Write failing tests for assigned-leader decisions, no self-approval, duplicate/concurrent decisions and immutable decision history.**
- [ ] **Step 3: Run focused backend tests and confirm failures.**
- [ ] **Step 4: Implement catalogue, request and decision services; do not add issue or return endpoints.**
- [ ] **Step 5: Run backend tests; expect them to pass.**
- [ ] **Step 6: Write failing React tests for catalogue empty/loading states, request validation, approval confirmation and disabled physical-release copy.**
- [ ] **Step 7: Implement inventory pages and run frontend tests and build.**

### Task 9: Department report and guide-change proposal

**Files:**
- Create: `src/main/java/my/edu/uniklmiit/eventra/reporting/*`
- Create: `src/main/java/my/edu/uniklmiit/eventra/knowledge/*`
- Create: `src/main/resources/db/migration/V8__reports_guide_proposals.sql`
- Test: `src/test/java/my/edu/uniklmiit/eventra/reporting/DepartmentReportServiceTest.java`
- Test: `src/test/java/my/edu/uniklmiit/eventra/knowledge/GuideChangeProposalServiceTest.java`
- Create: `frontend/src/features/reports/*`, `frontend/src/features/knowledge/*`
- Test: `frontend/src/features/reports/DepartmentReportPage.test.tsx`, `frontend/src/features/knowledge/GuideChangeProposalPage.test.tsx`

**Interfaces:**
- Consumes: completed/active task evidence and Department Leader assignment.
- Produces: task-backed report draft, guide-change proposal and source-report linkage; no publication operation.

- [ ] **Step 1: Write failing tests for own-department report creation, task snapshot references and cross-department denial.**
- [ ] **Step 2: Write failing tests for guide-change proposal linkage, immutable submitted content and unavailable publication action.**
- [ ] **Step 3: Run focused backend tests and confirm failures.**
- [ ] **Step 4: Implement reporting and guide-change services without reviewer or publisher transitions.**
- [ ] **Step 5: Run backend tests; expect them to pass.**
- [ ] **Step 6: Write failing React tests for task-backed report fields, guide proposal confirmation and provisional-publication explanation.**
- [ ] **Step 7: Implement report and knowledge pages; run frontend tests and build.**

### Task 10: Integrated quality, deployment and Web Phase 1 evidence

**Files:**
- Create: `src/test/java/my/edu/uniklmiit/eventra/WebPhaseOneJourneyTest.java`
- Create: `frontend/e2e/*`
- Create: `frontend/playwright.config.ts`
- Create: `docker-compose.local.yml` only if local MySQL orchestration is still useful without replacing the installed service
- Modify: `README.md`
- Create: `docs/testing/web-phase-1-evidence.md`

**Interfaces:**
- Consumes: all previous tasks.
- Produces: reproducible startup, regression evidence, browser smoke coverage and documented limitations.

- [ ] **Step 1: Write the failing integrated journey test covering login, event draft, proposal revision, committee/task setup, visitor check-in, inventory decision and guide-change proposal.**
- [ ] **Step 2: Add failing browser smoke tests for keyboard login, event selection, one representative form, public check-in and permission denial.**
- [ ] **Step 3: Run backend, frontend and browser suites and confirm the new journey tests fail for missing integration details.**
- [ ] **Step 4: Fix only the integration, accessibility and configuration defects exposed by the tests.**
- [ ] **Step 5: Run `mvnw.cmd test`, `npm test -- --run`, `npm run lint`, `npm run build` and the browser smoke command; require zero failures.**
- [ ] **Step 6: Run the application against local MySQL with Flyway validation and execute the documented manual smoke checklist.**
- [ ] **Step 7: Record evidence and limitations, explicitly stating that Android UC-13 and UC-21 are not complete and the STP 60% checkpoint is not yet claimed.**

## Self-review findings

- **Spec coverage:** All seven web slices, security model, authority boundaries, data history, visitor wording and Android deferral map to Tasks 1 through 10.
- **Known gap intentionally preserved:** Production visitor retention, proposal review, physical release/return, guide publication, SRC eligibility and portfolio behavior require later decisions and have no enabling endpoints in this plan.
- **Type consistency:** `CurrentUser`, `SessionUser`, event public IDs, `/api/v1` DTOs and the shared problem shape are introduced once and consumed by later tasks.
- **Review focus coverage:** The five high-risk input classes are assigned to concrete backend or frontend tests in Tasks 2 through 9.
- **Environment limitation:** Docker is unavailable. Automated persistence tests use the test profile; final migration verification uses the installed local MySQL 8.4 service without storing credentials in the repository.

