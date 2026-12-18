# EVENTRA web demonstration

The 60% web milestone covers 24 of the 40 use cases on slides 18–23 of proposal defense revision 3.2. See the [scope and acceptance checklist](docs/superpowers/plans/2026-12-18-eventra-defense-60.md) and [verification record](docs/testing/defense-60.md). STP 1.69 has a separate checkpoint that requires Android evidence.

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

For an existing 30% demo, keep its isolated schemas and password. Flyway applies the new migrations on startup. The demo and test profiles seed the original accounts on first launch with an empty accounts table and add the SRC account if its email is absent. Existing accounts keep their original hashes and permissions. Without either profile no accounts are seeded.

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
| src | Shared equipment catalogue and decisions on borrowing requests |
| unassigned, admin, helper, candidate | No event assignments |
| inactive | Sign-in denied |

## Demonstrate the additions

1. Sign in as **src** and open **Equipment**. Add a chair type with a PNG or JPEG, 50 total units and 5 damaged. The catalogue should show 45 usable and one QR for the type.
2. Sign in as **leader** and open **Campus Design Fair**. In **Borrowing requests**, request chairs for Registration. Switch to **src** to decide the whole request. Check that the decision appears to the requester and the stock counts stay unchanged.
3. As **director**, open an active event and expand **Visitors**. Choose a window that includes the current time in Malaysia. Copy the link into a private browser window. Opening the page counts nothing. Press **Check In**, then refresh the totals. The count measures confirmations, including repeat submissions.
4. Complete a task as its assigned leader. Under **Reports**, submit a department report as **leader** and an overall report as **director**. The saved evidence reflects the completed tasks and committee at submission. Optional attachments are PDFs.
5. For a finished demonstration event, review any missing reports before confirming completion. Use a disposable synthetic event because completion is final. Reopen it in **Past events** to check the reports, original proposal and daily visitor totals. Its visitor link is now closed.

The visitor link uses the web page's origin. A localhost QR works on the machine serving the demo. A phone needs an authorized HTTPS address reachable from that phone. Equipment codes identify a type. Android lookup is outside this web milestone.

## Verify

```powershell
.\mvnw.cmd test
npm --prefix frontend test -- --run
npm --prefix frontend run lint
npm --prefix frontend run build
```

The tests require the explicit test schema. The development server is intended for localhost only. Use HTTPS and secure cookies before deployment.
