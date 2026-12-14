# EVENTRA — Integrated SRC Event Management Web Application

EVENTRA Web Phase 1 is a React and Spring Boot application for managing SRC events at UniKL MIIT. It implements the current approved, web-first scope while preserving unresolved authority decisions as explicit boundaries.

## Implemented workflows

- Secure session login, CSRF protection, role-aware access, administrator account creation and forced temporary-password replacement
- Program Director event drafts and event-scoped assignments
- Proposal draft records, metadata-only attachments, immutable sequential revisions and duplicate-submission protection
- Independent event committee departments, Department Leader/member appointments, accountable tasks, collaborators and status history
- Shared anonymous visitor QR check-in with opaque tokens, time windows, revocation status, rate limiting and aggregate counts
- Inventory catalogue, department borrowing requests and Department Leader approval/rejection
- Task-backed department reports and immutable guide-change proposals

## Requirements

- Java 21
- Node.js 22.22 or later and npm
- MySQL 8.4 (or a compatible MySQL 8 server)

## Database and first administrator

Create an empty database and a database user with migration privileges. Configure these environment variables in PowerShell before starting the backend:

```powershell
$env:EVENTRA_DB_URL = "jdbc:mysql://localhost:3306/eventra_db"
$env:EVENTRA_DB_USERNAME = "eventra_app"
$env:EVENTRA_DB_PASSWORD = "replace-with-database-password"
$env:EVENTRA_BOOTSTRAP_EMAIL = "admin@example.test"
$env:EVENTRA_BOOTSTRAP_PASSWORD = "replace-with-a-strong-temporary-password"
$env:EVENTRA_BOOTSTRAP_DISPLAY_NAME = "Technical Administrator"
```

The bootstrap account is created only when the accounts table is empty. No password is stored in this repository. On first login, EVENTRA requires the administrator to replace the temporary password. Use Administration to create the Program Director and other operational accounts.

Flyway applies migrations `V1` through `V8` automatically; Hibernate validates the resulting schema.

## Run locally

Backend, from the project root:

```powershell
.\mvnw.cmd spring-boot:run
```

Frontend, in a second terminal:

```powershell
Set-Location frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` requests to the backend at `http://localhost:8080`.

## Verification

```powershell
.\mvnw.cmd test
Set-Location frontend
npm test -- --run
npm run lint
npm run build
```

The latest recorded evidence is in [docs/testing/web-phase-1-evidence.md](docs/testing/web-phase-1-evidence.md).

## Deliberately unavailable in this phase

- Android companion features, including UC-13 and UC-21
- Proposal review/approval transitions; prior Hi-Com flow still requires confirmation
- Physical inventory release, return, custody and damage closure; Department Leader approval is the terminal recorded action
- Guide publication/version activation; change proposals are captured but publication authority is unresolved
- Final portfolio-governance and SRC-eligibility rules
- Expanded event-day exception handling, offline synchronization, GPS, biometrics, AI planning and iOS

These are not hidden flags or incomplete buttons: the corresponding mutation endpoints do not exist. The STP 60% checkpoint is not claimed by this build alone.


