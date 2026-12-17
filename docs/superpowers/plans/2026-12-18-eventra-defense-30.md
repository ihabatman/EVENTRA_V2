# EVENTRA 30% proposal defense rebuild Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Demonstrate 12 of 40 defense use cases by taking one externally approved event from creation through an accountable committee task and its history.

**Architecture:** Rebuild the web client and Spring API from empty application directories on a separate branch. Store the approved file and event in one MySQL transaction. Recheck current appointments on every protected request.

**Tech Stack:** Java 21, Spring Boot 4.1.1, Spring Security, Maven, JPA/Hibernate, Flyway, MySQL 8.4, React 19, TypeScript, Vite, JUnit, MockMvc, Vitest and Testing Library.

**Spec:** Read these files relative to the eventra repository.
- [Defense revision 3.2, slides 18–23](../../revision-2026-12-11/03-defense-deck/EVENTRA_Proposal_Defense_Revision_3.2.pptx) defines the denominator.
- [STP 1.69, use case statements and tests](../../revision-2026-12-11/01-revised-documents/05_EVENTRA_STP_1.69.pdf) defines detailed behavior for matching IDs.
- [Revised Chapters 2 and 3, chapter 3](../../../../output/chapter23/EVENTRA_Revised_Chapter_2_and_3.docx) defines the implementation stack. This file lives beside the repository in the FYP workspace. Follow AGENTS.md and DESIGN.md for development and presentation.

## Global Constraints

- Count each distinct ID including suffixes once. Slides 18–23 contain 6 + 9 + 7 + 6 + 4 + 8 = 40. STP adds UC-45 and UC-46. Its 26/42 selection and the older 15/25 checkpoint do not apply.
- Use the detailed module slides for scope where earlier overview slides conflict. University approval happens externally. No internal approval, signature verification or draft submission.
- Use the revised chapter's React client. Preserve the existing Java and Node 22.22+ toolchain. Use synthetic accounts only. Supply credentials via environment variables and store adaptive hashes. Exclude passwords, session identifiers and file contents from logs and evidence.
- Web only for this milestone. Defer all 28 other deck IDs including Android, QR, inventory, reporting, templates, HiCom appointment, account management and archiving. Android remains a later project deliverable.
- Seed existing accounts, a director eligible to create events, event-specific HiCom and archived fixtures privately. These are prerequisites, never extra screens or acceptance claims.
- Use STP main, alternate and robust cases .1–.3 per selected ID. Record 36 results separately from selection. Keep unresolved file format and size boundaries ungraded pending agreement. Use synthetic PDFs up to 5 MiB as a provisional development limit.
- Use Superpowers test-driven development for each task and verification-before-completion before handoff. Apply the repository's UI and accessibility guidance to every screen.

## Review Focus

1. A removed member with a live session loses only the affected event (tasks 1 and 3).
2. A lost upload response followed by retry creates one event and one file (task 2).
3. A guessed proposal URL never discloses content to another actor (task 2).
4. Concurrent removal and assignment cannot orphan a task (task 3 and task 4).
5. A final checklist tick cannot silently complete a task or bypass the PIC (task 5).

---

## Scope and file map

|Task|Slide|Selected goals|STP test tables|
|---|---|---|---|
|1|23|UC-01a web sign-in, UC-01b web sign-out, UC-40 open assigned event|92, 94, 96|
|2|18|UC-06a create after approval, UC-27 upload approved proposal, UC-41 edit details|56–58|
|3|19|UC-08 manage departments, UC-09b appoint leader, UC-09c manage members|63, 68–69|
|4|19|UC-10a create and assign task|70|
|5|19|UC-10b update progress, UC-29 view history|71–72|

Paths below expand from the repository root. J = `src/main/java/my/edu/uniklmiit/eventra`, T = `src/test/java/my/edu/uniklmiit/eventra`, M = `src/main/resources/db/migration`, W = `frontend/src`. Controllers translate HTTP, services own transactions and permission checks, repositories scope queries, pages own forms. Use long IDs and ISO dates. All endpoints below start with /api. E means /events/{eventId}, D means E/departments/{departmentId}, K means D/tasks/{taskId}. Reject unauthenticated reads with 401, forbidden actions with 403, invalid input with 400 and state conflicts with 409.

Test snippets use a shared MockMvc fixture in T/Scenario.java. Implement request helpers as used, with independent cookie sessions, valid CSRF by default and SQL assertions against the isolated MySQL test schema. A and B are separate events. The same student belongs to both. Use the Java test names below as JUnit methods and mirror each main path with a Vitest user interaction.

