# EVENTRA web milestone verification

The build implements **24 of 40 defense use cases (60%)**. It adds 12 distinct IDs to the [12-case baseline](defense-30.md) at `35e429c`. The denominator comes from [defense revision 3.2, slides 18–23](../revision-2026-12-11/03-defense-deck/EVENTRA_Proposal_Defense_Revision_3.2.pptx). For behavior, the [STP 1.69](../revision-2026-12-11/01-revised-documents/05_EVENTRA_STP_1.69.pdf) assigns equipment requests to Department Leaders and decisions to the SRC Representative.

The STP's separate proposed review checkpoint requires 26 of 42 cases with Android evidence. These local web checks do not establish Android readiness, hosting approval or academic sign-off.

## Reproduce the run

Use the [setup instructions](../../README.md) with synthetic accounts. Verification used Windows, Java 21, MySQL 8.4, Node 22 and headless Chromium in Malaysia time. The dedicated databases are separate from the original project. Run these commands from the repository root with the environment configured.

```powershell
.\mvnw.cmd clean verify
npm --prefix frontend ci
npm --prefix frontend run lint
npm --prefix frontend test -- --run
npm --prefix frontend run build
```

## Scenario record

The [acceptance checklist](../superpowers/plans/2026-12-18-eventra-defense-60.md#acceptance-checklist) defines expected behavior. The observations below use separate fixtures for standard stock (45 usable) and capacity checks (50 usable). A and B identify different events. Tests are under `src/test/java/my/edu/uniklmiit/eventra` and `frontend/src`. Maven writes local reports to `target/surefire-reports`. The number of automated tests differs from the number of STP scenarios because one test can exercise several paths.

| STP case | Result | Observed behavior | Evidence |
|---|---|---|---|
| TC-31.1 | Pass | The director reopened the same 23:30–00:30 window. | VisitorTest.midnightTotals, rejectedActionsLeaveWindowIntact |
| TC-31.2 | Pass | HiCom created an independent code for B. | VisitorTest.midnightTotals, rejectedActionsLeaveWindowIntact |
| TC-31.3 | Pass | Duplicate, reversed, archived and unauthorized attempts failed. | VisitorTest.midnightTotals, rejectedActionsLeaveWindowIntact |
| TC-14.1 | Pass | Page load and refresh recorded zero submissions. Check In recorded one. | VisitorTest.midnightTotals, rejectedActionsLeaveWindowIntact and Chromium |
| TC-14.2 | Pass | One anonymous session recorded six confirmations across midnight. | VisitorTest.midnightTotals, rejectedActionsLeaveWindowIntact and Chromium |
| TC-14.3 | Pass | Invalid, early and closed links added nothing. | VisitorTest.midnightTotals, rejectedActionsLeaveWindowIntact and Chromium |
| TC-15b.1 | Pass | Director, HiCom and leader saw 2 and 4 on consecutive local days, 6 overall. | VisitorTest.midnightTotals, rejectedActionsLeaveWindowIntact |
| TC-15b.2 | Pass | Archive kept daily totals and removed A’s individual submissions. B retained its row and active link. | VisitorTest.midnightTotals, rejectedActionsLeaveWindowIntact |
| TC-15b.3 | Pass | Visitor and regular member could not retrieve totals. | VisitorTest.midnightTotals, rejectedActionsLeaveWindowIntact |
| TC-16.1 | Pass | SRC saved a chair image, type details, 50 total and 5 damaged. One QR decoded. | InventoryTest.stableQrAfterEdit and Chromium |
| TC-16.2 | Pass | Location changed to Equipment room and a JPEG replaced the PNG. The same QR decoded after each save. | InventoryTest.stableQrAfterEdit and Chromium |
| TC-16.3 | Pass | 51 damaged and unauthorized edits were rejected. | InventoryTest.stableQrAfterEdit and Chromium |
| TC-32.1 | Pass | Leader and member saw 45 usable even across different events. | InventoryTest.stableQrAfterEdit, unrelatedAccounts |
| TC-32.2 | Pass | All 50 damaged yielded zero usable. | InventoryTest.stableQrAfterEdit, unrelatedAccounts |
| TC-32.3 | Pass | Negative or excessive damaged counts left the previous stock intact. | InventoryTest.stableQrAfterEdit, unrelatedAccounts |
| TC-17.1 | Pass | One request retained 45 chairs, 5 tables, purpose, dates, remarks and requester scope. | BorrowingTest.completeOrNothing and Chromium |
| TC-17.2 | Pass | A single table created just one line. | BorrowingTest.completeOrNothing and Chromium |
| TC-17.3 | Pass | Invalid quantities, reversed dates, member and foreign department requests created no partial request. | BorrowingTest.completeOrNothing and Chromium |
| TC-18.1 | Pass | Exact capacity and disjoint dates allowed approval without explanation. Stock stayed unchanged. | BorrowingTest.peakAndExplanation, oneDecision, concurrentEvents, privacyAndStaleActions |
| TC-18.2 | Pass | Excess concurrent demand required an explicit justified override. SRC could instead reject with a reason. | BorrowingTest.peakAndExplanation, oneDecision, concurrentEvents, privacyAndStaleActions |
| TC-18.3 | Pass | Missing explanations and self-decisions failed. Two competing approvals yielded one success and one conflict. | BorrowingTest.peakAndExplanation, oneDecision, concurrentEvents, privacyAndStaleActions |
| TC-33.1 | Pass | Requesting leader and SRC saw approved and rejected lines with explanations. | BorrowingTest.peakAndExplanation, privacyAndStaleActions and Chromium |
| TC-33.2 | Pass | Director and HiCom read the outcomes without approval controls. | BorrowingTest.peakAndExplanation, privacyAndStaleActions and Chromium |
| TC-33.3 | Pass | Another leader, member and unrelated director could not open the request. | BorrowingTest.peakAndExplanation, privacyAndStaleActions and Chromium |
| TC-22.1 | Pass | Leader and director submitted reports with only relevant completed tasks and committee details. | ReportTest.evidenceIsFrozen and Chromium |
| TC-22.2 | Pass | Editing text preserved the original PDF and snapshot despite later roster and task changes. | ReportTest.evidenceIsFrozen and Chromium |
| TC-22.3 | Pass | An outdated report and an edit after archive returned 409. | ReportTest.evidenceIsFrozen and Chromium |
| TC-34.1 | Pass | Director and HiCom could read three reports in A. A foreign attachment was inaccessible. | ReportTest.readersAndAuthorsAreScoped and Chromium |
| TC-34.2 | Pass | Leaders could read all three. A different author and replacement leader could not edit. | ReportTest.readersAndAuthorsAreScoped and Chromium |
| TC-34.3 | Pass | Member and unrelated users received 403 without report or attachment data. | ReportTest.readersAndAuthorsAreScoped and Chromium |
| TC-42.1 | Pass | The director completed a fully reported event once with no missing-report warning. | ArchiveTest and Archive.test.tsx |
| TC-42.2 | Pass | Only absent reports appeared. Go back kept the event active and Proceed archived it. | ArchiveTest and Archive.test.tsx |
| TC-42.3 | Pass | Repeat completion and stale acknowledgements failed. Late report and roster changes could not persist. | ArchiveTest and Archive.test.tsx |
| TC-43.1 | Pass | Past events listed only assigned archives and opened read-only details. | ArchiveTest, Archive.test.tsx and Chromium |
| TC-43.2 | Pass | The director downloaded the unchanged approved proposal. | ArchiveTest, Archive.test.tsx and Chromium |
| TC-43.3 | Pass | Unrelated event access and edits to an archived event failed. | ArchiveTest, Archive.test.tsx and Chromium |

## Execution record

On 18 December 2026, build `6721eec` passed all 45 backend tests twice without skips. One MySQL 8.4 instance applied V1–V10 from empty and another upgraded V9 to V10. A clean frontend install from the lockfile passed lint, all 33 tests and the production build. The frontend tests include preserving a second report draft and its selected file, and a second decision explanation.

The [baseline record](defense-30.md) covers the original 36 scenarios. The full regression run included the baseline test classes. In Chromium, TC-41.2 changed only dates and description, retained the PDF and left the other director's list unchanged. For TC-09c.3 the two deactivation requests still returned 404 and the student opened B. Account administration remains outside this milestone.

After upgrading the demo database and restarting the API, Chromium repeated the archive checks below. Two SRC sessions opened the same chair record. The first changed its location and the stale save returned 409. Cancel reloaded the current location. Restoring the original location left 45 usable chairs and the same decoded QR value. The saves were sequential. This check did not simulate simultaneous lock contention.

### Live walkthrough

- **Campus Welcome Weekend** had a Logistics leader and a member. A locally decoded QR opened the anonymous page. Refresh kept the total at zero and a confirmation changed it to one. The report included the completed welcome desk task and excluded the open planning task. A new member added after the department report appeared only in the later overall report. The original department attachment matched after a text edit.
- **Campus Design Fair** supplied the borrowing fixture. The leader requested 45 chairs and five tables. SRC approved it, rejected one overlapping request with a reason and explicitly approved another with a justification. The catalogue still showed 45 usable. Both equipment codes decoded before and after edits. Tests used PNG and JPEG files.
- **Volunteer briefing** lacked the overall and Outreach reports. The director went back, verified the event was still active, then proceeded and received 204. For the fully reported Campus Welcome Weekend, completion rejected an already-open report edit with 409 and prevented an already-open visitor page from confirming. MySQL retained one daily submission and no individual rows.
- After restarting the API the director reopened Campus Welcome Weekend under Past events at 390 CSS pixels. Both reports, attachment, approved proposal and visitor total remained readable. Another director could not access the event or reports. Signed-out proposal access returned 401.

The director can complete an event after the last calendar day in Kuala Lumpur. Visitor windows are independent of the event dates and accept repeated confirmations. QR verification decoded browser-rendered images locally. Physical phone testing, production security review and university acceptance remain outside these results.

### Demo limitations

- Proposal and report uploads are checked for size and PDF start and end markers. The application does not parse the PDF structure or scan files for malware. Use trusted synthetic files for the demo.
- Borrowing history loads line items with one extra database query per request. Batch those reads before using the view for large histories.
- If report access is revoked, a refresh returning 403 can leave previously viewed content on screen. The server denies the new read. Close the panel or sign out to clear the view. Drafts are in memory only.
