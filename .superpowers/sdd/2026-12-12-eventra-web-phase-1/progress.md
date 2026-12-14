# SDD ledger — plan: docs/superpowers/plans/2026-12-12-eventra-web-phase-1.md

Setup ruling: The project folder has no Git repository, so an isolated worktree, task commit ranges and Git-backed recovery are unavailable. Execute in the user-approved project folder and preserve progress in this ledger. Cost if wrong: changes have filesystem copies but no commit-level rollback until Git is initialized.

Task 1 ruling: The Maven wrapper fails before Maven starts because its PowerShell bootstrap indexes a null `Target`. Repair the wrapper directly and verify `mvnw.cmd -version`; this is tooling repair, not product behavior. Cost if wrong: Maven cannot run and no backend task can be verified.

Task 1 ruling: The sandboxed Maven process resolves `user.home` as `C:\`, which makes the default local repository unwritable. Pass the current Windows user profile to Maven from the wrapper. Cost if wrong: dependency resolution remains environment-specific or writes outside the user profile.

Task 1 ruling: The shared Maven repository is read-only under the workspace policy. Use a project-local `.mvn/repository` cache so Maven can lock and resolve artifacts. Cost if wrong: the workspace grows with dependency cache files and must exclude them from submission/version control.

Task 1 ruling: Spring Boot 4 modularizes Flyway auto-configuration behind `spring-boot-starter-flyway`; `flyway-core` alone leaves Hibernate validation ahead of migrations. Use the starter plus the MySQL database module. Cost if wrong: migrations do not run before JPA validation.

Pre-flight Task 1 → Task 2: Task 1 produces the `/api/v1` problem shape; Task 2 consumes it in the typed client. Names align: `status`, `code`, `message`, `fieldErrors`.
Pre-flight Task 2 → Task 3: Task 2 produces credentialed API requests and CSRF support; Task 3 consumes them for session authentication.
Pre-flight Task 3 → Task 4: Task 3 produces `CurrentUser`/`SessionUser`; Task 4 consumes assignments and capabilities.
Pre-flight Task 4 → Tasks 5–9: Task 4 produces event public IDs and scoped assignments; every later domain consumes them.
Pre-flight Task 6 → Task 9: Task 6 produces task history/evidence; Task 9 consumes it for department reports.
Pre-flight Tasks 1–9 → Task 10: Each slice produces runnable APIs, pages and tests; Task 10 consumes the integrated journeys.

Task 1: complete (no Git commit range; tests: `mvnw.cmd test` → 4 tests passed, 0 failures)

Task 2 ruling: TypeScript 7 is outside `typescript-eslint`'s supported peer range, so pin TypeScript 6.0.3 instead of bypassing package resolution. Cost if wrong: newer TypeScript-only syntax is unavailable until the lint toolchain supports it.

Task 2 ruling: jsdom 31 requires Node 22.22.2 while the development host has Node 22.22.0, so pin jsdom 29.1.1. Cost if wrong: tests use the preceding DOM emulation release, but remain inside its supported Node range.

Task 2: complete (no Git commit range; `npm test -- --run` → 3 tests passed, 0 failures; `npm run lint` passed; `npm run build` passed)

Task 3 ruling: Spring Boot 4 uses the modular `spring-boot-starter-webmvc-test` and Jackson 3's `tools.jackson` namespace. Use those supported modules rather than legacy Boot 3 imports. Cost if wrong: the test and JSON security handlers do not compile.

Task 3: complete (no Git commit range; `mvnw.cmd test` → 8 tests passed, 0 failures; `npm test -- --run` → 8 tests passed, 0 failures; frontend lint and build passed)

Task 4 ruling: The Program Director who creates a draft receives an active event-scoped Program Director assignment in the same transaction. Cost if wrong: a creator could create but not subsequently access the event, or the event could exist without an accountable assignment.

Task 4: complete (no Git commit range; `mvnw.cmd test` → 11 tests passed, 0 failures; `npm test -- --run` → 12 tests passed, 0 failures; frontend lint and build passed)

Task 5 ruling: Proposal submission locks the proposal row, stores a SHA-256 content fingerprint and rejects an unchanged repeat. Cost if wrong: concurrent or repeated actions could create duplicate immutable revision numbers.

Task 5 ruling: Proposal attachments are metadata plus a controlled reference only; no binary upload or review transition is exposed. Cost if wrong: users must manage the referenced file outside EVENTRA until storage and reviewer authority are approved.

Task 5: complete (no Git commit range; `mvnw.cmd test` → 14 tests passed, 0 failures; `npm test -- --run` → 15 tests passed, 0 failures; frontend lint and build passed)

Task 6 ruling: The default committee structure is copied into each event as independent department rows. Department Leaders may assign Committee Members and manage tasks only inside their own department; every task has one accountable assignee and append-only status history.

Task 6: complete (no Git commit range; `mvnw.cmd test` → 16 tests passed, 0 failures; `npm test -- --run` → 17 tests passed, 0 failures; frontend lint and build passed)

Task 7 ruling: Visitor rate limiting uses only an in-memory request key and stores no browser fingerprint or identity field. The generated raw token is shown once while only its SHA-256 hash persists. Cost if wrong: rate limits reset on restart and do not coordinate across multiple server instances; distributed production deployment needs an approved shared limiter.

Task 7: complete (focused backend tests: 2 passed; `npm test -- --run` → 19 tests passed, 0 failures; frontend lint and build passed)

Task 8 ruling: Department Leader approval/rejection is the terminal inventory action in this phase. Requests use a row lock, optimistic version and one-decision constraint; physical issue, return and damage closure endpoints do not exist. Cost if wrong: EVENTRA records authorization to borrow but does not manage the later custody lifecycle.

Task 8: complete (focused backend tests: 2 passed; `npm test -- --run` → 22 tests passed, 0 failures; frontend lint and build passed)

Task 9 ruling: Department reports are immutable submissions with task title/status snapshots from the same department. Guide changes stop at immutable `SUBMITTED` proposals linked to their source report; no publication or version-activation operation exists. Cost if wrong: useful lessons are captured, but an authorized publisher must be confirmed before a guide can change.

Task 9: complete (focused backend test passed; focused React tests passed; frontend lint and build passed)

Usability foundation ruling: A clean database needs a UI/API path to create operational accounts and replace temporary passwords. Add administrator-only account creation and forced password replacement without adding provisional SRC eligibility administration. Cost if wrong: technical account provisioning is available, but eligibility remains an external decision.

Task 10 verification: backend regression → 24 tests across 12 suites passed; frontend regression → 29 tests across 20 files passed; ESLint passed; production build passed. MySQL credentialed smoke and physical-device/browser smoke remain documented manual checks. The STP 60% checkpoint is not claimed.

Post-phase usability update: the application header now identifies the active account by display name and email and provides a secure Sign out action that clears the session and returns to the login page. Frontend regression → 30 tests across 20 files passed; ESLint and production build passed.

Post-phase access-control update: logout now clears the cached CSRF token so a second account can sign in without a 403 rejection. System Administrators can soft-deactivate another active account after confirmation; self-deactivation is blocked, operational history is retained, future login is disabled and existing sessions are rejected on their next request. Backend regression → 27 tests across 12 suites passed; frontend regression → 32 tests across 21 files passed; ESLint and production build passed.
