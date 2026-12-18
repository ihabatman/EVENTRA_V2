# EVENTRA defense 30% evidence

This milestone selects **12 of 40** IDs from defense revision 3.2, slides 18–23. STP 1.69 supplies the scenarios. Academic sign-off remains separate.

On 18 December 2026 in Malaysia, build 4f072ac passed Maven clean verify twice on Windows with Java 21 and MySQL 8.4. The first run applied V1–V5 on an empty schema. The second reused it. All 26 tests passed each time with zero skipped. A clean copy of the committed frontend passed npm ci offline, lint, 16 Vitest tests and the production build. File type and size boundaries remain ungraded. The provisional development limit is 5 MiB for synthetic PDFs. The final application build 0c1df36 passed clean verify against the migrated schema with 28 backend tests, zero skipped. The updated client passed lint, 18 tests and the Vite production build after a clean offline install.

A is Campus Design Fair, B is Robotics Open Day, C is archived Graduate Showcase. New A denotes an isolated created event. Actors are synthetic aliases. Evidence names refer to methods in src/test/java/my/edu/uniklmiit/eventra and the corresponding local target/surefire-reports results. A UI filename means frontend/src/*.test.tsx. Pass means the listed checks met the stated outcome. A dash means no defect recorded.

| STP case | Actor and event | Expected | Observed | Evidence | Defect |
|---|---|---|---|---|---|
| TC-01a.1 | student A | Valid login opens assigned event | Pass, authenticated A returned 200 | AccessTest.revokedWhileSignedIn, App UI | — |
| TC-01a.2 | unassigned A | Login yields empty list | Pass, 200 and empty list | AccessTest.noAppointments | — |
| TC-01a.3 | student, inactive A | Reject invalid identities, password and expiry | Pass, four login failures and expired access returned 401 | AccessTest.loginFailures, expiredOrMissingCsrf | — |
| TC-01b.1 | student A, two sessions | Logout affects first device only | Pass, first 401 and second 200 | AccessTest.twoDevices | — |
| TC-01b.2 | student A/B | New login works alongside second session | Pass, both retrieved events | AccessTest.twoDevices | — |
| TC-01b.3 | student A | Ended session cannot retrieve data | Pass, invalidated session rejected and second retained access | AccessTest.twoDevices | — |
| TC-40.1 | unassigned A | Empty list and denied direct link | Pass, empty list and 403 | AccessTest.noAppointments | — |
| TC-40.2 | student A/B | Removal affects only A | Pass, both opened before removal and B still opened afterwards | AccessTest.revokedWhileSignedIn, RosterTest.removeFromA | — |
| TC-40.3 | student A | No records after removal | Pass, 403 with empty body | AccessTest.revokedWhileSignedIn | — |
| TC-06a.1 | director new A | Create one event with retrievable proposal | Pass, one event ID and matching download | EventTest.retrySameKey | — |
| TC-06a.2 | director new A | Retry creates no duplicates | Pass, concurrent and repeated requests returned same ID and one file | EventTest.retrySameKey | — |
| TC-06a.3 | director new A | Missing or interrupted upload saves nothing | Pass, 400 and zero linked rows | EventTest.missingOrInterrupted | — |
| TC-27.1 | director new A | Reopen same file by ID | Pass, identical bytes | EventTest.retrySameKey | — |
| TC-27.2 | director new A | Archive preserves proposal | Pass, identical bytes after archive | EventTest.privateDownload | — |
| TC-27.3 | other, hicom, leader, student, admin, anonymous A | No unauthorized downloads | Pass, five empty 403s and anonymous 401 | EventTest.privateDownload | — |
| TC-41.1 | director A | Hall 2 and retained proposal | Pass, venue persisted and bytes matched | EventTest.editActiveOnly | — |
| TC-41.2 | director, Campus Volunteer Day | Change only dates and description | Pass, original file and other director’s event list unchanged | EventTest.editActiveOnly and live edit | — |
| TC-41.3 | director C, unassigned B | Reject archived or unrelated edits | Pass, 409 and 403 with no denied description saved | EventTest.editActiveOnly | — |
| TC-08.1 | director A/B | Add Logistics to empty A only | Pass, empty UI fixture gained Logistics and SQL-backed reload showed it in A only | Roster UI, ProgressTest.departmentScope | — |
| TC-08.2 | director A | Remove only vacant Media | Pass, Media gone and occupied removal blocked | RosterTest.vacantOnly | — |
| TC-08.3 | director A | Keep occupied and task-linked departments | Pass, both conflicts returned 409 and task stayed linked | RosterTest.vacantOnly, TaskTest.deleteRace | — |
| TC-09b.1 | director, candidate A | Logistics leadership scoped locally | Pass, candidate saw Logistics only | RosterTest.leaderAppointment | — |
| TC-09b.2 | hicom, helper A | Appoint Media leader | Pass, appointment accepted and replacement blocked | RosterTest.leaderAppointment | — |
| TC-09b.3 | student, other A | No unauthorized appointment | Pass, 403 and candidate lacked access | RosterTest.scopeDenied | — |
| TC-09c.1 | director, hicom, candidate A | Committee and local leader add members | Pass, all three assigned within scope and local removal retained Media | RosterTest.leaderAppointment | — |
| TC-09c.2 | director, student A/B | Removal preserves account and B | Pass, A denied after login, B available, account active | RosterTest.removeFromA | — |
| TC-09c.3 | leader, director A/B | Block cross-scope changes and deactivation | Pass, edits denied, deactivation unavailable, student could reopen B | RosterTest.scopeDenied and live account check | — |
| TC-10a.1 | candidate, helper A | High priority with one PIC, two supporters and checklist | Pass, reloaded PIC, supporters, priority and both items alongside task detail checks | ProgressTest.departmentScope, TaskTest.priorities, TaskForm UI | — |
| TC-10a.2 | leader, hicom A | Low and Medium allow no supporters | Pass, both persisted with empty assignments | TaskTest.priorities | — |
| TC-10a.3 | director A/B | Reject missing, multiple and foreign PICs | Pass, 400 with unchanged count | TaskTest.oneLeaderOnly | — |
| TC-10b.1 | student, leader A | Status, ticks and comment persist before PIC completion | Pass, last tick retained In progress and PIC completed explicitly | ProgressTest.lastTick, orderedChanges, TaskDetail UI | — |
| TC-10b.2 | leader A | Confirm without checklist | Pass, 204 and Completed on read | ProgressTest.noChecklist | — |
| TC-10b.3 | student, director, leader A | Reject early, unauthorized or unrelated edits | Pass, 409 or 403 and unchanged history and status | ProgressTest.earlyOrWrongActor, otherTask | — |
| TC-29.1 | director, hicom, leader, student A | Chronological changes with actors and times | Pass, seven ordered entries with matching actors, details and nondecreasing timestamps | ProgressTest.orderedChanges | — |
| TC-29.2 | director, hicom, candidate, leader, student, helper A | Event, department and assignment scopes | Pass, permitted readers saw history, outside leader and removed supporter denied | ProgressTest.departmentScope, orderedChanges, otherTask | — |
| TC-29.3 | student, other A | No unrelated history | Pass, unrelated director and another task’s supporter received 403 | ProgressTest.otherTask, orderedChanges | — |

## Live checks on 18 December 2026

Automated tests covered 34 scenarios completely. The live checks completed the other two, giving 36 passing scenarios across the 12 selected use cases. No physical device test was performed.

- In Chromium at 375 and 390 CSS pixels, keyboard sign-in showed visible focus. Signing out in one context left the other active. Browser history and replay of the ended session returned no event data.
- The director created Campus Volunteer Day with a synthetic PDF, changed Hall 1 to Hall 2 and reloaded. The bytes matched the original. Another director received 403 and a signed-out request received 401. A lost response and changed retry for Engineering Expo produced one saved event after cancelling and refreshing.
- For TC-41.2 the director edited only the dates and description of Campus Volunteer Day. The event JSON matched the previous object with exactly those fields replaced. The PDF and the other director’s event list including B matched their snapshots.
- For TC-09c.3 the director sent PATCH requests to /api/accounts/2 and /api/accounts/2/deactivate with active set to false. Both returned 404 because account administration is outside this build. The student could still sign in and open B. Removing their Logistics membership separately denied direct access to Campus Volunteer Day while B remained accessible.
- The director assigned Prepare registration kits to candidate with student and helper as supporters, then changed the deadline, priority and supporter list. Student changed status, commented and checked both items. Completion remained pending until candidate confirmed. After an API restart the director saw seven ordered entries with actors and timestamps. Helper could no longer see the task.
- On the final build two managers opened Verify equipment labels. The leader removed a supporter while the director edited a deadline. The stale save returned 409 with reload instructions. The removed supporter retained access to the other assigned task only.
- The leader checked three items with source labels Print, Print and Print (item 1). Distinct numbered labels appeared on the checkboxes and all three history entries. Chromium also passed the two-session logout, narrow view, keyboard and retained history checks on the final build.