### Task 1: Fresh application and event access

**Files:** Replace tracked application sources in src/ and frontend/, obsolete scripts/reset-mysql-eventra-user.ps1 and scripts/run-account-recovery.ps1, root package-lock.json and HELP.md in the rebuild branch. Retain Maven wrapper and repository guidance. Rewrite pom.xml, README.md, frontend/{package.json,package-lock.json,index.html,tsconfig.json,vite.config.ts,eslint.config.js}, src/main/resources/application.yml. Create J/{EventraApplication,SecurityConfig,SessionController,EventAccess,DemoData}.java, M/V1__access.sql, W/{main.tsx,api.ts,App.tsx,styles.css}, T/{Scenario,AccessTest}.java and W/App.test.tsx.

**Interfaces:** Consume environment-only database and fixture settings. Produce EventAccess.requireAssigned(long userId,long eventId): void, EventAccess.isDirector(long userId,long eventId): boolean, api<T>(path:string,init?:RequestInit):Promise<T> and App(): JSX.Element.

- [ ] Inspect git status including untracked paths. Preserve the dirty original checkout, ignored local data, documentation and original database. Create a sibling worktree under the FYP workspace with `git worktree add -b rebuild/defense-30 ../eventra-defense-30 HEAD`. Copy current documentation and guidance into it without staging unrelated changes. Verify the deck and STP hashes match before replacing tracked code only in that worktree. Never reset main.
- [ ] Set up empty Maven and Vite test harnesses using the existing dependency versions, omitting QR dependencies. Use separate empty eventra30_dev and eventra30_test schemas. Require explicit test schema before fixture cleanup.
- [ ] Write AccessTest and App.test.tsx. Verify the empty list and sign-out redirect in the UI.

```java
loginFailures()        // assertEquals(401, login(value)) for ID, outside email, wrong password and inactive account
noAppointments()       // assertEquals(List.of(), events(unassigned))
twoDevices()           // logout(first); assertEquals(401, open(first,A)); assertEquals(200, open(second,A))
revokedWhileSignedIn() // revoke(student,A); assertEquals(403, open(student,A)); assertEquals(200, open(student,B))
expiredOrMissingCsrf() // assertEquals(401, open(expired,A)); assertEquals(403, logoutWithoutCsrf(second))
```
- [ ] Run `.\mvnw.cmd -Dtest=AccessTest test` and `npm --prefix frontend test -- --run App.test.tsx`. Expect missing session routes and App.
- [ ] Build V1 accounts, events, departments and scoped appointments. Seed synthetic A, B and archived C only in demo/test profiles. Implement GET /csrf, POST /login with UniKL email and password, POST /logout for this session only, GET /events and GET E. Rotate session on login, refresh CSRF after authentication, disable protected response caching and recheck access on browser history restoration.
- [ ] Connect labelled sign-in fields, empty state, assigned-event chooser and sign-out. Proxy /api through Vite. Document clean setup and demo launch in README.md.
- [ ] Repeat both commands. Require green results including a fresh login on device one while device two remains active.
- [ ] Review staged paths and commit only the listed rebuild files and removals with `git commit -m "Rebuild web sign-in and scoped event access"`.

### Task 2: Approved event and private file

**Files:** Create J/Event{Controller,Service,Repository}.java, M/V2__proposal.sql, W/EventForm.tsx, T/EventTest.java and W/EventForm.test.tsx. Extend T/Scenario.java and W/App.tsx.

**Interfaces:** Consume EventAccess.isDirector and api<T>. Produce EventService.create(long directorId, UUID key, EventInput input, MultipartFile proposal): long, EventService.edit(long actorId,long eventId,EventInput input): void. Define the named request and response records inside the service.

- [ ] Write EventTest with these assertions and a UI test for a director changing Hall 1 to Hall 2 and reopening the original attachment.

