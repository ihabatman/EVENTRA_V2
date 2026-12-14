from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_CELL_VERTICAL_ALIGNMENT, WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Inches, Pt, RGBColor


ROOT = Path(__file__).resolve().parents[1]
DOC_OUT = ROOT / "01-revised-documents"
DECISION_OUT = ROOT / "02-decision-register"
DOC_OUT.mkdir(parents=True, exist_ok=True)
DECISION_OUT.mkdir(parents=True, exist_ok=True)

TITLE = "An Integrated Web-Based System for Student Event Logistics, QR Inventory Management, and QR Code Attendance Tracking"
DATE = "11 December 2026"
VERSION = "2.0"

DARK = "414A3A"
CREAM = "FBF7F0"
SAGE = "B2CDA3"
GOLD = "C79A45"
PALE = "EEEAE3"
PINK = "F4E8E7"
WHITE = "FFFFFF"
TEXT = "2F352D"
RED = "A61B1B"


def set_cell_shading(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = tc_pr.find(qn("w:shd"))
    if shd is None:
        shd = OxmlElement("w:shd")
        tc_pr.append(shd)
    shd.set(qn("w:fill"), fill)


def set_cell_margins(cell, top=90, start=100, bottom=90, end=100):
    tc = cell._tc
    tc_pr = tc.get_or_add_tcPr()
    tc_mar = tc_pr.first_child_found_in("w:tcMar")
    if tc_mar is None:
        tc_mar = OxmlElement("w:tcMar")
        tc_pr.append(tc_mar)
    for key, value in (("top", top), ("start", start), ("bottom", bottom), ("end", end)):
        node = tc_mar.find(qn(f"w:{key}"))
        if node is None:
            node = OxmlElement(f"w:{key}")
            tc_mar.append(node)
        node.set(qn("w:w"), str(value))
        node.set(qn("w:type"), "dxa")


def add_page_number(paragraph):
    paragraph.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    field = OxmlElement("w:fldSimple")
    field.set(qn("w:instr"), "PAGE")
    paragraph._p.append(field)


def configure_document(doc, short_name):
    doc.settings.odd_and_even_pages_header_footer = False
    section = doc.sections[0]
    section.different_first_page_header_footer = False
    section.page_width = Cm(21)
    section.page_height = Cm(29.7)
    section.top_margin = Cm(2.1)
    section.bottom_margin = Cm(2.0)
    section.left_margin = Cm(2.2)
    section.right_margin = Cm(2.0)

    styles = doc.styles
    normal = styles["Normal"]
    normal.font.name = "Times New Roman"
    normal.font.size = Pt(11)
    normal.font.color.rgb = RGBColor.from_string(TEXT)
    normal.paragraph_format.space_after = Pt(5)
    normal.paragraph_format.line_spacing = 1.08

    title_style = styles["Title"]
    title_style.font.name = "Times New Roman"
    title_style.font.size = Pt(20)
    title_style.font.bold = True
    title_style.font.color.rgb = RGBColor.from_string(DARK)
    for border in title_style.element.xpath("./w:pPr/w:pBdr/w:bottom"):
        border.set(qn("w:val"), "nil")

    for level, size in ((1, 15), (2, 13), (3, 11.5)):
        style = styles[f"Heading {level}"]
        style.font.name = "Times New Roman"
        style.font.size = Pt(size)
        style.font.bold = True
        style.font.color.rgb = RGBColor.from_string(DARK)
        style.paragraph_format.keep_with_next = True
        style.paragraph_format.space_before = Pt(10 if level == 1 else 7)
        style.paragraph_format.space_after = Pt(4)

    header = section.header.paragraphs[0]
    header.paragraph_format.left_indent = Cm(0)
    header.paragraph_format.right_indent = Cm(0)
    header.text = f"EVENTRA  |  {short_name}  |  Revision {VERSION}"
    header.style = styles["Header"]
    header.runs[0].font.name = "Times New Roman"
    header.runs[0].font.size = Pt(9)
    header.runs[0].font.color.rgb = RGBColor.from_string(DARK)
    footer = section.footer.paragraphs[0]
    footer.paragraph_format.left_indent = Cm(0)
    footer.paragraph_format.right_indent = Cm(0)
    footer.text = "Candidate documentation baseline  |  "
    footer.runs[0].font.name = "Times New Roman"
    footer.runs[0].font.size = Pt(8.5)
    add_page_number(footer)


def add_cover(doc, code, name, status="Candidate baseline for supervisor and stakeholder review"):
    band = doc.add_table(rows=1, cols=1)
    band.alignment = WD_TABLE_ALIGNMENT.CENTER
    band.autofit = False
    band.columns[0].width = Cm(16.8)
    cell = band.cell(0, 0)
    set_cell_shading(cell, DARK)
    set_cell_margins(cell, 150, 180, 150, 180)
    p = cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    r = p.add_run(f"EVENTRA  |  {code}")
    r.font.name = "Times New Roman"
    r.font.size = Pt(12)
    r.font.bold = True
    r.font.color.rgb = RGBColor.from_string(WHITE)

    doc.add_paragraph("")
    p = doc.add_paragraph(style="Title")
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.add_run(name)
    p = doc.add_paragraph()
    r = p.add_run(TITLE)
    r.bold = True
    r.font.size = Pt(14)
    r.font.color.rgb = RGBColor.from_string(DARK)
    doc.add_paragraph("Working system name: EVENTRA")
    doc.add_paragraph("")

    table = doc.add_table(rows=5, cols=2)
    table.alignment = WD_TABLE_ALIGNMENT.LEFT
    table.autofit = False
    table.columns[0].width = Cm(4.3)
    table.columns[1].width = Cm(12.2)
    metadata = [
        ("Revision", VERSION),
        ("Date", DATE),
        ("Status", status),
        ("Primary reference", "Approval-amended 30-page proposal defense and amended Chapter 1"),
        ("Preservation", "Original source files retained unchanged in 00-source-reference"),
    ]
    for row, (label, value) in zip(table.rows, metadata):
        row.cells[0].text = label
        row.cells[1].text = value
        set_cell_shading(row.cells[0], SAGE)
        for c in row.cells:
            set_cell_margins(c)
            c.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
        row.cells[0].paragraphs[0].runs[0].bold = True
    doc.add_page_break()


def add_table(doc, headers, rows, widths=None, header_fill=DARK):
    table = doc.add_table(rows=1, cols=len(headers))
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.style = "Table Grid"
    table.autofit = False
    for i, header in enumerate(headers):
        cell = table.rows[0].cells[i]
        cell.text = header
        set_cell_shading(cell, header_fill)
        set_cell_margins(cell)
        cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
        for run in cell.paragraphs[0].runs:
            run.bold = True
            run.font.color.rgb = RGBColor.from_string(WHITE if header_fill == DARK else TEXT)
    for row_index, values in enumerate(rows):
        cells = table.add_row().cells
        for i, value in enumerate(values):
            cells[i].text = str(value)
            set_cell_margins(cells[i])
            cells[i].vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.TOP
            if row_index % 2:
                set_cell_shading(cells[i], "F7F5F1")
    if widths:
        for row in table.rows:
            for i, width in enumerate(widths):
                row.cells[i].width = Cm(width)
    for row in table.rows:
        row._tr.get_or_add_trPr().append(OxmlElement("w:cantSplit"))
    return table


def add_bullets(doc, items, level=0):
    for item in items:
        p = doc.add_paragraph(style="List Bullet" if level == 0 else "List Bullet 2")
        p.add_run(item)
    return doc


def add_numbered(doc, items):
    for item in items:
        p = doc.add_paragraph(style="List Number")
        p.add_run(item)
    return doc


def add_callout(doc, label, text, color=PALE):
    table = doc.add_table(rows=1, cols=1)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    row_properties = table.rows[0]._tr.get_or_add_trPr()
    row_properties.append(OxmlElement("w:cantSplit"))
    cell = table.cell(0, 0)
    set_cell_shading(cell, color)
    set_cell_margins(cell, 120, 140, 120, 140)
    p = cell.paragraphs[0]
    p.paragraph_format.keep_together = True
    r = p.add_run(f"{label}: ")
    r.bold = True
    r.font.color.rgb = RGBColor.from_string(DARK if color != PINK else RED)
    p.add_run(text)
    return table


def add_baseline_note(doc):
    add_callout(
        doc,
        "Baseline rule",
        "Requirements confirmed by the approved title, amended proposal defense, amended Chapter 1, and the user's amendments are written as requirements. Unresolved institutional authority is labelled provisional or pending confirmation and is not silently implemented.",
        SAGE,
    )


def save(doc, path):
    core = doc.core_properties
    core.title = path.stem
    core.subject = "EVENTRA FYP documentation revision"
    core.author = "Azfar Ajwad Bin Aiesa and Qurratu’Aini Binti Mohd Nahar"
    core.keywords = "EVENTRA, UniKL MIIT, FYP, event logistics"
    doc.save(path)
    print(path)


def build_prd():
    doc = Document()
    configure_document(doc, "PRD")
    add_cover(doc, "PRD", "Product Requirements Document")
    doc.add_heading("1. Product definition", level=1)
    doc.add_paragraph(
        "EVENTRA is an academic prototype for SRC-managed events at UniKL MIIT. It combines event proposal records, event-specific committees and tasks, QR check-ins, multi-owner inventory transactions, post-event reporting, and reusable guidance. The primary client is a web application. A dedicated Android companion application is a mandatory FYP2 deliverable for authorized scanning and selected inventory actions."
    )
    add_baseline_note(doc)

    doc.add_heading("1.1 Product goals", level=2)
    add_bullets(doc, [
        "Maintain one traceable event record across proposals, roles, tasks, QR records, equipment, and reports.",
        "Preserve operational knowledge when SRC office holders and event committees change.",
        "Apply server-enforced event and department permissions to sensitive actions.",
        "Provide controlled committee attendance and transparent, limited visitor check-in metrics.",
        "Record equipment ownership, Department Leader approval, issue, return, condition, and history.",
    ])

    doc.add_heading("1.2 Confirmed boundaries", level=2)
    add_table(doc, ["In scope", "Outside the prototype"], [
        ("Proposal documents, revisions, comments, status history, and recorded outcomes", "Formal university approval, official signatures, and budget authorization"),
        ("Web application and mandatory Android companion", "iOS application or full mobile duplicate of web administration"),
        ("Individual committee QR and shared anonymous visitor QR", "Biometric identity, GPS verification, or guaranteed unique visitor counts"),
        ("Inventory request, Department Leader approval, handover record, return, and condition", "Procurement, accounting, sensors, and owner permission replacement"),
        ("Reviewed guide and template versions", "AI-generated plans or predictive recommendations"),
        ("Normal planned workflows", "Expanded event-day exception management, deferred from this revision"),
    ], [8.1, 8.1])

    doc.add_heading("2. Users, assignments, and authority", level=1)
    add_table(doc, ["Role", "Scope", "Permitted capabilities"], [
        ("System Administrator", "System-wide", "Manage accounts, SRC eligibility, configuration, and proposal oversight. Review authority remains provisional until SRC/SDCL confirms it."),
        ("Event Organizer", "Event-specific", "SRC Program Director who maintains proposal records, appoints High Committee members, configures the event, and reviews progress."),
        ("High Committee Member", "Event-specific", "Coordinates delegated event operations and may appoint Department Leaders or members only when granted that permission."),
        ("Department Leader", "Event department", "Manages own department, tasks, member attendance, borrowing decisions, and departmental reporting."),
        ("Committee Member", "Event department", "Works on assigned tasks, presents a committee QR, and requests equipment."),
        ("Visitor", "Anonymous event interaction", "Uses a shared event check-in QR without an EVENTRA account."),
    ], [3.3, 3.2, 9.7])
    add_callout(doc, "No new custodian role", "EVENTRA does not add an Equipment Custodian account role. The person permitted to physically release owner-controlled equipment, and whether a High Committee acceptance step precedes collection, remain confirmation items in the decision register.", PINK)

    doc.add_heading("3. Functional requirements", level=1)
    requirements = [
        ("PRO-01", "Proposal draft", "An eligible Event Organizer can create and edit a proposal draft."),
        ("PRO-02", "Proposal content", "A proposal can record title, objectives, dates, venue, estimated attendance, schedule, committee arrangement, budget summary, and supporting documents."),
        ("PRO-03", "Revision snapshots", "Each submission or resubmission creates an immutable proposal revision with author and timestamp."),
        ("PRO-04", "Review records", "The system stores reviewer comments, review actions, and recorded outcomes against the relevant revision."),
        ("PRO-05", "Status history", "Every proposal status change records the prior state, new state, actor, timestamp, and reason or comment where required."),
        ("PRO-06", "Provisional workflow", "Reviewer identities, allowed outcomes, and event-readiness rules remain configurable until SRC/SDCL validates the internal process."),
        ("PRO-07", "External authorization evidence", "EVENTRA may attach evidence of external approval, but does not issue formal event or budget authorization."),
        ("PRO-08", "Event record", "Authorized users maintain event dates, venue, schedule, seating sections, operational status, completion, and archive state."),
        ("COM-01", "Template copy", "Applying a committee template creates an independent event-owned copy."),
        ("COM-02", "Custom departments", "Authorized users can add, rename, order, or deactivate event departments without changing historical events or the source template."),
        ("COM-03", "Appointments", "The Event Organizer appoints High Committee members. Department Leader and member appointments follow granted event permissions."),
        ("COM-04", "Department boundary", "A Department Leader can manage members and records only within assigned departments."),
        ("COM-05", "Tasks", "Authorized users assign tasks with one accountable person, deadline, priority, status, and optional collaborators."),
        ("COM-06", "Task history", "Material task status, assignee, and deadline changes are timestamped for reporting."),
        ("ATT-01", "Committee credential", "Each active committee membership can receive an opaque event-specific QR credential."),
        ("ATT-02", "Committee scan", "An authorized Department Leader records attendance only for active members within permitted event and department scope."),
        ("ATT-03", "Duplicate prevention", "A duplicate committee attendance submission for the same configured attendance scope is rejected or handled idempotently."),
        ("ATT-04", "Shared visitor QR", "The Event Organizer can enable a shared event or event-day QR that opens a mobile-friendly anonymous check-in page."),
        ("ATT-05", "Anonymous check-in", "A visitor can submit a check-in without an account or personal identifier. The system records event, QR instance, timestamp, and technical anti-abuse metadata only where approved."),
        ("ATT-06", "Metric labelling", "Dashboards and exports label results as QR check-in submissions, not verified unique visitors or exact physical footfall."),
        ("INV-01", "Catalogue and ownership", "Inventory records item identity, category, QR reference, quantity or serialized asset, condition, active status, and owner: SDCL, SRC, MIIT Administration, or event-owned."),
        ("INV-02", "Borrowing request", "A Committee Member or other permitted user submits an event-linked request for item, quantity, need date, and expected return."),
        ("INV-03", "Department Leader decision", "The assigned Department Leader approves or rejects the borrowing request and records a reason where required."),
        ("INV-04", "No self-approval", "A requester cannot approve their own request."),
        ("INV-05", "Physical release gate", "Only an approved request can proceed to a handover record. The authorized handover actor and any prior High Committee step remain pending confirmation."),
        ("INV-06", "Issue and return", "The system records issued quantity, accountable receiver, date, returned quantity, return date, condition, and unresolved shortage."),
        ("INV-07", "Stock integrity", "Available stock cannot become negative or exceed total stock. Issue and return updates are transactional."),
        ("INV-08", "Android lookup", "An authorized Android user can scan an item QR to view permitted ownership, availability, and transaction actions."),
        ("KNO-01", "Structured report", "A Department Leader creates a post-event report prefilled from the department, tasks, checklists, and recorded outcomes."),
        ("KNO-02", "Guide proposal", "A report can propose a change to a reusable guide or template."),
        ("KNO-03", "Version creation", "An accepted change creates a new immutable guide version with author, effective date, source report, and change note."),
        ("KNO-04", "Historical integrity", "Events retain the exact guide version they used even after a newer version is published."),
        ("KNO-05", "Publication authority", "The role permitted to accept and publish a guide version remains configurable until confirmed."),
        ("ACC-01", "Authentication", "Protected web and Android functions require authenticated access through the shared backend."),
        ("ACC-02", "Institutional verification", "Student accounts verify control of an approved UniKL email domain. Verification does not itself grant SRC eligibility or event roles."),
        ("ACC-03", "Eligibility", "Only a permitted administrator can grant or revoke SRC Program Director eligibility."),
        ("ACC-04", "Event-scoped access", "Organizer, High Committee, Department Leader, and Committee Member capabilities derive from active event assignments."),
        ("ACC-05", "Audit trail", "Important proposal, permission, attendance, guide, and inventory actions record actor and timestamp without storing secrets or unnecessary visitor data."),
        ("AND-01", "Mandatory companion", "FYP2 includes a dedicated Android application written in Java or a supervisor-approved equivalent."),
        ("AND-02", "Shared backend", "The Android application uses the same REST API, authentication rules, and central database as the web application."),
        ("AND-03", "Limited mobile scope", "Android supports committee QR scanning, equipment QR lookup, and selected approved inventory actions. Administrative configuration remains web-first."),
    ]
    add_table(doc, ["ID", "Requirement", "Definition"], requirements, [2.2, 4.0, 10.0])

    doc.add_heading("4. Non-functional requirements", level=1)
    add_table(doc, ["Area", "Requirement"], [
        ("Security", "Hash passwords with the framework's adaptive encoder; enforce authorization on the server; protect sessions and CSRF-sensitive actions; keep secrets outside source control."),
        ("Privacy", "Collect no personal identity for anonymous visitor check-in. Minimize student data and restrict reports by role and assignment."),
        ("Reliability", "Use database transactions and unique constraints for attendance, proposal status history, borrowing approval, issue, return, and version publication."),
        ("Performance", "Prototype-scale list and validation requests should return promptly. Exact targets will be set in the evaluation plan after the deployment environment is known."),
        ("Compatibility", "Support current desktop and mobile browsers for the web client and a camera-enabled Android test device for the companion."),
        ("Accessibility", "Provide labelled controls, keyboard access for web administration, visible focus, readable contrast, and text alternatives for status conveyed by colour."),
        ("Maintainability", "Use modular services, repeatable database migrations, documented API contracts, Git version control, and automated tests for branching rules."),
        ("Auditability", "Keep immutable proposal revisions, status histories, guide versions, and transaction records where later changes must not rewrite history."),
    ], [3.4, 12.8])

    doc.add_heading("5. Acceptance conditions", level=1)
    add_numbered(doc, [
        "A proposal can move from draft to a new submitted revision without overwriting the earlier revision; comments and status history remain linked to the reviewed revision.",
        "A committee template can be applied and customized without changing the template or another event.",
        "A Department Leader cannot manage another department or scan an unrelated member's committee QR.",
        "A shared visitor QR accepts an anonymous submission and reports it only as a check-in submission.",
        "An Android scan validates event, department, membership, credential state, and duplicate rules through the shared backend.",
        "An inventory request cannot be issued before Department Leader approval, and the requester cannot approve it.",
        "Issue and return transactions preserve valid quantities and retain ownership and condition history.",
        "Publishing a new guide version does not change the version attached to a past event.",
        "Cross-event, cross-department, and inactive-account attempts are denied by server-side authorization tests.",
    ])

    doc.add_heading("6. Pending decisions and exclusions", level=1)
    doc.add_paragraph("The separate EVENTRA Scope and Authority Decision Register contains the proposed complexity reductions, use-case-based 60% target, portfolio model, visitor-foot-traffic design choices, and authority questions. This PRD does not convert those proposals into approved rules.")
    add_bullets(doc, [
        "Provisional: SRC internal proposal reviewer roles, outcome names, and event-readiness gate.",
        "Pending: physical equipment release permission and whether the earlier High Committee acceptance flow remains required.",
        "Pending: guide publication authority and SRC eligibility administrator.",
        "Deferred: event-day exception expansion such as reassignment, offline recovery, and last-minute operational overrides.",
        "Not in baseline: portfolio entities or automatic portfolio continuity until the proposed model is confirmed.",
    ])
    save(doc, DOC_OUT / "01_EVENTRA_PRD_Revision_2.0.docx")


def build_trd():
    doc = Document()
    configure_document(doc, "TRD")
    add_cover(doc, "TRD", "Technical Requirements Document")
    doc.add_heading("1. Technical baseline", level=1)
    doc.add_paragraph("EVENTRA uses a shared Java/Spring Boot backend and MySQL database. The responsive web application handles administration and reporting. A mandatory Android companion handles authorized committee QR scanning, equipment lookup, and selected inventory transactions. Both clients use the same REST API and server-side authorization rules.")
    add_baseline_note(doc)

    doc.add_heading("2. Logical architecture", level=1)
    add_table(doc, ["Layer", "Technology and responsibility"], [
        ("Web client", "HTML, CSS, JavaScript, Bootstrap, and server-rendered Thymeleaf pages where suitable."),
        ("Android client", "Java Android application with camera QR scanning, authenticated REST calls, and limited offline-free workflows."),
        ("API and application", "Java 17 or host-compatible version, Spring Boot, Spring MVC/REST, validation, workflow services, and permission checks."),
        ("Security", "Spring Security, session authentication for web, token-based Android API access if adopted, adaptive password hashing, and event/department authorization."),
        ("Persistence", "Spring Data JPA/Hibernate, MySQL, database migrations through Flyway or equivalent."),
        ("QR", "ZXing or compatible generator; Android-compatible scanner; opaque server-resolved credentials and public visitor-check-in tokens."),
        ("Build and test", "Maven, JUnit, Spring Boot Test/MockMvc, database integration tests, Android tests, and manual device trials."),
    ], [4.0, 12.2])

    doc.add_heading("2.1 Client allocation", level=2)
    add_table(doc, ["Web", "Android companion"], [
        ("Proposal records, revisions, review records, and status history", "Authenticate against shared backend"),
        ("Committee templates, departments, assignments, tasks, and guides", "Scan committee attendance QR"),
        ("Visitor QR setup and anonymous landing page", "Validate event and department scanning scope"),
        ("Inventory catalogue, request approval, and full history", "Scan equipment QR and show permitted item information"),
        ("Reports, guide publication, user administration, and audit review", "Perform selected approved issue/return actions after authority confirmation"),
    ], [8.1, 8.1])

    doc.add_heading("3. Service components", level=1)
    add_table(doc, ["Component", "Responsibilities"], [
        ("Identity and access", "Accounts, verification, eligibility, event assignments, department scope, web sessions, Android authentication, and deactivation."),
        ("Proposal", "Proposal records, immutable revisions, documents, review comments/actions, recorded outcomes, status history, and external authorization evidence."),
        ("Event operations", "Events, schedules, seating sections, committee copies, departments, appointments, tasks, and progress."),
        ("Attendance", "Committee credentials, scan validation, accepted records, anonymous visitor QR instances, check-in submissions, and summaries."),
        ("Inventory", "Owners, items/assets, QR references, requests, approval decisions, issue/return records, condition, and availability."),
        ("Knowledge", "Reports, report-to-task references, guide change proposals, immutable versions, publication, and event-version bindings."),
        ("Audit and reporting", "Security-relevant events, business histories, exports, and evaluation evidence."),
    ], [4.2, 12.0])

    doc.add_heading("4. Technical requirements", level=1)
    tech_reqs = [
        ("TR-01", "Use Spring Boot with a host-compatible Java version; target Java 17 or newer when deployment permits."),
        ("TR-02", "Use MySQL with foreign keys, unique constraints, transactions, and indexes for operational queries."),
        ("TR-03", "Separate controller, application/service, domain validation, and persistence responsibilities."),
        ("TR-04", "Enforce authorization in services or method-level security in addition to route protection."),
        ("TR-05", "Treat administrator status and institutional approval authority as different concepts."),
        ("TR-06", "Store proposal revisions as immutable snapshots; store comments and review actions against a specific revision."),
        ("TR-07", "Represent proposal statuses with a controlled configuration that can be revised after stakeholder validation without rewriting revision history."),
        ("TR-08", "Keep external approval evidence separate from internal review actions."),
        ("TR-09", "Generate cryptographically random committee QR tokens and store only a hash where practical."),
        ("TR-10", "Generate a separate public token for each enabled visitor QR instance; do not embed personal or administrative data."),
        ("TR-11", "Committee attendance insertion and duplicate checks occur in one transaction and are backed by a unique constraint for the configured attendance scope."),
        ("TR-12", "Anonymous visitor check-ins store no account or direct identity. Rate limiting and optional browser-level duplicate controls require privacy approval."),
        ("TR-13", "Inventory approval, issue, and return are separate state transitions. An approved request alone does not prove physical release authority."),
        ("TR-14", "Prevent self-approval and verify Department Leader assignment at the time of approval."),
        ("TR-15", "Lock or otherwise protect affected stock records during issue and return updates to prevent oversubscription."),
        ("TR-16", "Guide publication creates a new version and never updates a historical version in place."),
        ("TR-17", "Android and web use the same authorization policy and return consistent business error codes."),
        ("TR-18", "Run schema changes through repeatable, versioned migrations; do not rely on production auto-update."),
        ("TR-19", "Use HTTPS for deployed credentials, camera workflows, and API traffic. Keep secrets outside the repository."),
        ("TR-20", "Log failures without recording passwords, tokens, QR payloads, or anonymous visitor fingerprints."),
    ]
    add_table(doc, ["ID", "Requirement"], tech_reqs, [2.2, 14.0])

    doc.add_heading("5. API surface", level=1)
    add_table(doc, ["Resource group", "Representative operations", "Authorization"], [
        ("/api/proposals", "Create draft; create revision; submit; comment; record status; attach evidence", "Organizer plus provisional reviewer permissions"),
        ("/api/events", "Read/update event; schedule; sections; archive", "Event assignment and event state"),
        ("/api/committees", "Apply template; manage departments; appoint users; manage tasks", "Organizer, permitted High Committee, own Department Leader scope"),
        ("/api/attendance", "Issue committee credential; validate scan; list summary", "Assigned member or authorized scanner"),
        ("/public/check-in", "Read enabled event page; submit anonymous check-in", "Public token, enabled window, throttling"),
        ("/api/inventory", "Read item; submit request; decide; issue; return; history", "Event and inventory permissions; state transition checks"),
        ("/api/guides", "Read version; propose revision; publish version", "Event assignment; publication authority provisional"),
    ], [3.4, 7.8, 5.0])

    doc.add_heading("6. Security and privacy controls", level=1)
    add_bullets(doc, [
        "Use adaptive password hashes and secure reset tokens. Never store plaintext credentials.",
        "Apply CSRF protection to session-authenticated state changes and secure cookie attributes in deployment.",
        "Validate all payloads and reject unknown workflow transitions on the server.",
        "Check event, department, current assignment, account status, and resource ownership for each privileged action.",
        "Do not include student numbers, names, email addresses, or permissions in QR content.",
        "Restrict logs and exports; define retention for proposal attachments, attendance, audit records, and anonymous check-ins before deployment.",
        "Rate-limit public check-in and authentication endpoints. Treat IP addresses as sensitive operational metadata if retained.",
    ])

    doc.add_heading("7. Testing requirements", level=1)
    add_table(doc, ["Level", "Required coverage"], [
        ("Unit", "State transitions, revision creation, role checks, template isolation, duplicate QR handling, stock calculations, and guide version rules."),
        ("Integration", "Controller-to-database workflows for proposal revision/review, committee assignment, Android scan, visitor check-in, inventory approval/issue/return, and guide publication."),
        ("Security", "Unauthenticated, inactive, cross-event, cross-department, self-approval, wrong-event QR, replay, and privilege-escalation attempts."),
        ("Android", "Authentication expiry, camera permission denied, invalid QR, network error, duplicate scan, item lookup, and server error presentation."),
        ("Usability", "Representative users complete proposal revision, committee setup, QR scan, borrowing approval, and return recording."),
        ("Deployment", "Java runtime, MySQL, migrations, HTTPS, camera access, Android reachability, configuration, logging, restart, and backup procedure."),
    ], [3.2, 13.0])

    doc.add_heading("8. Technical gates and unresolved rules", level=1)
    add_bullets(doc, [
        "Confirm UniKL hosting access, Java version, MySQL access, HTTPS, ports, storage, email delivery, and Android network reachability.",
        "Confirm SRC reviewer roles and event-readiness transitions before hard-coding workflow permissions.",
        "Confirm physical release permission and the prior High Committee acceptance flow before enabling issue endpoints in production-like demonstrations.",
        "Do not create a custodian account role; configure an existing authorized actor after confirmation.",
        "Do not add portfolio tables until the model in the decision register is approved.",
        "Do not expand event-day exception handling in this revision.",
    ])
    save(doc, DOC_OUT / "02_EVENTRA_TRD_Revision_2.0.docx")


def build_bsd():
    doc = Document()
    configure_document(doc, "BSD")
    add_cover(doc, "BSD", "Backend Schema Document")
    doc.add_heading("1. Modelling approach", level=1)
    doc.add_paragraph("This document defines the logical relational model for the revised EVENTRA baseline. It is implementation-ready guidance rather than a final SQL migration. The design preserves history through immutable proposal revisions, status histories, transaction records, and guide versions. Portfolio entities are intentionally excluded until the decision register is confirmed.")
    add_baseline_note(doc)

    doc.add_heading("2. Core conventions", level=1)
    add_bullets(doc, [
        "Use BIGINT or UUID identifiers consistently across all tables.",
        "Use UTC timestamps in storage and display Asia/Kuala_Lumpur time to users.",
        "Use created_at and updated_at on mutable operational records; use append-only records for histories and versions.",
        "Use optimistic version columns or row locking for approval and stock state transitions.",
        "Store QR token hashes where a QR grants access; never store personal data inside QR payloads.",
        "Represent event roles through assignments rather than global role flags, except system administration and eligibility privileges.",
    ])

    doc.add_heading("3. Entity catalogue", level=1)
    entities = [
        ("users", "id PK; full_name; email UNIQUE; password_hash; account_status; email_verified_at; created_at; updated_at", "Authenticated identity. Visitors are not users."),
        ("system_privileges", "user_id FK; privilege_code; granted_by; granted_at; revoked_at; PK(user_id, privilege_code, granted_at)", "System Administrator and eligibility-management privileges."),
        ("src_eligibility", "id PK; user_id FK; eligibility_type; valid_from; valid_until; status; granted_by FK; note", "Eligibility such as PROGRAM_DIRECTOR. Does not assign an event role."),
        ("events", "id PK; title; description; venue; start_at; end_at; status; created_by FK; completed_at; archived_at", "Operational event record created from an accepted or otherwise permitted proposal stage."),
        ("event_role_assignments", "id PK; event_id FK; user_id FK; role_code; active_from; active_until; assigned_by FK; status", "Organizer, High Committee, Department Leader, and Committee Member event roles."),
        ("proposals", "id PK; organizer_user_id FK; current_revision_id FK NULL; current_status_code; created_at; archived_at", "Stable proposal identity."),
        ("proposal_revisions", "id PK; proposal_id FK; revision_no; snapshot_json or normalized fields; submitted_by FK; created_at; submitted_at; UNIQUE(proposal_id, revision_no)", "Immutable draft/submission snapshot."),
        ("proposal_documents", "id PK; revision_id FK; document_type; storage_key; original_name; checksum; uploaded_by FK; uploaded_at", "Files belonging to a specific revision."),
        ("proposal_review_records", "id PK; revision_id FK; reviewer_user_id FK; action_code; comment; created_at", "Comment, revision request, or recorded outcome. Reviewer authority is provisional."),
        ("proposal_status_history", "id PK; proposal_id FK; revision_id FK NULL; from_status; to_status; changed_by FK; reason; changed_at", "Append-only status transitions."),
        ("external_authorization_evidence", "id PK; proposal_id FK; evidence_type; reference_no; storage_key; recorded_by FK; recorded_at", "Evidence only. EVENTRA does not issue official authorization."),
        ("committee_templates", "id PK; name; description; event_type; version_no; active; created_by FK; created_at", "Reusable committee template header."),
        ("template_departments", "id PK; template_id FK; name; description; sort_order", "Departments in a reusable template."),
        ("event_departments", "id PK; event_id FK; source_template_department_id FK NULL; name; description; sort_order; active", "Independent event-owned department copy."),
        ("department_memberships", "id PK; event_department_id FK; user_id FK; member_role; status; joined_at; ended_at; UNIQUE(active department,user)", "Department-level assignment and scope."),
        ("tasks", "id PK; event_id FK; event_department_id FK; title; description; accountable_user_id FK; due_at; priority; status; created_by FK; completed_at", "One accountable person per task; collaborators use a separate table if approved."),
        ("task_history", "id PK; task_id FK; changed_by FK; change_type; from_value; to_value; changed_at", "Material status, assignee, and deadline changes."),
        ("guide_series", "id PK; template_department_id FK NULL; name; active; created_by FK", "Stable identity for reusable guidance."),
        ("guide_versions", "id PK; guide_series_id FK; version_no; purpose; sop_text; checklist_text; deliverables_text; source_report_id FK NULL; change_note; published_by FK; published_at; UNIQUE(series, version)", "Immutable reusable guide versions."),
        ("event_department_guides", "id PK; event_department_id FK; guide_version_id FK; attached_at", "Exact version used by an event department."),
        ("committee_qr_credentials", "id PK; department_membership_id FK; token_hash UNIQUE; active; issued_at; expires_at; revoked_at", "Opaque committee credential."),
        ("attendance_scopes", "id PK; event_id FK; name; starts_at; ends_at; active", "Configured committee attendance session or scope."),
        ("committee_attendance", "id PK; attendance_scope_id FK; membership_id FK; scanner_user_id FK; recorded_at; source_client; UNIQUE(scope, membership)", "Accepted committee attendance records."),
        ("visitor_qr_instances", "id PK; event_id FK; public_token_hash UNIQUE; label; opens_at; closes_at; active; created_by FK", "Shared anonymous visitor QR for an event or event day."),
        ("visitor_checkins", "id PK; visitor_qr_instance_id FK; submitted_at; coarse_category NULL; anti_abuse_key_hash NULL", "Anonymous submissions. No user or direct identity FK."),
        ("inventory_owners", "id PK; owner_code UNIQUE; owner_name; owner_type; active", "SDCL, SRC, MIIT Administration, or event-owned."),
        ("inventory_items", "id PK; owner_id FK; item_code UNIQUE; name; category; tracking_mode; total_quantity; available_quantity; condition_status; active", "Catalogue and countable stock header."),
        ("inventory_assets", "id PK; inventory_item_id FK; asset_tag UNIQUE; qr_token_hash UNIQUE; condition_status; active", "Optional serialized item instance."),
        ("borrow_requests", "id PK; event_id FK; event_department_id FK; requester_user_id FK; needed_at; expected_return_at; purpose; status; created_at", "Request header."),
        ("borrow_request_lines", "id PK; request_id FK; inventory_item_id FK; asset_id FK NULL; quantity; requested_condition_note", "Requested items."),
        ("borrow_decisions", "id PK; request_id FK; decided_by FK; decision; reason; decided_at", "Department Leader approval/rejection; enforce no self-approval."),
        ("inventory_issues", "id PK; request_id FK; recorded_by FK; receiver_user_id FK; issued_at; note", "Physical handover record. The permitted recorder is pending confirmation."),
        ("inventory_issue_lines", "id PK; issue_id FK; request_line_id FK; asset_id FK NULL; quantity; condition_out", "Issued quantity or serialized asset."),
        ("inventory_returns", "id PK; issue_id FK; recorded_by FK; returned_by FK; returned_at; note", "Return header."),
        ("inventory_return_lines", "id PK; return_id FK; issue_line_id FK; quantity; condition_in; resolution_status", "Returned, damaged, missing, or unresolved quantity."),
        ("event_reports", "id PK; event_id FK; event_department_id FK; submitted_by FK; status; summary; challenges; responses; effective_practices; suggestions; submitted_at", "Structured departmental report."),
        ("report_task_refs", "report_id FK; task_id FK; outcome_note; PK(report_id, task_id)", "Connects Module 02 task evidence to Module 05."),
        ("guide_change_proposals", "id PK; report_id FK; guide_series_id FK; proposed_content; reason; status; reviewed_by FK NULL; reviewed_at NULL", "Suggested future guidance change."),
        ("audit_events", "id PK; actor_user_id FK NULL; event_id FK NULL; action_code; entity_type; entity_id; outcome; occurred_at; safe_details_json", "Security and business audit without sensitive token content."),
    ]
    add_table(doc, ["Table", "Key fields and constraints", "Purpose"], entities, [3.2, 8.1, 4.9])

    doc.add_heading("4. Relationship and integrity rules", level=1)
    rules = [
        ("Proposal history", "One proposal has many revisions, review records, status changes, documents, and external evidence. Reviews point to the exact revision reviewed."),
        ("Event creation", "An event may reference the originating proposal, but formal external authorization is never inferred from an internal status."),
        ("Template isolation", "Applying a template copies departments and binds explicit guide versions. Later template edits do not modify event copies."),
        ("Role scope", "Event role and department membership must be active at the action time. A global account role cannot substitute for an event assignment."),
        ("Committee attendance", "One accepted record per attendance scope and membership. Scanner must lead the relevant department or hold an explicit permission."),
        ("Visitor anonymity", "visitor_checkins has no user_id, name, email, student number, or phone field. A browser-level anti-abuse key is optional and hashed."),
        ("Borrowing", "A request needs a Department Leader approval before issue. The requester cannot decide. Handover authority remains a configurable permission pending confirmation."),
        ("Stock", "Issued open quantity plus available quantity cannot exceed total quantity. Transactions lock affected stock or serialized assets."),
        ("Guide history", "Published guide_versions are immutable. A new change creates the next version. Historical event bindings remain unchanged."),
    ]
    add_table(doc, ["Area", "Rule"], rules, [3.4, 12.8])

    doc.add_heading("5. Suggested indexes", level=1)
    add_table(doc, ["Table", "Indexes"], [
        ("proposals", "(organizer_user_id, current_status_code); (created_at)"),
        ("proposal_revisions", "UNIQUE(proposal_id, revision_no); (submitted_at)"),
        ("proposal_review_records", "(revision_id, created_at); (reviewer_user_id, created_at)"),
        ("proposal_status_history", "(proposal_id, changed_at)"),
        ("event_role_assignments", "(event_id, role_code, status); (user_id, status)"),
        ("event_departments", "(event_id, active); UNIQUE(event_id, name) where supported/appropriate"),
        ("department_memberships", "(event_department_id, status); (user_id, status)"),
        ("tasks", "(event_id, status); (event_department_id, due_at); (accountable_user_id, status)"),
        ("committee_attendance", "UNIQUE(attendance_scope_id, membership_id); (scanner_user_id, recorded_at)"),
        ("visitor_checkins", "(visitor_qr_instance_id, submitted_at); optional (anti_abuse_key_hash, submitted_at)"),
        ("inventory_items", "(owner_id, active); (category, active)"),
        ("borrow_requests", "(event_id, status); (event_department_id, status); (requester_user_id, created_at)"),
        ("inventory_issues", "(request_id); (receiver_user_id, issued_at)"),
        ("guide_versions", "UNIQUE(guide_series_id, version_no); (published_at)"),
    ], [4.6, 11.6])

    doc.add_heading("6. State models", level=1)
    add_table(doc, ["Aggregate", "Candidate states", "Authority note"], [
        ("Proposal", "DRAFT, SUBMITTED, UNDER_REVIEW, REVISION_REQUESTED, OUTCOME_RECORDED, WITHDRAWN, ARCHIVED", "State names and transitions are provisional until SRC/SDCL validation."),
        ("Borrow request", "DRAFT, SUBMITTED, APPROVED, REJECTED, CANCELLED, ISSUED, PARTIALLY_RETURNED, RETURNED, UNRESOLVED", "Department Leader decides. Issue authority and prior High Committee step remain open."),
        ("Guide change", "PROPOSED, UNDER_REVIEW, ACCEPTED, REJECTED, PUBLISHED", "Review and publication roles remain open."),
        ("Task", "NOT_STARTED, IN_PROGRESS, BLOCKED, COMPLETED, CANCELLED", "No event-day exception expansion is added in this revision."),
    ], [3.2, 6.6, 6.4])

    doc.add_heading("7. Excluded pending structures", level=1)
    add_callout(doc, "Portfolio model", "No portfolio tables or event foreign keys are included in this baseline. The decision register proposes a term-aware portfolio model for approval. If accepted, revise this BSD before migration implementation.", PINK)
    add_bullets(doc, [
        "No permanent custodian role or custodian table.",
        "No official university signature or budget-approval workflow tables.",
        "No visitor identity or individual visitor registration table.",
        "No event-day exception, offline synchronization, GPS, biometric, procurement, or financial accounting schema.",
    ])
    save(doc, DOC_OUT / "03_EVENTRA_BSD_Revision_2.0.docx")


def build_ipd():
    doc = Document()
    configure_document(doc, "IPD")
    add_cover(doc, "IPD", "Implementation Plan Document")
    doc.add_heading("1. Delivery strategy", level=1)
    doc.add_paragraph("EVENTRA will use an iterative and incremental approach. Each increment delivers a tested vertical slice across database, backend, web or Android client, and authorization. The separate decision register defines the proposed 60% use-case target. This plan references that target without treating its unresolved authority choices as approved.")
    add_baseline_note(doc)

    doc.add_heading("2. Work packages", level=1)
    packages = [
        ("WP0", "Decision closure and traceability", "Confirm proposal reviewers, event-readiness rules, physical release permission, prior High Committee flow, guide publisher, and hosting. Maintain requirement-to-test traceability.", "Signed decision register or recorded supervisor/stakeholder responses."),
        ("WP1", "Foundation and security", "Project structure, configuration, database migration baseline, accounts, email verification, privileges, event assignments, sign-in, and audit framework.", "Web sign-in and protected API with access tests."),
        ("WP2", "Proposal records and event core", "Proposal draft, revisions, attachments, review records, status history, external evidence, and event creation/details.", "Revision history and provisional review workflow demonstrated without claiming formal approval."),
        ("WP3", "Committee and tasks", "Template copy, event departments, appointments, own-department boundary, tasks, deadlines, and history.", "Template isolation and cross-department denial tests pass."),
        ("WP4", "Android foundation and committee QR", "Android authentication, camera permissions, individual committee QR, server validation, duplicate handling, and attendance summary.", "Mandatory Android scan works end to end on a physical device."),
        ("WP5", "Anonymous visitor check-in", "Shared public QR instance, mobile page, anonymous submission, rate limiting, and accurately labelled summary.", "No-account check-in works; schema contains no visitor identity."),
        ("WP6", "Inventory catalogue and approval", "Owners, items/assets, QR lookup, borrowing request, Department Leader decision, and no-self-approval rule.", "Web request/decision and Android equipment lookup work end to end."),
        ("WP7", "Inventory issue and return", "Handover, return, condition, shortage, and stock integrity after authority decisions are confirmed.", "Concurrent stock and return tests pass; actor matches confirmed rule."),
        ("WP8", "Reports and guide versioning", "Task-backed departmental report, guide change proposal, review, new version, and historical event binding.", "New version publishes without changing a past event's guide."),
        ("WP9", "Integration and evaluation", "Cross-module reporting, security testing, usability, Android/API integration, deployment validation, and defect repair.", "Evaluation evidence and traceability matrix complete."),
        ("WP10", "Submission", "Technical documentation, user guide, thesis evidence, demonstration script, and final defense deck.", "Submission-ready package and rehearsed demo."),
    ]
    add_table(doc, ["WP", "Increment", "Scope", "Exit evidence"], packages, [1.4, 3.2, 7.0, 4.6])

    doc.add_heading("3. Recommended sequence", level=1)
    add_table(doc, ["Stage", "Primary result", "Dependencies"], [
        ("A", "WP0 decisions plus WP1 secure foundation", "Supervisor and stakeholder access"),
        ("B", "WP2 proposal revision trail and event core", "Provisional workflow configuration; no formal approval claim"),
        ("C", "WP3 committee structure and tasks", "Event records and assignments"),
        ("D", "WP4 Android committee scan", "Shared API, active memberships, HTTPS/test network"),
        ("E", "WP5 visitor check-in and WP6 inventory approval", "Public token design and Department Leader assignment"),
        ("F", "60% use-case evidence checkpoint", "Fifteen target use cases accepted according to the decision register"),
        ("G", "WP7 issue/return after authority confirmation", "Physical release and High Committee decision"),
        ("H", "WP8 knowledge transfer", "Completed tasks and confirmed guide publisher"),
        ("I", "WP9-WP10 evaluation and submission", "Integrated stable build"),
    ], [1.6, 7.0, 6.6])

    doc.add_heading("4. Definition of done", level=1)
    add_numbered(doc, [
        "Requirement and acceptance criteria are linked to one or more automated or documented manual tests.",
        "Server-side permission tests cover unauthenticated, inactive, cross-event, cross-department, and self-approval attempts.",
        "Database constraints protect the rule where a race condition could bypass application validation.",
        "Web and Android error states explain the next action without exposing sensitive details.",
        "A physical Android device has completed the relevant scan or lookup flow through the shared backend.",
        "The feature has test data, a demonstration path, and documentation that matches the implemented behavior.",
        "Any provisional rule remains labelled in the interface, test evidence, and thesis until confirmed.",
    ])

    doc.add_heading("5. Verification matrix", level=1)
    add_table(doc, ["Area", "Positive", "Negative and boundary", "Evidence"], [
        ("Proposal", "Create revision and record review", "Review wrong revision; invalid transition; unauthorized actor", "Service tests, integration tests, revision-history screenshots"),
        ("Committee", "Copy template and assign department", "Cross-event edit; leader edits other department", "Database isolation test and access test"),
        ("Committee QR", "Android scan records attendance", "Duplicate; wrong event; inactive member; unauthorized scanner; camera denied", "Device video/screenshots and API/database assertions"),
        ("Visitor QR", "Anonymous check-in records submission", "Closed QR; invalid token; rate limit; no identity fields", "Public-page test and schema/privacy review"),
        ("Inventory", "Request and Department Leader decision", "Self-approval; wrong department; excess quantity; concurrent issue", "State transition tests and transactional database test"),
        ("Guide", "Publish next version", "Edit published version; change historical event binding; unauthorized publish", "Version-integrity test"),
        ("Deployment", "Web and Android reach server over HTTPS", "Restart, expired credentials, unavailable DB, misconfiguration", "Deployment checklist and recovery notes"),
    ], [2.5, 4.4, 5.5, 3.8])

    doc.add_heading("6. Major risks and controls", level=1)
    add_table(doc, ["Risk", "Control", "Trigger for escalation"], [
        ("Scope exceeds FYP capacity", "Use the 25-use-case inventory and 15-use-case checkpoint; defer advanced reporting and exceptions.", "A target use case lacks an end-to-end test by the planned checkpoint."),
        ("Authority is guessed", "Keep roles configurable and block issue/publish functions until decisions are recorded.", "Different stakeholders describe different approvers or handover actors."),
        ("Android work starts too late", "Build Android authentication and a thin API scan slice immediately after committee membership.", "No physical-device scan by the first FYP2 integration checkpoint."),
        ("Hosting does not support the stack", "Run the hosting gate early and keep an approved local/demo fallback.", "Java, MySQL, HTTPS, ports, or email cannot be provided."),
        ("QR metrics overclaim attendance", "Label visitor results as submissions and keep committee and visitor flows separate.", "A report or slide calls visitor submissions unique attendees or physical footfall."),
        ("Stock becomes inconsistent", "Use transitions, transactions, constraints, locking, and concurrency tests.", "Available quantity becomes negative or two issues reserve the same stock."),
        ("Documentation diverges from build", "Update the traceability matrix at each increment and demonstrate only implemented behavior.", "Requirement, schema, interface, and test use different states or actor names."),
    ], [4.2, 7.8, 4.2])

    doc.add_heading("7. Explicit exclusions from this plan", level=1)
    add_bullets(doc, [
        "Event-day exception expansion, offline synchronization, reassignment recovery, and operational contingency automation.",
        "Formal university event, signature, budget, finance, or procurement approval.",
        "A separate custodian role.",
        "Portfolio implementation before the proposed term-aware model is approved.",
        "Individual visitor accounts, biometric verification, GPS proof, exact footfall claims, iOS, or a complete mobile administration client.",
    ])
    save(doc, DOC_OUT / "04_EVENTRA_IPD_Revision_2.0.docx")


def build_decision_register():
    doc = Document()
    configure_document(doc, "Decision Register")
    add_cover(doc, "DEC", "Scope, Complexity, and Authority Decision Register", "Working decision document; proposed items require confirmation")
    doc.add_heading("1. How to use this document", level=1)
    doc.add_paragraph("This register separates the approved baseline from recommendations and unresolved rules. Confirmed items may be implemented. Proposed and open items must receive an explicit decision before they change the PRD, schema, permissions, or demonstration claims.")
    add_table(doc, ["Status", "Meaning"], [
        ("CONFIRMED", "Supported by the approval-amended proposal, amended Chapter 1, or the user's explicit amendment."),
        ("PROPOSED", "Recommended for feasibility or clarity; not yet an approved product rule."),
        ("OPEN", "An authority or workflow decision is still required."),
        ("DEFERRED", "Excluded from the current baseline and implementation plan."),
    ], [3.0, 13.2])

    doc.add_heading("2. Confirmed baseline", level=1)
    add_table(doc, ["ID", "Confirmed decision"], [
        ("C-01", f"Approved project title remains: {TITLE}."),
        ("C-02", "EVENTRA remains an integrated six-module academic prototype for SRC-managed events at UniKL MIIT, with SDCL as an institutional stakeholder."),
        ("C-03", "The web application is primary and a dedicated Android companion is mandatory for FYP2."),
        ("C-04", "Proposal records include revisions, review records/comments, status history, and external authorization evidence; formal university approval stays outside EVENTRA."),
        ("C-05", "Visitor foot-traffic uses a shared anonymous QR without a permanent visitor account."),
        ("C-06", "Committee attendance uses individual event-specific QR credentials and an authorized Department Leader scanner."),
        ("C-07", "Department Leader approval is required for departmental inventory requests."),
        ("C-08", "No new Equipment Custodian role will be introduced."),
        ("C-09", "Reusable guides use versioning; later revisions do not rewrite the guide attached to a historical event."),
        ("C-10", "Event-day exception expansion is excluded from this revision."),
    ], [2.0, 14.2])

    doc.add_heading("3. Proposed complexity reductions", level=1)
    doc.add_paragraph("Recommended approval: adopt these limits to keep all six modules visible while reducing depth. Each recommendation preserves the academic integration contribution and removes a costly edge case or duplicate surface.")
    reductions = [
        ("R-01", "Proposal", "Store records, revisions, comments, status, and evidence. Do not automate official signatures, budget approval, or campus routing."),
        ("R-02", "Workflow", "Use a small configurable candidate status set. Avoid a general-purpose workflow builder."),
        ("R-03", "Committees", "Use one accountable person per task; collaborators are optional and may be deferred."),
        ("R-04", "Templates", "Copy a reusable structure into the event. Do not synchronize later template edits back into existing events."),
        ("R-05", "Attendance", "Keep only two QR flows: individual committee attendance and shared anonymous visitor submission."),
        ("R-06", "Visitor metrics", "Report submissions and time distribution. Do not claim unique people or add identity verification."),
        ("R-07", "Inventory", "Support request, Department Leader decision, issue, return, condition, and owner. Exclude procurement and financial accounting."),
        ("R-08", "Assets", "Use countable stock by default. Add serialized assets only for equipment that needs individual QR identity."),
        ("R-09", "Knowledge", "Generate one structured department report and one guide-change proposal workflow. Avoid a broad document-management system."),
        ("R-10", "Android", "Limit Android to authentication, committee scanning, equipment lookup, and selected approved inventory actions."),
        ("R-11", "Reporting", "Use essential tables and counts. Defer advanced analytics, configurable dashboards, and complex exports."),
        ("R-12", "Operations", "Defer event-day exception handling, offline synchronization, GPS, biometric verification, AI, and iOS."),
    ]
    add_table(doc, ["ID", "Area", "Proposed limit"], reductions, [1.7, 2.8, 11.7])

    doc.add_heading("4. Proposed 60% use-case completion plan", level=1)
    doc.add_paragraph("Measure completion by testable use cases, not by modules. The proposed inventory has 25 use cases. Fifteen accepted use cases equal 60%. A use case counts only when its positive path, main rejection path, authorization rule, persistence, and demonstration evidence are complete.")
    use_cases = [
        ("UC-01", "Sign in and sign out", "60% target"),
        ("UC-02", "Verify institutional email and administer SRC eligibility", "Later"),
        ("UC-03", "Create and edit a proposal draft", "60% target"),
        ("UC-04", "Create and submit a proposal revision", "60% target"),
        ("UC-05", "Record a proposal review comment, outcome, and status history", "60% target, provisional reviewer"),
        ("UC-06", "Create operational event details and seating sections", "Later"),
        ("UC-07", "Apply a committee template to an event", "60% target"),
        ("UC-08", "Customize event departments without changing the template", "60% target"),
        ("UC-09", "Assign event and department members", "60% target"),
        ("UC-10", "Create, assign, and update a task", "60% target"),
        ("UC-11", "View the guide version attached to an event department", "Later"),
        ("UC-12", "Issue an individual committee QR credential", "60% target"),
        ("UC-13", "Scan committee attendance in Android with permission and duplicate checks", "60% target"),
        ("UC-14", "Submit an anonymous visitor check-in through a shared QR", "60% target"),
        ("UC-15", "View attendance and visitor-submission summaries", "Later"),
        ("UC-16", "Create inventory owners/items and QR references", "60% target"),
        ("UC-17", "Submit an inventory borrowing request", "60% target"),
        ("UC-18", "Approve or reject a request as Department Leader", "60% target"),
        ("UC-19", "Record physical issue against an approved request", "Later, authority open"),
        ("UC-20", "Record return, condition, and unresolved quantity", "Later"),
        ("UC-21", "Look up an equipment QR in Android", "60% target"),
        ("UC-22", "Create a department report from Module 02 task data", "Later"),
        ("UC-23", "Propose a new guide version from a report", "Later"),
        ("UC-24", "Review and publish a new immutable guide version", "Later, authority open"),
        ("UC-25", "Review audit and cross-module event summary", "Later"),
    ]
    add_table(doc, ["Use case", "Outcome", "Plan"], use_cases, [2.0, 10.0, 4.2])
    add_callout(doc, "Checkpoint logic", "The 60% target deliberately stops inventory at Department Leader approval and Android lookup. It does not implement physical release before the release actor and prior High Committee flow are confirmed. It still demonstrates all core technical layers and both web and Android clients.", SAGE)

    doc.add_heading("5. Proposed portfolio model", level=1)
    doc.add_paragraph("The user's operational concept is valid: events belong to a continuing SRC portfolio even when the Program Director changes. The most comprehensive model separates the enduring portfolio identity from the SRC term and from the people assigned to it.")
    add_table(doc, ["Entity", "Purpose", "Proposed fields or relationship"], [
        ("Portfolio catalogue", "Stable institutional category such as Academic and Spiritual or Welfare", "id, code, name, description, active"),
        ("SRC term", "A specific council administration", "id, label, starts_on, ends_on, status"),
        ("Term portfolio", "Portfolio as operated during one SRC term", "term_id + portfolio_catalog_id; optional term-specific name, objectives, and status"),
        ("Portfolio assignment", "People responsible during a period", "term_portfolio_id, user_id, assignment_role, starts_on, ends_on"),
        ("Event link", "Keeps the event under its portfolio despite personnel changes", "event.term_portfolio_id"),
        ("Continuity view", "Shows previous events, guides, and lessons across terms", "Query by portfolio_catalog_id across term portfolios"),
    ], [3.2, 6.0, 7.0])
    add_callout(doc, "Recommendation", "Approve a two-level portfolio model: one stable portfolio catalogue plus one term-specific portfolio instance. This avoids treating a changing Program Director as the owner of the event and preserves continuity across SRC terms.", SAGE)
    add_table(doc, ["Decision needed", "Options", "Recommended answer"], [
        ("Are portfolios recreated every SRC term?", "Single permanent record; or term instance linked to a permanent catalogue", "Term instance linked to permanent catalogue"),
        ("Can one event belong to more than one portfolio?", "One primary portfolio; or many-to-many", "One primary portfolio for baseline; optional collaborators later"),
        ("Who may assign an event to a portfolio?", "System Administrator; SRC President/authorized leader; Program Director", "Confirm real SRC authority before implementation"),
        ("Can portfolio names change?", "Edit in place; or version/display alias by term", "Keep stable catalogue code and allow term-specific display name"),
    ], [4.3, 6.0, 5.9])

    doc.add_heading("6. Visitor foot-traffic design", level=1)
    doc.add_paragraph("The shared anonymous QR is confirmed. The details below are proposed so the system collects a useful signal without presenting it as verified physical attendance.")
    add_numbered(doc, [
        "The Event Organizer enables one QR instance for an event or event day and defines its open and close time.",
        "EVENTRA generates a random public URL and QR. The QR contains no event permissions or personal data.",
        "A visitor scans the QR and sees the event name, privacy notice, and one check-in action. No account, name, email, student number, or phone number is required.",
        "The backend records the QR instance and timestamp. An optional broad visitor category may be added only if the supervisor and SDCL approve its purpose.",
        "The dashboard reports total submissions and submissions by time band. It labels them QR check-in submissions and states that links can be shared or scanned remotely.",
        "Rate limiting protects the endpoint. An optional hashed browser token can reduce immediate repeats, but it does not establish unique people and requires a privacy/retention decision.",
    ])
    add_table(doc, ["Open choice", "Low-complexity recommendation"], [
        ("One QR per event or per day", "Use one QR instance per event day for multi-day events; use one instance for a single-day event."),
        ("Form fields", "Start with a one-tap check-in. Add no personal fields."),
        ("Duplicate limiting", "Use endpoint rate limiting first. Add a short-lived hashed browser token only if repeated testing shows abuse."),
        ("Retention", "Keep aggregate counts longer than raw submissions; confirm the raw-record period with supervisor/SDCL."),
        ("Metric name", "Use 'Visitor QR check-in submissions', never 'unique visitors' or 'physical footfall'."),
    ], [7.3, 8.9])

    doc.add_heading("7. Authority questions requiring confirmation", level=1)
    questions = [
        ("A-01", "Who may review SRC proposals inside EVENTRA, and are they recording an internal recommendation, endorsement, or official decision?", "Proposal permissions and wording"),
        ("A-02", "Which proposal states and outcomes are valid, and when may committee preparation begin?", "Proposal state machine and event creation gate"),
        ("A-03", "Does Department Leader approval complete the system approval, or must a High Committee member accept the request before collection?", "Borrow request state machine"),
        ("A-04", "Which existing role may record physical equipment handover for SDCL, SRC, MIIT Administration, and event-owned items?", "Issue permission; no custodian role will be added"),
        ("A-05", "Does the physical owner need a separate off-system permission before handover, and how should EVENTRA record that evidence?", "Owner-control boundary"),
        ("A-06", "Who may accept returns, record condition, and close a damaged or missing-item case?", "Return permissions and accountability"),
        ("A-07", "Who reviews departmental reports and who may publish a new guide version?", "Knowledge publication authority"),
        ("A-08", "Who validates SRC eligibility and Program Director status?", "Account privilege administration"),
        ("A-09", "Who assigns an event to a portfolio and can an event have more than one portfolio?", "Portfolio implementation"),
    ]
    add_table(doc, ["ID", "Question", "Changes"], questions, [1.5, 10.0, 4.7])

    doc.add_heading("8. Deferred items", level=1)
    add_bullets(doc, [
        "Event-day exception expansion, including last-minute role reassignment, venue changes, offline recovery, attendance correction workflow, and automated cancellation effects.",
        "Formal university signature, budget authorization, finance, procurement, SIS/SSO, GPS, biometrics, exact visitor uniqueness, AI planning, iOS, and offline synchronization.",
    ])
    save(doc, DECISION_OUT / "EVENTRA_Scope_Complexity_Authority_Decision_Register.docx")


if __name__ == "__main__":
    build_prd()
    build_trd()
    build_bsd()
    build_ipd()
    build_decision_register()
