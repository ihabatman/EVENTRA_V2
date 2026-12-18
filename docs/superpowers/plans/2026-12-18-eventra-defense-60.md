# EVENTRA 60% defense milestone Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Extend the working 12/40 web demonstration by 12 distinct defense IDs for a total of 24/40.

**Architecture:** Keep the existing React client, authenticated Spring REST API and MySQL transactions. Add a public visitor page with narrowly scoped anonymous endpoints. Finish an event by saving visitor totals and locking the event in a single transaction.

**Tech Stack:** Java 21, Spring Boot 4.1.1, Spring Security, JdbcClient, Flyway, MySQL 8.4, React 19, TypeScript, Vite, MockMvc, Vitest and the locally cached qrcode 1.5.4 for both QR screens.

**Spec:** [Defense 3.2, slides 18–23](../../revision-2026-12-11/03-defense-deck/EVENTRA_Proposal_Defense_Revision_3.2.pptx), [STP 1.69, tables 14–55 and 56–97](../../revision-2026-12-11/01-revised-documents/05_EVENTRA_STP_1.69.pdf) and [baseline evidence](../../testing/defense-30.md).

## Global Constraints

- Preserve build 35e429c and the original 12 IDs. Use an isolated branch rebuild/defense-60 in the existing linked worktree. Apply additive migrations to the isolated development and test databases. Leave main and the original EVENTRA database alone.
- Count unique slide IDs including suffixes. This web milestone differs from the STP's proposed 26/42 checkpoint which includes mandatory Android evidence. No Android, physical issue or return, automatic stock deductions, additional approvals or unique visitor claims.
- Follow STP 1.69 for actor rules. The Department Leader requests and the SRC Representative decides. Use a separate synthetic SRC account, never infer SRC access from the administrator account. Check active account, current event and department on the server for every action. Retain CSRF protection, use bound SQL and keep credentials and raw QR tokens out of logs and evidence.
- Use Asia/Kuala_Lumpur dates, inclusive equipment loan dates and a start-inclusive, end-exclusive visitor window. Keep file limits at 5 MiB per upload as a provisional demo decision. Use synthetic records.
- Reuse the current layout and navigation. Make sections keyboard accessible, responsive and role-specific. Provide loading, empty, failure and retry states. Use readable labels and preserve the existing task, sign-out and history flows.
- Every task owns the main, alternate and robust STP rows for its IDs. Test valid, unauthorized and stale actions through the API and exercise the UI with user interactions. Run the regression suite before claiming coverage.

## Review Focus

1. Opening or refreshing a visitor link adds nothing. Six separate confirmations across local midnight produce 2 and 4 submissions (task 1).
2. Catalogue edits preserve the type QR and reject invalid stock values without a partial update (task 2).
3. Two simultaneous decisions and overlapping dates must yield at most one final outcome per request and correct capacity warnings (task 3).
4. A later task or roster edit must never change the evidence in a saved report (task 4).
5. A stale write or a second completion cannot change an archived event, duplicate totals or retain individual visitor rows (task 5).

---

## Scope and file map

|Task|Defense IDs|New|Total|
|---|---|---:|---:|
|1 Visitor window, confirmation and totals|UC-31, UC-14, UC-15b|3|15|
|2 Equipment catalogue and usable quantities|UC-16, UC-32|2|17|
|3 Borrowing request, decision and status|UC-17, UC-18, UC-33|3|20|
|4 Submit, edit and read reports|UC-22, UC-34|2|22|
|5 Complete and revisit events|UC-42, UC-43|2|24|

J and T mean `src/main/java/my/edu/uniklmiit/eventra` and `src/test/java/my/edu/uniklmiit/eventra`. M means `src/main/resources/db/migration`. W means `frontend/src`. Each named controller owns HTTP mapping, service owns transactions and authorization, repository owns SQL and TSX owns interaction. Extend W/App.tsx and existing tests as each workflow becomes available. Prefix API paths with /api and replace E with /events/{eventId}. Use long IDs, ISO dates and the existing api<T> client. Keep forms and lists easy to reach without putting every feature on screen at once.

### Task 1: Anonymous visitor check-in