```java
retrySameKey()       // assertEquals(create(key,pdf),create(key,pdf)); assertEquals(1, filesFor(key))
missingOrInterrupted() // assertEquals(0, eventsFor(failedKey)); assertEquals(0, filesFor(failedKey))
privateDownload()    // assertArrayEquals(pdf, download(director,C)); assertEquals(403, fetch(other,A))
editActiveOnly()     // assertEquals("Hall 2", reload(A).venue()); assertEquals(403, edit(unassigned,B)); assertEquals(409, edit(director,C))
```
- [ ] Run `.\mvnw.cmd -Dtest=EventTest test` and `npm --prefix frontend test -- --run EventForm.test.tsx`. Expect missing Event endpoints and EventForm component.
- [ ] Add an immutable proposal BLOB keyed by event, unique director/request key and request digest. Backfill synthetic fixture files. POST /events accepts name, dates, venue, description and file in one multipart request. Require an eligible director, nonblank name and venue, ordered dates and a bounded PDF. Insert director appointment, event and file atomically. Replay identical keys with the original ID, reject changed payloads with 409. Test concurrent retries.
- [ ] Implement GET E/proposal as a private download even after archive. Test unrelated director, HiCom, leader, member and admin denial plus signed-out 401. PATCH E changes active event details only. Reopen after a new login and verify edited dates, description and identical file bytes. Retain the request key across failed submissions.
- [ ] Repeat both commands and require all cases to pass.
- [ ] Stage only this task's listed files and commit with `git commit -m "Implement approved event and private file"`.

### Task 3: Departments and appointments

**Files:** Create J/Roster{Controller,Service,Repository}.java, M/V3__roster.sql, W/Roster.tsx, T/RosterTest.java and W/Roster.test.tsx. Extend T/Scenario.java and W/App.tsx.

**Interfaces:** Consume EventAccess.requireAssigned and isDirector. Produce RosterService.requireManager(long actorId,long eventId,long departmentId): void and RosterService.requireLeader(long eventId,long departmentId,long candidateId): void. Define the named request and response records inside the service.

- [ ] Write RosterTest with these assertions and a UI test for adding Logistics, appointing a leader and removing a member.

```java
vacantOnly()       // assertEquals(204, remove(media)); assertEquals(409, remove(occupied))
leaderAppointment() // assertEquals(201, appoint(director,logistics)); assertEquals(201, appoint(hicom,media))
scopeDenied()       // assertEquals(403, appoint(member,media)); assertEquals(403, add(logisticsLeader,media))
removeFromA()       // assertEquals(403, open(student,A)); assertEquals(200, open(student,B)); assertTrue(active(student))
```
- [ ] Run `.\mvnw.cmd -Dtest=RosterTest test` and `npm --prefix frontend test -- --run Roster.test.tsx`. Expect missing Roster endpoints and Roster component.
- [ ] Constrain department names per event and prevent duplicate appointments. GET E/departments returns permitted rosters. POST E/departments and DELETE D require the assigned director. Lock the department before removal and reject occupied rows. Use restrictive foreign keys for linked tasks in task 4.
- [ ] POST D/leader accepts an active account ID from the assigned director or HiCom only. POST D/members and DELETE D/members/{userId} permit those actors or the local leader. Verify parent IDs, deny unrelated directors, preserve other appointments and recheck access after another login. Use exact account lookup without exposing a global student directory.
- [ ] Repeat both commands and require all cases to pass.
- [ ] Stage only this task's listed files and commit with `git commit -m "Implement departments and appointments"`.

### Task 4: One accountable leader per task

**Files:** Create J/Task{Controller,Service,Repository}.java, M/V4__tasks.sql, W/TaskForm.tsx, T/TaskTest.java and W/TaskForm.test.tsx. Extend T/Scenario.java and W/App.tsx.

**Interfaces:** Consume RosterService.requireManager and requireLeader. Produce TaskService.create(long actorId,long eventId,long departmentId,TaskInput input): long and TaskService.change(long actorId,long eventId,long departmentId,long taskId,TaskInput input): void. Define the named request and response records inside the service.

- [ ] Write TaskTest with these assertions and a UI test for creating a High priority task with two helpers and reopening it.

