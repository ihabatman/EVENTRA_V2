from docx import Document

import build_documents as bd

from build_documents import (
    CREAM,
    DARK,
    DOC_OUT,
    PALE,
    PINK,
    SAGE,
    add_baseline_note,
    add_bullets,
    add_callout,
    add_cover,
    add_numbered,
    add_table,
    configure_document,
    save,
)


def build_stp():
    bd.VERSION = "1.1"
    doc = Document()
    configure_document(doc, "STP")
    add_cover(
        doc,
        "STP",
        "Software Test Plan",
        "Focused STP review; revised 60% use-case selection recommended for approval",
    )

    doc.add_heading("1. Purpose and test objectives", level=1)
    doc.add_paragraph(
        "This Software Test Plan defines how EVENTRA will be verified against the revised PRD, TRD, backend schema, implementation plan, and confirmed decisions. It identifies the features to test, test levels, environments, responsibilities, evidence, entry and exit criteria, and explicit exclusions. Detailed step-by-step test cases and final results will be maintained as separate test specifications and test reports."
    )
    add_baseline_note(doc)
    add_bullets(doc, [
        "Show that each implemented use case produces the required result and persists the correct data.",
        "Show that server-side permissions prevent cross-event, cross-department, inactive-account, and self-approval actions.",
        "Show that the web and mandatory Android clients apply the same backend rules.",
        "Show that proposal revisions, status history, guide versions, attendance records, and inventory transactions preserve history and integrity.",
        "Evaluate usability and QR workflows without overstating visitor identity, physical attendance, security certification, or production capacity.",
    ])

    doc.add_heading("2. Test basis and precedence", level=1)
    add_table(doc, ["Reference", "Use in testing"], [
        ("PRD revision 2.0", "Primary functional and acceptance requirements."),
        ("TRD revision 2.0", "Architecture, security, API, integration, hosting, and technical constraints."),
        ("BSD revision 2.0", "Database entities, relationships, constraints, state models, and history rules."),
        ("IPD revision 2.0", "Implementation increments, definition of done, verification matrix, and delivery sequence."),
        ("Scope and Authority Decision Register", "Separates confirmed, proposed, open, and deferred rules. Open rules do not become final expected results."),
        ("Approved proposal defense and amended Chapter 1", "Academic scope, objectives, terminology, limitations, and stakeholder context."),
    ], [5.2, 11.0])
    add_callout(doc, "Precedence", "Confirmed user amendments and recorded stakeholder decisions override candidate workflow states. The test suite must be updated when an open authority question is resolved.", SAGE)

    doc.add_heading("3. Items covered by this plan", level=1)
    doc.add_heading("3.1 Functional coverage", level=2)
    coverage = [
        ("Module 01", "Proposal and event management", "Draft creation; immutable revisions; attachments; review records; status history; external authorization evidence; event details. Reviewer identity and readiness transitions remain provisional."),
        ("Module 02", "Committees and tasks", "Template copy; independent event departments; role and membership assignment; own-department boundary; task creation, assignment, status and history."),
        ("Module 03", "Attendance and visitor check-in", "Committee QR issue and Android scan; event/department/scanner validation; duplicate handling; shared anonymous visitor QR; public submission window; accurate metric labels."),
        ("Module 04", "Inventory and borrowing", "Owner/item catalogue; item QR lookup; request; Department Leader approval or rejection; no self-approval; stock checks. Handover and return tests activate only after authority confirmation."),
        ("Module 05", "Reporting and knowledge transfer", "Task-backed department report; guide-change proposal; new immutable version; unchanged historical event binding. Publisher authority remains provisional."),
        ("Module 06", "Accounts and permissions", "Sign-in/out; verification; account state; SRC eligibility; event assignments; department permissions; audit events; visitor separation from authenticated accounts."),
        ("Android companion", "Mobile operational workflow", "Authentication; camera permission; committee scan; duplicate and invalid QR results; equipment lookup; approved inventory actions; network and session errors."),
        ("Cross-module", "Integrated behavior", "Shared event identity, API contracts, database consistency, auditability, reporting labels, web/Android rule consistency, and end-to-end use cases."),
    ]
    add_table(doc, ["Area", "Test item", "Planned coverage"], coverage, [2.1, 3.8, 10.3])

    doc.add_heading("3.2 Non-functional coverage", level=2)
    add_table(doc, ["Type", "What will be tested", "Boundary"], [
        ("Security and authorization", "Authentication, session/token handling, server-side role checks, event/department scope, self-approval prevention, input validation, CSRF-sensitive web actions, safe error messages, and secret/token exposure checks.", "This is project-level security testing, not a professional penetration test or certification."),
        ("Privacy", "No direct visitor identity fields, no personal data in QR payloads, role-limited student data, synthetic test data, and safe logging.", "Legal or regulatory certification is outside the FYP test claim."),
        ("Reliability and integrity", "Transactions, unique constraints, duplicate handling, proposal and guide history, valid stock quantities, rollback after failed operations, and restart persistence.", "Disaster recovery and production high-availability testing are excluded."),
        ("Performance", "Measured response times for representative prototype operations and QR validation under a documented small workload.", "No fixed pass target or large-scale load claim until the host and expected usage are confirmed."),
        ("Usability", "Representative task completion, errors, clarity, QR scanning effort, Android feedback, and user observations.", "A small FYP sample cannot prove institution-wide adoption."),
        ("Compatibility", "Selected current desktop/mobile browsers, a physical Android device, an emulator where useful, camera permission, HTTPS or approved test network, and MySQL compatibility.", "No iOS, obsolete browsers, every Android model, or unsupported server platform."),
        ("Accessibility", "Keyboard access for web administration, labels, visible focus, readable contrast, error identification, and non-colour status cues.", "The plan targets practical WCAG 2.2 AA checks, not formal accessibility certification."),
        ("Deployment", "Configuration, migrations, database connectivity, HTTPS, Android reachability, logging, restart, and documented demo fallback.", "UniKL production acceptance remains subject to infrastructure access and approval."),
    ], [3.2, 8.1, 5.0])

    doc.add_heading("4. Items not covered", level=1)
    doc.add_paragraph("The following items must not appear as required pass conditions, implemented claims, or failed tests for the current baseline:")
    add_table(doc, ["Excluded item", "Reason"], [
        ("Formal university event approval, signatures, budget approval, finance or procurement", "EVENTRA stores records or evidence but does not replace institutional authorization."),
        ("Unconfirmed proposal reviewer, event-readiness, physical release, High Committee acceptance, return-closure, guide-publisher, SRC eligibility, or portfolio authority", "The responsible actor and rule remain open. Configuration can be technically tested, but the business rule cannot be accepted as correct yet."),
        ("Portfolio implementation", "The term-aware portfolio model remains proposed and is not in the database baseline."),
        ("Expanded event-day exceptions", "Reassignment, venue-change recovery, offline contingency, attendance corrections, automatic cancellation effects, and similar exception workflows are deferred."),
        ("Direct SIS, Microsoft 365 SSO, or student-record integration", "Excluded from the approved prototype scope."),
        ("Individual visitor accounts or personal visitor registration", "Visitor check-in is anonymous and shared at event or event-day level."),
        ("Guaranteed unique visitors, verified physical footfall, biometric identity, or GPS proof", "A shared QR submission cannot establish these claims."),
        ("Offline QR synchronization", "The baseline is online-first."),
        ("iOS or a complete mobile duplicate of web administration", "The Android companion has a limited mandatory operational scope."),
        ("Individual seat optimization, GPS equipment tracking, sensors, AI planning, predictive analytics or advanced survey analytics", "Deferred or explicitly outside scope."),
        ("Production-scale load, high availability, disaster recovery or security certification", "The deployment environment and operational targets are not confirmed and exceed the academic prototype claim."),
        ("Testing with real private student or visitor data", "Synthetic or anonymized data will be used unless formal approval and safeguards are provided."),
    ], [7.2, 9.0])

    doc.add_heading("5. Test approach", level=1)
    doc.add_heading("5.1 Test levels", level=2)
    add_table(doc, ["Level", "Owner and purpose", "Typical evidence"], [
        ("Unit", "Developers verify isolated validation, authorization helpers, state transitions, calculations, token handling, and version rules.", "Automated test output with named assertions."),
        ("Component/service", "Verify Spring services against repositories or test doubles, including rejection paths and audit events.", "JUnit reports and focused database assertions."),
        ("API/integration", "Verify controllers, security, services, migrations, MySQL constraints, transactions, and web/Android contracts.", "Spring Boot integration output, HTTP requests/responses, and database state."),
        ("System/end-to-end", "Run complete use cases through the web or Android client against the integrated backend and test database.", "Test-case record, screenshots/video where useful, database/API evidence, and defect references."),
        ("Acceptance/usability", "Representative stakeholders verify understandable behavior and the confirmed workflow language.", "Observation sheet, task result, feedback, and approval or required revision."),
        ("Deployment", "Verify the selected environment and demonstration fallback from a clean configuration.", "Deployment checklist, migration result, connection and restart evidence."),
    ], [3.0, 8.2, 5.0])

    doc.add_heading("5.2 Test design techniques", level=2)
    add_bullets(doc, [
        "Requirement-based tests for every implemented PRD requirement and acceptance condition.",
        "Positive, negative, boundary, authorization, and state-transition cases for each important workflow.",
        "Equivalence partitions for valid and invalid roles, events, departments, tokens, dates, quantities, and statuses.",
        "Boundary tests for zero, one, maximum permitted, over-available, expired, inactive, duplicate, and closed-window inputs.",
        "Decision tables for role plus assignment plus resource-scope permissions.",
        "State-transition tests for proposal, borrow request, task, account, and guide-change lifecycles.",
        "Concurrency tests where duplicate attendance or inventory issue operations could corrupt data.",
        "Exploratory tests for usability, QR camera behavior, network failures, error recovery, and unexpected navigation.",
    ])

    doc.add_heading("6. High-priority test scenarios", level=1)
    scenarios = [
        ("P0", "Authorization boundary", "A user cannot read or change another event or department without an active assignment."),
        ("P0", "Proposal history", "Submitting or resubmitting creates a new revision and does not overwrite the earlier revision or its review records."),
        ("P0", "Committee QR validation", "Android accepts an active member in the correct scope and rejects duplicate, wrong-event, inactive, revoked, or unauthorized scans."),
        ("P0", "Anonymous visitor design", "The public check-in succeeds without an account or identity and the result is labelled a QR check-in submission."),
        ("P0", "Inventory approval", "Only the assigned Department Leader can decide a submitted request, and the requester cannot self-approve."),
        ("P0", "Stock integrity", "Issue and return operations never make availability negative or greater than total stock and roll back after failure."),
        ("P0", "Guide version history", "Publishing a new version leaves the past event's bound version unchanged."),
        ("P0", "Account state", "Inactive, unverified, expired or deactivated accounts cannot use protected web or Android actions."),
        ("P1", "Template isolation", "Editing an event copy does not change the reusable template or another event."),
        ("P1", "Android failure handling", "Camera denied, invalid QR, network loss, expired session, and server error provide a safe and understandable next action."),
        ("P1", "Public endpoint abuse control", "Closed, invalid or throttled visitor tokens do not create check-ins and do not disclose private data."),
        ("P1", "Auditability", "Important proposal, permission, attendance, guide and inventory actions retain actor, outcome and timestamp without secrets."),
        ("P1", "Database migrations", "A clean database can migrate to the tested schema and the application starts successfully."),
        ("P2", "Usability and accessibility", "Representative users can complete core tasks with understandable labels, focus, validation and feedback."),
    ]
    add_table(doc, ["Priority", "Scenario", "Expected coverage"], scenarios, [2.0, 4.2, 10.0])

    doc.add_heading("7. Recommended 60% checkpoint", level=1)
    doc.add_paragraph("The checkpoint remains 15 of 25 use cases, but the selection is revised so the evidence represents all six modules, both clients, shared backend rules, and persistent database behavior. It avoids making unresolved proposal-review, equipment-release, guide-publication, or SRC-eligibility authority a checkpoint dependency.")
    add_callout(doc, "Selection change from revision 1.0", "Move UC-05 proposal review and UC-08 department customization out of the checkpoint. Add UC-22 department reporting and UC-23 guide-change proposal. This keeps the total at fifteen, adds Module 05 evidence, and removes dependence on an unconfirmed proposal reviewer.", SAGE)

    doc.add_heading("7.1 Selection criteria", level=2)
    add_bullets(doc, [
        "All six functional modules must contribute at least one completed use case.",
        "The web application, mandatory Android companion, shared backend, and MySQL persistence must all appear in the integrated evidence.",
        "A checkpoint use case must have a confirmed actor and expected result; an unresolved authority rule cannot be the basis of a final pass.",
        "Dependencies needed to demonstrate a selected use case must also be selected or completed as part of the same evidence path.",
        "The selection should demonstrate integration and history preservation without expanding into deferred event-day exceptions or physical-release rules.",
    ])

    doc.add_heading("7.2 Selected use cases", level=2)
    selected_use_cases = [
        ("UC-01", "Module 06", "Sign in and sign out", "Establishes protected web and Android access."),
        ("UC-03", "Module 01", "Create and edit a proposal draft", "Demonstrates the proposal record and controlled editing."),
        ("UC-04", "Module 01", "Create and submit a proposal revision", "Proves immutable revision history without requiring a confirmed reviewer."),
        ("UC-07", "Module 02", "Apply a committee template to an event", "Creates an independent event-owned structure."),
        ("UC-09", "Module 02", "Assign event and department members", "Provides the permissions and membership data required by later flows."),
        ("UC-10", "Module 02", "Create, assign and update a task", "Provides operational evidence reused by Module 05."),
        ("UC-12", "Module 03", "Issue an individual committee QR credential", "Supplies the prerequisite credential for Android attendance."),
        ("UC-13", "Module 03", "Scan committee attendance in Android", "Demonstrates device, API, authorization, duplicate and persistence behavior."),
        ("UC-14", "Module 03", "Submit an anonymous visitor check-in", "Demonstrates the separate shared visitor QR without identity claims."),
        ("UC-16", "Module 04", "Create inventory owners, items and QR references", "Provides the inventory catalogue used by request and Android lookup."),
        ("UC-17", "Module 04", "Submit an inventory borrowing request", "Demonstrates event-linked demand and stock validation."),
        ("UC-18", "Module 04", "Approve or reject as Department Leader", "Uses the confirmed approval actor and tests no self-approval."),
        ("UC-21", "Module 04", "Look up an equipment QR in Android", "Adds the second mandatory Android operational path."),
        ("UC-22", "Module 05", "Create a department report from task data", "Demonstrates cross-module reuse of Module 02 evidence."),
        ("UC-23", "Module 05", "Propose a new guide version from a report", "Demonstrates knowledge transfer without requiring publication authority."),
    ]
    add_table(doc, ["Use case", "Area", "Checkpoint outcome", "Why selected"], selected_use_cases, [1.7, 2.2, 5.3, 7.0])

    doc.add_heading("7.3 Coverage balance", level=2)
    add_table(doc, ["Coverage area", "Selected evidence"], [
        ("Module 01: proposal and event management", "2 use cases: draft and immutable submission revision."),
        ("Module 02: committees and tasks", "3 use cases: template, assignments and task lifecycle."),
        ("Module 03: attendance and visitors", "3 use cases: credential, Android committee scan and anonymous visitor check-in."),
        ("Module 04: inventory", "4 use cases: catalogue, request, Department Leader decision and Android lookup."),
        ("Module 05: reporting and knowledge transfer", "2 use cases: task-backed report and guide-change proposal."),
        ("Module 06: accounts and permissions", "1 direct use case plus authorization checks embedded in every protected target."),
        ("Client and integration", "Web workflows, two Android paths, shared API rules and MySQL persistence."),
    ], [6.0, 10.2])

    doc.add_heading("7.4 Completion evidence", level=2)
    doc.add_paragraph("A target use case counts only when its positive path, primary rejection path, authorization rule, persistent result, traceability and demonstration evidence pass. Partial screens, controllers without a client, mocked success without database verification, or a provisional business-rule result do not count as completed use cases.")
    add_table(doc, ["Evidence required for each target use case", "Minimum result"], [
        ("Functional path", "The intended actor completes the outcome through the designated client."),
        ("Negative or invalid path", "At least the main invalid state or input is rejected with an understandable result."),
        ("Authorization", "A user outside the required scope is denied by the backend."),
        ("Persistence and integrity", "The expected database state is present and no forbidden duplicate or history rewrite occurs."),
        ("Traceability", "The test case links to the use case and requirement identifiers."),
        ("Demonstration evidence", "Repeatable test data and screenshot, result log, or recording are available."),
    ], [8.3, 7.9])
    add_callout(doc, "Authority boundary", "UC-05 proposal review, UC-19 physical issue, UC-24 guide publication and UC-02 SRC eligibility administration remain outside the checkpoint because their responsible authority or accepted outcome is not confirmed. The software may prototype configurable mechanisms, but those results cannot be counted as final business-rule passes.", PINK)
    add_callout(doc, "Inventory boundary", "The checkpoint stops at Department Leader decision and Android equipment lookup. Physical issue and return do not become required checkpoint tests until the release actor, prior High Committee flow and return authority are confirmed.", PINK)

    doc.add_heading("8. Test environment and data", level=1)
    add_table(doc, ["Element", "Planned configuration"], [
        ("Backend", "Test build of Java/Spring Boot application with production-like security configuration where practical."),
        ("Database", "Dedicated MySQL test database created through versioned migrations; resettable fixtures; no shared production records."),
        ("Web clients", "Selected current Chrome/Edge or supervisor-approved browsers at desktop and mobile-responsive widths."),
        ("Android", "At least one physical camera-enabled Android phone plus emulator coverage where useful."),
        ("Network", "HTTPS or approved secure test network for camera/API trials; controllable offline and latency simulation for error testing."),
        ("Accounts", "Synthetic administrator, Program Director, High Committee, Department Leader, Committee Member and inactive/out-of-scope users."),
        ("Events and departments", "At least two events and two departments per relevant event to expose cross-scope defects."),
        ("QR data", "Valid, invalid, revoked, expired, duplicate, wrong-event, wrong-department and closed-window tokens."),
        ("Inventory", "Multiple owners, countable items, optional serialized assets, low-stock, damaged, overdue and concurrent-request fixtures."),
        ("Privacy", "No real student, visitor, password, token, email inbox or sensitive attachment unless explicitly approved."),
    ], [4.0, 12.2])

    doc.add_heading("9. Entry, suspension, resumption and exit criteria", level=1)
    add_table(doc, ["Gate", "Criteria"], [
        ("Entry", "The increment is deployed to the test environment; migrations succeed; test data exists; requirements and expected rules are identified; blockers from open authority decisions are labelled."),
        ("Suspend", "Stop affected tests when the environment corrupts data, the tested build changes unexpectedly, a critical dependency fails, or an open authority decision makes the expected result unknowable."),
        ("Resume", "Restore a known build and database state; resolve or formally defer the blocker; update test cases and traceability where the expected rule changed."),
        ("Increment exit", "All planned P0 tests pass; no open Critical defect; High defects have an accepted disposition; affected requirements have evidence; known limitations are recorded."),
        ("60% checkpoint exit", "All fifteen use cases listed in section 7.2 meet the completion-evidence rule; every module has evidence; both Android paths run against the shared backend; and no provisional authority result is counted as a final pass."),
        ("Final system exit", "All in-scope requirements have a pass, accepted limitation, or documented deferral; regression tests pass; deployment and usability evidence are complete; final results match the claims in the thesis and defense deck."),
    ], [3.2, 13.0])

    doc.add_heading("10. Pass, fail and defect rules", level=1)
    add_table(doc, ["Classification", "Definition"], [
        ("Pass", "Observed result matches the stated expected result, including authorization and persistent data."),
        ("Fail", "Observed result differs from a confirmed expected result or violates an integrity, security, privacy, or history rule."),
        ("Blocked", "A test cannot run because the build, environment, data, dependency, or required decision is unavailable."),
        ("Not applicable", "The test no longer applies because the confirmed scope changed; reason and approving source are recorded."),
        ("Provisional", "The software mechanism can be exercised, but business acceptance waits for an unresolved authority decision. This is not recorded as a final business-rule pass."),
    ], [3.2, 13.0])
    add_table(doc, ["Severity", "Meaning and response"], [
        ("Critical", "Data loss/corruption, privilege escalation, exposed secret/private data, unusable system, or incorrect core transaction with no workaround. Blocks release."),
        ("High", "Core use case or required Android/web integration fails, or authorization can be bypassed within scope. Fix before exit unless formally accepted."),
        ("Medium", "Important behavior is incorrect but a reasonable workaround exists and integrity/security is preserved."),
        ("Low", "Minor usability, content, visual or edge-case issue with little effect on task completion."),
    ], [3.2, 13.0])

    doc.add_heading("11. Test deliverables", level=1)
    add_bullets(doc, [
        "Software Test Plan: scope, strategy, environment, gates, responsibilities and exclusions.",
        "Requirements Traceability Matrix linking PRD/use-case IDs to implementation and tests.",
        "Test Case Specification with preconditions, data, steps, expected results and requirement links.",
        "Automated unit, component, integration and security test results.",
        "Manual web, Android, QR, usability, accessibility and deployment checklists.",
        "Defect log with severity, status, evidence, owner and retest result.",
        "Test Summary Report for the 60% checkpoint and final integrated system.",
        "Demonstration evidence using synthetic data.",
    ])

    doc.add_heading("12. Roles and responsibilities", level=1)
    add_table(doc, ["Role", "Testing responsibility"], [
        ("FYP development team", "Design and maintain tests, prepare test data, run regression, record evidence, investigate defects, and keep requirements synchronized."),
        ("Test executor", "Follow documented steps, preserve evidence, record actual results, and avoid changing expected results to match the software."),
        ("Supervisor", "Review scope, test adequacy, evaluation method, unresolved claims, and acceptance of academic limitations."),
        ("SRC/SDCL representative where available", "Confirm real workflow terminology and authority; participate in selected usability or acceptance tasks without being treated as the sole software tester."),
        ("Demonstration audience", "May observe evidence but does not replace repeatable documented testing."),
    ], [4.0, 12.2])

    doc.add_heading("13. Open test-planning decisions", level=1)
    add_table(doc, ["Decision", "Why it matters to the STP"], [
        ("Confirmed proposal reviewers, outcome states and event-readiness gate", "Determines valid actors, transitions, expected accept/reject results and acceptance tests."),
        ("Physical release actor and prior High Committee step", "Determines whether issue tests are enabled and which actor is authorized."),
        ("Return acceptance and damaged/missing closure authority", "Determines the return state machine and closure tests."),
        ("Guide reviewer and publisher", "Determines the accepted guide-change workflow."),
        ("SRC eligibility administrator", "Determines who may grant Program Director eligibility."),
        ("Visitor QR instance per event or event day, anti-abuse method and retention", "Determines duplicate, privacy, closed-window and retention tests."),
        ("Supported browser versions, Android version/device and hosting environment", "Determines the compatibility matrix and measurable performance baseline."),
        ("Usability participants and success measures", "Determines sample, tasks, observation method and defensible evaluation claims."),
    ], [8.0, 8.2])

    doc.add_heading("14. Recommended next testing documents", level=1)
    add_numbered(doc, [
        "Approve or amend this STP scope and the open test-planning decisions.",
        "Create the Requirements Traceability Matrix from the revised PRD and the fifteen use cases selected in section 7.2.",
        "Create the detailed Software Test Description/Test Case Specification for the fifteen selected checkpoint use cases.",
        "Define the usability evaluation protocol and small prototype performance workload separately so their claims remain defensible.",
        "Create the Test Summary Report template before execution so evidence is collected consistently.",
    ])

    save(doc, DOC_OUT / "05_EVENTRA_STP_Revision_1.1.docx")


if __name__ == "__main__":
    build_stp()
