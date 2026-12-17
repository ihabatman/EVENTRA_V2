# EVENTRA web demonstration

This branch uses Java 21, Spring Boot, MySQL 8.4 and React with Node 22.22+. Keep this local demonstration isolated from existing EVENTRA installations.

## Prepare MySQL

Create two **empty** schemas named `eventra30_dev` and `eventra30_test`. Grant a dedicated local MySQL user access only to those schemas, including table creation and migration permissions. Flyway builds each schema on startup. Never point either connection at an existing project database.

Configure these environment variables in the terminal running Maven. Keep credentials outside the repository.

| Variable | Value |
| --- | --- |
| EVENTRA_DB_URL | `jdbc:mysql://127.0.0.1:3306/eventra30_dev` |
| EVENTRA_TEST_DB_URL | `jdbc:mysql://127.0.0.1:3306/eventra30_test` |
| EVENTRA_DB_USERNAME | Dedicated local MySQL user |
| EVENTRA_DB_PASSWORD | Its password |
| EVENTRA_DEMO_PASSWORD | A strong, synthetic password shared by the demo accounts |

The demo and test profiles seed accounts only on first launch with an empty accounts table. Changing the environment later leaves the existing hashes intact. Keep the same synthetic password across restarts. Without either profile no accounts are seeded.

## Run locally in PowerShell

In the repository root, start the API on port 8080.

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

In a second terminal, install the locked client dependencies and start Vite.

```powershell
npm --prefix frontend ci
npm --prefix frontend run dev
```

Open the local address Vite prints. Vite proxies `/api` to the API. Sign in with one of the names below followed by `@s.unikl.edu.my` and the configured demo password. Use separate browser profiles for separate sessions.

| Account | Initial access |
| --- | --- |
| director | Campus Design Fair (A) and archived Graduate Showcase (C) |
| student | A and Robotics Open Day (B) |
| other | Director of B |
| hicom, leader | HiCom and Registration leader for A, respectively |
| unassigned, admin, helper, candidate | No event assignments |
| inactive | Sign-in denied |

## Verify

```powershell
.\mvnw.cmd test
npm --prefix frontend test -- --run
npm --prefix frontend run lint
npm --prefix frontend run build
```

The tests require the explicit test schema. The development server is intended for localhost only. Use HTTPS and secure cookies before deployment.