**Files:** Create J/Visitor{Controller,Service,Repository}.java, T/VisitorTest.java, W/VisitorPanel.tsx, W/VisitorPanel.test.tsx, M/V6__visitors.sql. Supporting files include W/VisitorPage.tsx, W/QrCode.tsx, J/SecurityConfig.java, frontend/package.json and frontend/package-lock.json.

**Interfaces:** Consume EventAccess.open(long userId,long eventId), session CSRF and injected java.time.Clock. Produce VisitorService.archive(long eventId): void for task 5, QrCode({value:string,label:string}) for task 2.

- [ ] Write VisitorTest.midnightTotals and the corresponding form interaction tests. Include the three STP paths for each ID in this row of the scope table.

```java
assertEquals(List.of(2,4), dailyCounts); assertEquals(6,total); assertEquals(0,archivedRows);
```

- [ ] Run `.\mvnw.cmd -Dtest=VisitorTest test` and `npm --prefix frontend test -- --run VisitorPanel.test.tsx`. Expect missing endpoints and component failures.
- [ ] POST E/visitor-window for assigned director or HiCom only. Store one unique opaque code per event. Reject duplicate or reversed windows. Use a cryptographic random code, QR and copyable link with a fragment. Use the deployed web origin. Render a standalone anonymous page on that route before normal app authentication.
- [ ] Permit only the public lookup and confirmation methods under /visitor plus existing CSRF. Send codes in request bodies. Show event name and Check In during the active window. Only an explicit confirmation records a submission. Never store visitor identity. GET E/visitor-totals for director, HiCom and assigned leaders. Lock the event during confirmation and compaction. Preserve daily totals, purge individual rows and close the link on archive. Test that a different event is untouched.
- [ ] Repeat `.\mvnw.cmd -Dtest=VisitorTest test` and `npm --prefix frontend test -- --run VisitorPanel.test.tsx`. Require all assertions to pass.
- [ ] Review staged paths and commit with `git commit -m "Implement anonymous visitor check-in"`.

### Task 2: Shared equipment catalogue

**Files:** Create J/Inventory{Controller,Service,Repository}.java, T/InventoryTest.java, W/Inventory.tsx, W/Inventory.test.tsx, M/V7__inventory.sql. Supporting files include J/DemoData.java and W/inventory.css.

**Interfaces:** Consume QrCode from task 1 and the active account ID. Produce InventoryService.requireSrc(long actor): void and InventoryService.usable(long typeId): int.

- [ ] Write InventoryTest.stableQrAfterEdit and the corresponding form interaction tests. Include the three STP paths for each ID in this row of the scope table.

```java
assertEquals(45,usable); assertEquals(originalCode,editedCode); assertEquals(0,allDamaged);
```

- [ ] Run `.\mvnw.cmd -Dtest=InventoryTest test` and `npm --prefix frontend test -- --run Inventory.test.tsx`. Expect missing endpoints and component failures.
- [ ] Seed src@s.unikl.edu.my in demo and test profiles for both fresh and existing schemas. Add an explicit SRC flag. GET /inventory returns authenticated catalogue data and server-derived capabilities. Include a reachable inventory entry for SRC even with no event appointments.
- [ ] Only SRC may POST /inventory and PATCH /inventory/{id}. Require name, category, description, location, a validated PNG or JPEG image, total and damaged counts. Generate one immutable QR per type. Check 0 ≤ damaged ≤ total in application and database. Show total, damaged and usable across events to members and leaders. Test forbidden leader edits, invalid values and zero usable.
- [ ] Repeat `.\mvnw.cmd -Dtest=InventoryTest test` and `npm --prefix frontend test -- --run Inventory.test.tsx`. Require all assertions to pass.
- [ ] Review staged paths and commit with `git commit -m "Implement shared equipment catalogue"`.

### Task 3: Borrowing and SRC decisions

**Files:** Create J/Borrowing{Controller,Service,Repository}.java, T/BorrowingTest.java, W/Borrowing.tsx, W/Borrowing.test.tsx, M/V8__borrowing.sql. Supporting files include W/Inventory.tsx and W/borrowing.css.

**Interfaces:** Consume InventoryService.requireSrc and usable, department appointments and active events. Produce BorrowingService.decide(long actor,long requestId,Decision input): void.