```java
priorities()    // assertEquals(priority,reloadTask(id).priority()) for Low, Medium and High
oneLeaderOnly() // assertEquals(400, save(pics)) for zero, two and foreign leaders; assertEquals(before,taskCount())
supporters()    // assertEquals(2, helpers(high).size()); assertTrue(helpers(low).isEmpty())
deleteRace()    // assertFalse(taskExists(id) && !departmentExists(dept)); assertEquals(0, orphanCount())
```
- [ ] Run `.\mvnw.cmd -Dtest=TaskTest test` and `npm --prefix frontend test -- --run TaskForm.test.tsx`. Expect missing Task endpoints and TaskForm component.
- [ ] Add tasks, supporters, ordered checklist items and append-only task_changes with actor, timestamp, sequence and change details. POST D/tasks and PATCH K require director, HiCom or local leader. Persist title, description, deadline, Low/Medium/High priority, one local leader PIC, optional local supporters and optional checklist. Reject foreign helpers. Record creation and changes in the same transaction.
- [ ] Implement GET D/tasks and GET K scoped to event managers, local leaders and assigned supporters. Lock the same department as deletion, reject linked department deletion with 409 and test both transaction orders. Remove supporter access on membership removal. Show a single PIC selector, optional supporters and checklist. Allow deadline, priority and supporter changes for history verification.
- [ ] Repeat both commands and require all cases to pass.
- [ ] Stage only this task's listed files and commit with `git commit -m "Implement one accountable leader per task"`.

### Task 5: Progress, explicit completion and history

**Files:** Create J/Progress{Controller,Service,Repository}.java, M/V5__progress.sql, W/TaskDetail.tsx, T/ProgressTest.java and W/TaskDetail.test.tsx. Extend T/Scenario.java and W/App.tsx. Create docs/testing/defense-30.md.

**Interfaces:** Consume TaskService.create and change, scoped GET K and task_changes. Produce ProgressService.update(long actorId,long eventId,long departmentId,long taskId,ProgressInput input): void and ProgressService.history(long actorId,long eventId,long departmentId,long taskId): List<ChangeView>. Define the named request and response records inside the service.

- [ ] Write ProgressTest with these assertions and a UI test for a supporter ticking the last item while only the PIC can confirm completion.

```java
earlyOrWrongActor() // assertEquals(409, complete(pic,openItems)); assertEquals(403, complete(helper,ready)); assertEquals(before,historySize())
lastTick()          // tickLast(helper); assertFalse(done()); assertEquals(204,complete(pic,ready))
noChecklist()       // assertEquals(204, complete(pic,emptyChecklist))
orderedChanges()    // assertEquals(expectedChanges, history(pic)); assertEquals(403, readHistory(unrelated))
otherTask()         // assertEquals(403, readHistory(otherSupporter)); assertEquals(before,historySize())
```
- [ ] Run `.\mvnw.cmd -Dtest=ProgressTest test` and `npm --prefix frontend test -- --run TaskDetail.test.tsx`. Expect missing Progress endpoints and TaskDetail component.
- [ ] Add task comments and item state. PATCH K/progress accepts status, item ticks or comment from the current PIC or assigned supporters. Use Open and In progress for editable states. Reserve Completed for POST K/complete by the PIC after all items are checked. Lock the task, recheck assignments and append each successful change atomically. Block completion through generic edits.
- [ ] GET K/history returns actor, timestamp and changes ordered by sequence. Compare director and HiCom event access, leader department access and supporter task access. Verify creation, deadline, priority, assignment, progress, ticks, comments and completion. Render chronological entries, keyboard-operable checkboxes, explicit completion and accessible errors.
- [ ] Repeat both commands and require all cases to pass.
- [ ] Run the verification and demonstration below. Record observed results in docs/testing/defense-30.md.
- [ ] Stage only this task's listed files and commit with `git commit -m "Implement progress, explicit completion and history"`.

## Verification and demonstration

- [ ] Run `.\mvnw.cmd clean verify` against a fresh MySQL 8.4 test schema. Expect BUILD SUCCESS, migrations V1–V5 and no skipped selected scenarios. Repeat against the migrated test schema.
- [ ] Run `npm --prefix frontend ci`, `npm --prefix frontend run lint`, `npm --prefix frontend test -- --run` and `npm --prefix frontend run build`. Require zero exits.
- [ ] Start the demo profile and Vite using the new README. In separate browser sessions create Event A with the synthetic approved PDF, edit the venue, add Logistics, appoint a leader and assign two members. Create a High priority task with two checklist items. As supporter comment and tick both. As PIC confirm completion. As director reopen the history after restart and verify order and actors.
- [ ] Repeat access checks on Event B, archived C and a signed-out browser. Test keyboard navigation, visible focus, narrow screens, form error recovery and direct API denials. Confirm the previous database was untouched.
- [ ] Record build, date, environment, account alias, event, expected and actual outcome, evidence location and defect ID for each selected TC suffix .1–.3. Mark anything unrun or blocked explicitly. Report verified IDs separately from 12/40 planned. Never reuse the previous build's results.
