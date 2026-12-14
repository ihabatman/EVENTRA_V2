# EVENTRA Web Phase 1 — Verification Evidence

**Recorded:** 15 December 2026 (Asia/Kuala_Lumpur)  
**Scope:** Native React web application and Spring Boot REST API; Android excluded.

## Automated results

| Gate | Result |
|---|---:|
| Backend Spring/JPA/security tests | 29 passed across 12 suites; 0 failed, 0 errors, 0 skipped |
| Flyway migration validation | 8 migrations applied and validated in automated H2 MySQL-compatibility profiles |
| React component/client tests | 35 passed across 22 files |
| ESLint | Passed |
| TypeScript and Vite production build | Passed; 143 modules transformed |

Commands used:

```powershell
.\mvnw.cmd test -q
Set-Location frontend
npm test -- --run
npm run lint
npm run build
```

## Covered risk boundaries

- Inactive/invalid login handling, CSRF-aware requests and event-scoped access
- Immutable proposal revision numbering and unchanged-content rejection
- Cross-department committee/task denial, Program Director department management, protected in-use departments and one accountable assignee
- Opaque shared visitor tokens, anonymous submission records, QR windows and local rate limiting
- Inventory quantity validation, self-approval denial and one terminal Department Leader decision
- Task-snapshot report evidence and source-linked, submitted guide-change proposals
- Administrator-only account creation and required temporary-password replacement

## Manual environment checks still required

- Run migrations against the target MySQL 8.4 database using deployment credentials.
- Complete a browser smoke pass for keyboard login, event selection, account setup, one proposal revision, QR scan on a real phone and permission-denial messages.
- Validate deployment TLS, backup/restore, retention and shared rate limiting before any production pilot.

## Scope statement

This evidence verifies the implemented Web Phase 1 regression suite; it does not claim completion of the STP 60% use-case checkpoint. Android UC-13 and UC-21 remain incomplete. Proposal reviewer authority/prior Hi-Com flow, physical inventory release, guide publication/version activation, portfolio governance, SRC eligibility and event-day exception expansion remain decision items and have no enabling mutation endpoints.