- [ ] Write BorrowingTest.oneDecision and the corresponding form interaction tests. Include the three STP paths for each ID in this row of the scope table.

```java
assertEquals(1,finalDecisions); assertEquals(50,totalStock); assertEquals(409,secondDecision);
```

- [ ] Run `.\mvnw.cmd -Dtest=BorrowingTest test` and `npm --prefix frontend test -- --run Borrowing.test.tsx`. Expect missing endpoints and component failures.
- [ ] POST E/departments/{departmentId}/requests by that department’s leader only. Require distinct item lines with positive quantities within usable stock, purpose, valid dates and optional remarks. Reject the whole request on any invalid line. GET /requests and /requests/{id} scope to requesting leader, assigned director, HiCom and SRC. Show saved lines, explanation, dates and status.
- [ ] POST /requests/{id}/decision accepts one SRC approval or rejection, never self-decision. Lock the request and item types in stable order. Recompute peak approved usage per type over inclusive dates across events using interval boundaries. Warn above usable capacity, allow justified override, require rejection reasons, retain explanations and leave quantities unchanged. Test 40 + 10, overlapping 40 + 30, disjoint ranges, competing decisions and unauthorized reads.
- [ ] Repeat `.\mvnw.cmd -Dtest=BorrowingTest test` and `npm --prefix frontend test -- --run Borrowing.test.tsx`. Require all assertions to pass.
- [ ] Review staged paths and commit with `git commit -m "Implement borrowing and src decisions"`.

### Task 4: Task-backed reports

**Files:** Create J/Report{Controller,Service,Repository}.java, T/ReportTest.java, W/Reports.tsx, W/Reports.test.tsx, M/V9__reports.sql. Supporting files include W/reports.css.

**Interfaces:** Consume EventAccess.open and event-scoped tasks and appointments. Produce ReportService.missing(long eventId): List<String> for task 5.

- [ ] Write ReportTest.evidenceIsFrozen and the corresponding form interaction tests. Include the three STP paths for each ID in this row of the scope table.

```java
assertEquals(snapshot,reopenedEvidence); assertEquals(403,otherAuthorEdit); assertEquals(409,archivedEdit);
```

- [ ] Run `.\mvnw.cmd -Dtest=ReportTest test` and `npm --prefix frontend test -- --run Reports.test.tsx`. Expect missing endpoints and component failures.
- [ ] GET E/reports and protected file downloads for assigned director, HiCom and leaders only. Preload relevant completed tasks and committee details in the form. Save a snapshot on submission. Exclude unfinished and unrelated data. Allow leaders to read other departments’ reports within that event.
- [ ] POST E/reports and PATCH E/reports/{id} allow the director’s overall report and leaders’ own department reports. Require duties, achievements, challenges and recommendations. Support optional validated PDF attachments, retain files on text edits, preserve evidence and require current authorship. Serialize writes against event completion. No approval. Test report visibility, another author, files and archived edits.
- [ ] Repeat `.\mvnw.cmd -Dtest=ReportTest test` and `npm --prefix frontend test -- --run Reports.test.tsx`. Require all assertions to pass.
- [ ] Review staged paths and commit with `git commit -m "Implement task-backed reports"`.

### Task 5: Event completion and archive

**Files:** Create J/Archive{Controller,Service,Repository}.java, T/ArchiveTest.java, W/Archive.tsx, W/Archive.test.tsx. Supporting files include J/EventAccess.java, affected mutation services and docs/testing/defense-60.md.

**Interfaces:** Consume ReportService.missing and VisitorService.archive under a shared event row lock. Produce ArchiveService.complete(long actor,long eventId,List<String> acknowledgedMissing): void.

- [ ] Write ArchiveTest.archiveOnce and the corresponding form interaction tests. Include the three STP paths for each ID in this row of the scope table.

```java
assertEquals(1,archiveEntries); assertEquals(0,visitorRows); assertEquals(6,retainedTotal); assertEquals(409,repeat);
```

