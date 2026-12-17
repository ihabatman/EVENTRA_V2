# EVENTRA defense 30% evidence

The revision 3.2 deck selects **12 of 40** IDs. This is planned scope. STP 1.69 supplies the scenarios. The rows below assess automated behavior only. They do not certify a live demonstration or acceptance by an assessor.

All rows use the 2026-12-18 Malaysia run of rebuild/defense-30 at 4f45bab plus the Task 5 changes in this commit, Windows, Java 21, isolated MySQL 8.4 with V5, MockMvc and Vitest with mocked HTTP. Maven test passed 26/26 with zero skipped. Vitest passed 16/16. Frontend lint and build passed. Fresh and repeated clean verification, npm ci, live sessions, restart, narrow layout and browser keyboard checks remain unverified in this run. File format and size boundaries remain ungraded. The provisional development limit is 5 MiB for synthetic PDFs.

A is Campus Design Fair, B is Robotics Open Day, C is archived Graduate Showcase. New A denotes an isolated created event. Actors are synthetic aliases. Evidence names refer to methods in src/test/java/my/edu/uniklmiit/eventra and the corresponding local target/surefire-reports results. A UI filename means frontend/src/*.test.tsx. Pass means automated checks met the stated outcome. Partial marks an unverified step. A dash means no defect recorded.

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
| TC-41.2 | director A | Change only dates and description | Partial, new dates and text persisted with Hall 2 and same file. Other events not compared after this edit | EventTest.editActiveOnly | — |
| TC-41.3 | director C, unassigned B | Reject archived or unrelated edits | Pass, 409 and 403 with no denied description saved | EventTest.editActiveOnly | — |
| TC-08.1 | director A/B | Add Logistics to empty A only | Pass, empty UI fixture gained Logistics and SQL-backed reload showed it in A only | Roster UI, ProgressTest.departmentScope | — |
| TC-08.2 | director A | Remove only vacant Media | Pass, Media gone and occupied removal blocked | RosterTest.vacantOnly | — |
| TC-08.3 | director A | Keep occupied and task-linked departments | Pass, both conflicts returned 409 and task stayed linked | RosterTest.vacantOnly, TaskTest.deleteRace | — |
| TC-09b.1 | director, candidate A | Logistics leadership scoped locally | Pass, candidate saw Logistics only | RosterTest.leaderAppointment | — |
| TC-09b.2 | hicom, helper A | Appoint Media leader | Pass, appointment accepted and replacement blocked | RosterTest.leaderAppointment | — |
| TC-09b.3 | student, other A | No unauthorized appointment | Pass, 403 and candidate lacked access | RosterTest.scopeDenied | — |
| TC-09c.1 | director, hicom, candidate A | Committee and local leader add members | Pass, all three assigned within scope and local removal retained Media | RosterTest.leaderAppointment | — |
| TC-09c.2 | director, student A/B | Removal preserves account and B | Pass, A denied after login, B available, account active | RosterTest.removeFromA | — |
| TC-09c.3 | leader, director A/B | Block cross-scope changes and deactivation | Partial, cross-scope changes denied and B remained accessible. No account deactivation attempt tested | RosterTest.scopeDenied | — |
| TC-10a.1 | candidate, helper A | High priority with one PIC, two supporters and checklist | Pass, reloaded PIC, supporters, priority and both items alongside task detail checks | ProgressTest.departmentScope, TaskTest.priorities, TaskForm UI | — |
| TC-10a.2 | leader, hicom A | Low and Medium allow no supporters | Pass, both persisted with empty assignments | TaskTest.priorities | — |
| TC-10a.3 | director A/B | Reject missing, multiple and foreign PICs | Pass, 400 with unchanged count | TaskTest.oneLeaderOnly | — |
| TC-10b.1 | student, leader A | Status, ticks and comment persist before PIC completion | Pass, last tick retained In progress and PIC completed explicitly | ProgressTest.lastTick, orderedChanges, TaskDetail UI | — |
| TC-10b.2 | leader A | Confirm without checklist | Pass, 204 and Completed on read | ProgressTest.noChecklist | — |
| TC-10b.3 | student, director, leader A | Reject early, unauthorized or unrelated edits | Pass, 409 or 403 and unchanged history and status | ProgressTest.earlyOrWrongActor, otherTask | — |
| TC-29.1 | director, hicom, leader, student A | Chronological changes with actors and times | Pass, seven ordered entries with matching actors, details and nondecreasing timestamps | ProgressTest.orderedChanges | — |
| TC-29.2 | director, hicom, candidate, leader, student, helper A | Event, department and assignment scopes | Pass, permitted readers saw history, outside leader and removed supporter denied | ProgressTest.departmentScope, orderedChanges, otherTask | — |
| TC-29.3 | student, other A | No unrelated history | Pass, unrelated director and another task’s supporter received 403 | ProgressTest.otherTask, orderedChanges | — |

**Automated coverage** is 34 passed and two partial across 36 cases. Ten IDs have three passing rows. UC-41 and UC-09c remain partial.