- [ ] Run `.\mvnw.cmd -Dtest=ArchiveTest test` and `npm --prefix frontend test -- --run Archive.test.tsx`. Expect missing endpoints and component failures.
- [ ] GET E/completion and POST E/complete for assigned director only. List exactly the missing departments and overall report, support Go back or Proceed, and recheck the acknowledged set under lock. If nothing is missing, complete without a warning. Compact submissions, invalidate the QR and set archived atomically. Check in-flight mutations, archived reports and repeat completion.
- [ ] Give assigned users a separate Past events view from GET /events. Preserve read-only event details, original director-only proposal, reports, tasks, roster and totals. Deny unrelated direct links. Verify two events, keyboard navigation, narrow layout, form recovery and restart persistence. Map each selected STP suffix to observed evidence and record deferred cases separately.
- [ ] Repeat `.\mvnw.cmd -Dtest=ArchiveTest test` and `npm --prefix frontend test -- --run Archive.test.tsx`. Require all assertions to pass.
- [ ] Review staged paths and commit with `git commit -m "Implement event completion and archive"`.

## Closing verification

- [ ] Run `.\mvnw.cmd clean verify` on an empty isolated MySQL test schema and again after migration. Require zero failures and no skipped selected scenarios.
- [ ] Run `npm --prefix frontend ci`, `npm --prefix frontend run lint`, `npm --prefix frontend test -- --run` and `npm --prefix frontend run build` with zero exits.
- [ ] Exercise real browser sessions for SRC, leadership, a member and an anonymous visitor. Decode both QR types, submit a visitor check-in, borrow equipment, review a decision, submit reports, complete an event and reopen it after restart.
- [ ] Record results for 36 new scenarios alongside the 36 baseline scenarios. Report coverage separately from academic acceptance. Keep the branch local.

## Acceptance checklist

Each row maps to the three test cases in STP 1.69. Record separate outcomes for each cell. Run the demo with synthetic records, two independently assigned events, two departments and separate browser sessions. Use a controllable clock for the midnight and completion cases. Keep QR values and personal details out of the evidence.

| Case | .1 Main | .2 Alternate | .3 Robust |
|---|---|---|---|
| TC-31 | Director creates one QR for 23:30–00:30, still present on reload | HiCom creates a different code for B | Duplicate, reversed and unauthorized windows leave the first window intact |
| TC-14 | Opening and refreshing add zero, one press adds one | Six confirmations from one browser count six | Invalid and closed links add nothing and reveal no private data |
| TC-15b | Director, HiCom and leader see daily 2 and 4, overall 6 | Archive preserves totals and removes only A's individual visitor records | Member and anonymous visitor cannot read totals |
| TC-16 | SRC saves the full chair record and one QR for 50 total, 5 damaged | Changing location preserves all other fields and QR | Reject 51 damaged and leader edits |
| TC-32 | Member and leader see the same 45 usable across events | 50 damaged leaves zero usable | Negative or excessive damage never becomes available |
| TC-17 | Leader saves one complete request for 45 chairs and 5 tables | One table saves one line | Reject the whole request for 46 chairs, invalid dates, foreign department or regular member |
| TC-18 | With a separate fixture of 50 usable and 40 approved, allow 10 or a disjoint 30 without warning | Warn on overlapping 30, record override or rejection reason | Reject missing reasons, self-decision, leader action and a second competing decision |
| TC-33 | Requester and SRC see saved outcomes and explanations | Assigned director and HiCom can read the same decisions | Another leader, member and unrelated director cannot read them |
| TC-22 | Leader and director submit scoped department and overall evidence | Preserve edits and optional files after source changes | Block a stale report edit after archive |
| TC-34 | Director and HiCom read only the selected event's three reports | Leader reads all three without editing another author's work | Deny members and unrelated users in both UI and API |
| TC-42 | Fully reported finished event becomes one read-only entry without warning | Missing department, overall or both are listed accurately. Go back leaves it active. Proceed locks it | Repeat completion and stale writes cause no change |
| TC-43 | Director opens only assigned past events, read-only | Original approved proposal downloads unchanged | Unrelated archive and edits are denied |

## Baseline before development

On 18 December 2026, commit `35e429c` passed 28 backend tests on isolated MySQL and 18 client tests. All 12 proposed IDs appear on slides 18–23 and none overlaps the original selection. No new scenario is credited by this baseline.
