import fs from "node:fs/promises";
import path from "node:path";
import { pathToFileURL } from "node:url";
import { Presentation, PresentationFile } from "@oai/artifact-tool";

const ROOT = "C:/Users/azfar/Documents/UniKL/FYP Project/eventra/docs/revision-2026-12-11";
const OUT = path.join(ROOT, "03-defense-deck");
const BUILD = path.join(ROOT, "99-validation", "deck-build");
const SKILL_DIR = "C:/Users/azfar/.codex/plugins/cache/openai-primary-runtime/presentations/26.1209.12334/skills/presentations";
const RUNTIME_PYTHON = "C:/Users/azfar/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe";

const W = 1280;
const H = 720;
const C = {
  dark: "#414A3A",
  cream: "#FBF7F0",
  sage: "#B2CDA3",
  pale: "#EEEAE3",
  taupe: "#6E6454",
  gold: "#C79A45",
  pink: "#F4E8E7",
  red: "#A61B1B",
  gray: "#8A9185",
  white: "#FFFFFF",
};
const FONT = "Arial";

const presentation = Presentation.create({ slideSize: { width: W, height: H } });

function box(slide, name, left, top, width, height, fill = "none", line = "none", radius = 0) {
  return slide.shapes.add({
    geometry: "rect",
    name,
    position: { left, top, width, height },
    fill,
    line: { style: "solid", fill: line, width: line === "none" ? 0 : 1 },
    ...(radius ? { borderRadius: radius } : {}),
  });
}

function text(slide, name, value, left, top, width, height, size = 20, opts = {}) {
  const shape = slide.shapes.add({
    geometry: "textbox",
    name,
    position: { left, top, width, height },
    fill: opts.fill ?? "none",
    line: { style: "solid", fill: opts.line ?? "none", width: opts.line && opts.line !== "none" ? 1 : 0 },
    ...(opts.radius ? { borderRadius: opts.radius } : {}),
  });
  shape.text = value;
  shape.text.style = {
    typeface: opts.typeface ?? FONT,
    fontSize: `${size}pt`,
    color: opts.color ?? C.dark,
    bold: opts.bold ?? false,
    italic: opts.italic ?? false,
    alignment: opts.align ?? "left",
    verticalAlignment: opts.valign ?? "top",
    autoFit: opts.autoFit ?? "shrinkText",
    insets: opts.insets ?? 0,
    lineSpacing: opts.lineSpacing ?? 1.0,
  };
  return shape;
}

function header(slide, page, titleValue, subtitleValue, section) {
  box(slide, "Top rail", 8, 26, 1264, 70, C.dark);
  text(slide, "Title", titleValue, 72, 46, 850, 34, 20, { color: C.white, valign: "middle" });
  if (subtitleValue) text(slide, "Subtitle", subtitleValue, 72, 76, 900, 18, 10, { color: "#D7DCCF" });
  text(slide, "Page label", "Page", 1115, 47, 56, 25, 12, { color: C.white, align: "right", valign: "middle" });
  box(slide, "Page number tile", 1185, 42, 54, 42, C.pink);
  text(slide, "Page number", String(page).padStart(2, "0"), 1185, 42, 54, 42, 16, { bold: true, align: "center", valign: "middle" });
  box(slide, "Bottom rail", 8, 680, 1264, 28, C.dark);
  text(slide, "Section footer", section.toUpperCase(), 830, 684, 360, 20, 10, { color: "#C7CDBE", align: "right", valign: "middle" });
}

function note(slide, value, sources = []) {
  slide.speakerNotes.text = [
    [{ run: "Notes", style: { bold: true } }],
    { bulletCharacter: "•", marginLeft: 18, indent: -10, runs: [value] },
    { runs: [] },
    { runs: [] },
    [{ run: "Sources", style: { bold: true } }],
    ...sources.map((source) => ({ bulletCharacter: "•", marginLeft: 18, indent: -10, runs: [source] })),
  ];
}

function addCard(slide, x, y, w, h, label, body, number = null, fill = C.cream) {
  box(slide, `Card ${label}`, x, y, w, h, fill, "#D8D4CC", 18);
  if (number) text(slide, `Number ${number}`, number, x + 18, y + 18, 52, 36, 18, { bold: true, color: C.gold });
  text(slide, `Card label ${label}`, label, x + (number ? 72 : 20), y + 18, w - (number ? 92 : 40), 38, 18, { bold: true });
  text(slide, `Card body ${label}`, body, x + 20, y + 64, w - 40, h - 82, 15, { color: C.dark, lineSpacing: 1.05 });
}

function addStep(slide, x, y, w, n, label, body, color = C.sage) {
  box(slide, `Step ${n} surface`, x, y, w, 112, C.cream, "#D8D4CC", 14);
  box(slide, `Step ${n} number tile`, x + 12, y + 14, 48, 48, color, "none", 12);
  text(slide, `Step ${n} number`, String(n).padStart(2, "0"), x + 12, y + 14, 48, 48, 16, { bold: true, align: "center", valign: "middle" });
  text(slide, `Step ${n} label`, label, x + 72, y + 14, w - 84, 28, 16, { bold: true });
  text(slide, `Step ${n} body`, body, x + 72, y + 46, w - 84, 54, 13, { color: C.dark });
}

function addUnresolved(slide, value) {
  text(slide, "Unresolved decision", `[Confirm: ${value}]`, 80, 636, 1120, 28, 9, { color: C.red, bold: true, align: "center", valign: "middle" });
}

// 1. Cover
{
  const s = presentation.slides.add();
  s.background.fill = C.cream;
  box(s, "Top rail", 8, 26, 1264, 70, C.dark);
  text(s, "FYP label", "FYP 1", 72, 45, 120, 30, 16, { color: C.white, valign: "middle" });
  text(s, "Page label", "Page", 1115, 47, 56, 25, 12, { color: C.white, align: "right", valign: "middle" });
  box(s, "Page number tile", 1185, 42, 54, 42, C.cream);
  text(s, "Page number", "01", 1185, 42, 54, 42, 16, { bold: true, align: "center", valign: "middle" });
  text(s, "Title", "PROPOSAL DEFENSE", 80, 270, 1120, 100, 56, { color: C.taupe, align: "center", valign: "middle" });
  text(s, "Presenters", "Presented by\nAzfar Ajwad Bin Aiesa  |  52213125203\nQurratu’Aini Binti Mohd Nahar  |  52213125994", 86, 520, 550, 90, 15, { color: C.dark });
  text(s, "Faculty", "Supervisor\nSir Mohammad Adib Baihaqi Bin Ahamad\nAssessor\nMadam Hana Munira Muhd Mukhtar", 690, 510, 500, 104, 14, { color: C.dark, align: "right" });
  box(s, "Bottom rail", 8, 680, 1264, 28, C.dark);
  note(s, "Introduce the project as the approved EVENTRA proposal baseline. Authority questions remain visibly provisional.", ["Approval-amended proposal defense, slide 1"]);
}

// 2. Project title
{
  const s = presentation.slides.add(); s.background.fill = C.cream;
  box(s, "Left rail", 8, 26, 1264, 70, C.dark);
  text(s, "Header", "Project Title", 72, 48, 250, 30, 20, { color: C.white });
  text(s, "Title", "AN INTEGRATED WEB-BASED SYSTEM FOR STUDENT\nEVENT LOGISTICS, QR INVENTORY MANAGEMENT,\nAND QR CODE ATTENDANCE TRACKING", 80, 142, 670, 150, 25, { bold: false, lineSpacing: 0.94 });
  const labels = [["Event", "Operations and committees"], ["QR Attendance", "Visitors and committee"], ["QR Inventory", "Equipment and transactions"]];
  labels.forEach(([a,b],i)=>addCard(s, 88+i*210, 360, 190, 142, a, b, null, C.sage));
  box(s, "Visual panel", 790, 0, 490, 680, C.dark);
  for (let i=0;i<5;i++) {
    box(s, `Archive spine ${i}`, 846+i*65, 120+i*32, 230-i*48, 420-i*64, i%2?C.gold:C.sage, "none", 80);
    box(s, `Archive opening ${i}`, 876+i*42, 155+i*32, 170-i*36, 350-i*56, C.dark, "none", 70);
  }
  text(s, "Working name", "WORKING SYSTEM NAME: EVENTRA", 90, 585, 650, 42, 22, { align: "center", valign: "middle" });
  box(s, "Bottom rail", 8, 680, 1264, 28, C.dark);
  text(s, "Footer", "PROJECT TITLE", 1000, 684, 190, 20, 10, { color: "#C7CDBE", align: "right" });
  text(s, "Page number", "02", 1185, 42, 54, 42, 16, { bold: true, align: "center", valign: "middle", fill: C.pink });
  note(s, "Read the project title exactly as approved. EVENTRA remains the working system name.", ["Approval-amended proposal defense, slide 2", "Amended Chapter 1, section 1.3"]);
}

// 3. Background
{
  const s = presentation.slides.add(); s.background.fill = C.cream; header(s,3,"Project Background","Why an integrated SRC event operations system is needed","Project Background");
  addCard(s,76,142,260,205,"Multiple stakeholders","SDCL, SRC Program Directors, High Committee, departments, committee members and visitors.","01");
  addCard(s,355,142,260,205,"Fragmented information","Proposal files, review comments, messages, tasks and transaction records may sit in different channels.","02");
  addCard(s,634,142,260,205,"Knowledge continuity","Leadership changes make reusable SOPs, task records, reports and guide versions valuable.","03");
  addCard(s,913,142,260,205,"Manual records","Attendance and equipment transactions are harder to trace when records are disconnected.","04");
  text(s,"Context","The primary setting is SRC UniKL MIIT under SDCL administrative oversight. Teknofest is a club-proposal example, not proof of the SRC approval process.",80,410,1100,84,20,{bold:true,align:"center",valign:"middle"});
  note(s,"Emphasize continuity and traceability. Do not describe the Teknofest flow as the approved SRC flow.",["Approval-amended proposal defense, slide 3","Amended Chapter 1, section 1.1"]);
}

// 4. Problems
{
  const s = presentation.slides.add(); s.background.fill = C.cream; header(s,4,"Four Problem Statements","Interconnected challenges addressed by the prototype","Problem Statements");
  addCard(s,76,138,535,208,"Fragmented coordination","Proposal revisions, review records, schedules and responsibilities may be spread across separate tools.","01");
  addCard(s,635,138,535,208,"Insufficient guidance","New leaders may lack consistent SOPs, checklists and accessible historical records.","02");
  addCard(s,76,372,535,208,"Inconsistent check-in","Committee attendance needs controlled validation; visitor check-ins need honest limitations.","03");
  addCard(s,635,372,535,208,"Limited inventory visibility","Owners, approval decisions, handover, returns and item condition can be difficult to trace.","04");
  text(s,"Scope note","SRC internal review roles and institutional authority must be validated with SRC and SDCL stakeholders.",110,603,1040,26,12,{color:C.red,align:"center",bold:true});
  note(s,"Frame the problems as record and coordination gaps, not as proof that existing staff failed.",["Approval-amended proposal defense, slide 4","Amended Chapter 1, section 1.2"]);
}

// 5. Aim and objectives
{
  const s = presentation.slides.add(); s.background.fill = C.cream; header(s,5,"Project Aim and Four Objectives","Design, develop and evaluate EVENTRA as an academic prototype","Objectives");
  text(s,"Aim","AIM: INTEGRATED, TRACEABLE, ROLE-BASED SUPPORT FOR SRC EVENTS AT UNIKL MIIT",90,120,1100,52,20,{bold:true,align:"center",valign:"middle",fill:C.sage,radius:12});
  addCard(s,76,206,535,164,"Design and develop","Web and Android clients for proposal records/status, configurable committees, tasks, guidance and seating sections.","01");
  addCard(s,635,206,535,164,"Implement and evaluate","Permission-controlled committee QR attendance and anonymous event-level visitor QR check-in submissions.","02");
  addCard(s,76,395,535,164,"Develop inventory","Multi-owner items, Department Leader-approved requests, permitted handover, returns, QR labels and history.","03");
  addCard(s,635,395,535,164,"Evaluate integration","Role access, QR validation, web/Android integration, usability and Module 02-to-05 knowledge transfer.","04");
  note(s,"The Android companion is mandatory. Use 'recorded visitor submissions' rather than verified footfall.",["Approval-amended proposal defense, slide 5","Amended Chapter 1, sections 1.3-1.4"]);
}

// 6. Roles
{
  const s = presentation.slides.add(); s.background.fill = C.cream; header(s,6,"Target Users and Roles","Target organization: SRC UniKL MIIT; administrative oversight: SDCL","Project Scope");
  const roles=[
    ["01","System Administrator","Accounts, eligibility and proposal oversight; review authority is provisional."],
    ["02","Event Organizer","SRC Program Director who maintains proposals and appoints High Committee."],
    ["03","High Committee","Coordinates delegated event operations; may be outside SRC."],
    ["04","Department Leader","Manages own department, QR attendance, borrowing decisions and report."],
    ["05","Committee Member","Performs tasks, presents committee QR and requests equipment."],
    ["06","Visitor","No account required; shared QR records anonymous submissions."],
  ];
  roles.forEach((r,i)=>addCard(s,76+(i%2)*565,128+Math.floor(i/2)*164,535,142,r[1],r[2],r[0]));
  note(s,"System Administrator is a technical privilege. It does not automatically confer formal university approval authority.",["Approval-amended proposal defense, slide 6","Amended Chapter 1, section 1.5.1"]);
}

// 7. Platforms and boundaries
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,7,"Platforms and Technical Boundaries","Primary platform: Web Application; mandatory FYP2 Android companion","Project Scope");
  addCard(s,76,142,535,240,"Web application","Proposal records and revisions; SRC event dashboard; committee templates, tasks and guides; inventory approvals; anonymous visitor QR; reports.","WEB");
  addCard(s,635,142,535,240,"Android companion","Authorized committee QR scan; event/department validation; equipment QR lookup; selected approved issue/return actions through the shared backend.","APP");
  text(s,"Out label","OUT OF SCOPE",80,424,220,32,18,{bold:true,color:C.red});
  const outs=["Direct SIS or SSO integration","Individual seat selection or optimization","Formal university approval and signature routing","GPS, biometric or exact visitor identity","Procurement, finance or AI planning","Event-day exception expansion"];
  outs.forEach((v,i)=>text(s,`Out ${i}`,`• ${v}`,100+(i%2)*550,468+Math.floor(i/2)*44,520,30,15,{}));
  note(s,"Keep the mobile scope narrow so the mandatory companion remains deliverable.",["Approval-amended proposal defense, slide 7","Amended Chapter 1, sections 1.5.2-1.5.3"]);
}

// 8. Modules
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,8,"Six Core Functional Modules","Modules share event records, permissions and reporting data","Functionalities");
  const modules=[
    ["01","Event proposal and management","Proposal records, immutable revisions, review records, status history and evidence."],
    ["02","Dynamic committees and tasks","Independent event departments, appointments, tasks, SOPs and checklists."],
    ["03","Attendance and visitor check-in","Individual committee QR plus shared anonymous visitor QR submissions."],
    ["04","QR inventory","Multi-owner items, requests, Department Leader decision, permitted issue and return."],
    ["05","Reporting and knowledge","Task-backed reports and immutable guide versions."],
    ["06","Accounts and permissions","Institutional verification, eligibility and event-scoped assignments."],
  ];
  modules.forEach((m,i)=>addCard(s,76+(i%2)*565,126+Math.floor(i/2)*168,535,146,m[1],m[2],m[0]));
  note(s,"This slide is the stable six-module baseline. The decision register reduces depth, not the module count.",["Approval-amended proposal defense, slide 8","Amended Chapter 1, section 1.5.2"]);
}

// 9. Proposal review
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,9,"Event Proposal Records and Proposed Review","Internal steps remain subject to SRC and SDCL validation","Functionalities");
  const steps=[["Draft","Organizer maintains working record"],["Submit","New immutable revision"],["Review","Comments and actions against revision"],["Outcome","Recorded result and status history"],["Event status","Readiness follows confirmed rule"]];
  steps.forEach((v,i)=>{addStep(s,55+i*244,210,222,i+1,v[0],v[1],i===3?C.gold:C.sage); if(i<steps.length-1) text(s,`Connector ${i}`,"→",270+i*244,246,28,28,18,{bold:true,align:"center"});});
  text(s,"Boundary","Formal university event and budget authorization remain external. EVENTRA may retain evidence but does not issue official approval.",120,414,1040,80,20,{bold:true,align:"center",valign:"middle",fill:C.pink,radius:12,color:C.red});
  addUnresolved(s,"reviewer roles, allowed outcomes and the event-readiness gate");
  note(s,"Describe review as provisional. The system supports records and traceability even before the final authority map is confirmed.",["Approval-amended proposal defense, slides 9 and 18","Amended Chapter 1, sections 1.5.2 and 1.5.3"]);
}

// 10. Knowledge transfer
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,10,"Modules 02 and 05: Knowledge Transfer","Departmental guidance improves without rewriting past events","Functionalities");
  const flow=[
    ["MODULE 02","SOPs, guide version, checklist and tasks"],
    ["EVENT","Task progress, accountable person, issues and outcomes"],
    ["MODULE 05","Prefilled report plus leader lessons"],
    ["REVIEW","Authorized review of proposed guide change"],
    ["NEXT EVENT","New published version; old version preserved"],
  ];
  flow.forEach((v,i)=>{addCard(s,48+i*245,190,218,210,v[0],v[1],null,i%2?C.cream:C.sage); if(i<4)text(s,`Flow arrow ${i}`,"→",267+i*245,276,24,26,18,{bold:true,align:"center"});});
  text(s,"History rule","Historical events keep the exact guide version they used. A reviewed improvement creates a new reusable version.",140,465,1000,70,20,{bold:true,align:"center",valign:"middle"});
  addUnresolved(s,"who reviews departmental reports and who may publish a guide version");
  note(s,"Make the versioning rule explicit: publication creates a new version instead of editing history.",["Approval-amended proposal defense, slides 10 and 22","Amended Chapter 1, Module 05"]);
}

// 11. QR workflows
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,11,"QR Check-In: Two Different Workflows","Visitor submissions and committee attendance serve different purposes","Functionalities");
  text(s,"Visitor heading","VISITOR FOOT-TRAFFIC CHECK-IN",76,124,535,38,18,{bold:true,color:C.gold});
  text(s,"Committee heading","COMMITTEE ATTENDANCE",635,124,535,38,18,{bold:true,color:C.dark});
  const left=["Organizer enables event or event-day QR","EVENTRA creates one shared public QR","Visitor scans with own phone","One-tap anonymous check-in","Timestamp is recorded","Dashboard counts QR submissions"];
  const right=["Member is assigned to department","Individual event QR is issued","Department Leader scans in Android","Event, department and permission checked","Timestamp recorded; duplicate rejected","Results feed department report"];
  left.forEach((v,i)=>addStep(s,76,170+i*72,535,i+1,v,"",C.gold));
  right.forEach((v,i)=>addStep(s,635,170+i*72,535,i+1,v,"",C.sage));
  text(s,"Limitation","Visitor QR submissions do not prove unique people or physical presence. Committee validation is stronger but not biometric identity.",90,620,1080,34,12,{color:C.red,bold:true,align:"center"});
  note(s,"Avoid calling visitor submissions footfall. The accepted metric is 'Visitor QR check-in submissions'.",["Approval-amended proposal defense, slide 11","Amended Chapter 1, section 1.2.3 and Module 03"]);
}

// 12. Inventory workflow
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,12,"QR Inventory: Request, Approval, Issue and Return","Department Leader approval is confirmed; physical release authority remains open","Functionalities");
  const items=[
    ["Scan or select","View item QR, owner, quantity and availability"],
    ["Submit request","Record event, requester, item, quantity and due date"],
    ["Leader decision","Assigned Department Leader approves or rejects"],
    ["Record handover","Only approved requests proceed; actor is pending"],
    ["Record return","Quantity, date, condition and shortage"],
    ["Review history","Owner, overdue, damaged or missing status"],
  ];
  items.forEach((v,i)=>addStep(s,58+(i%3)*405,152+Math.floor(i/3)*180,380,i+1,v[0],v[1],i===2?C.gold:C.sage));
  text(s,"Owners","OWNERS: SDCL   SRC   MIIT ADMINISTRATION   EVENT-OWNED",130,535,1020,48,18,{bold:true,align:"center",valign:"middle",fill:C.pale,radius:12});
  text(s,"No custodian","No new custodian account role",430,594,420,28,14,{bold:true,align:"center",color:C.red});
  addUnresolved(s,"which existing role records physical release and whether High Committee acceptance precedes collection");
  note(s,"Separate system approval from physical release. Department Leader approval remains required, but it may not override the equipment owner's permission.",["Approval-amended proposal defense, slides 12 and 21","Amended Chapter 1, section 1.2.4 and Module 04"]);
}

// 13. Technology stack
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,13,"Technology Stack and Architecture","Proposed Java, Android and MySQL implementation","Technology Stack");
  const rows=[
    ["INTERFACE","HTML, CSS, JavaScript, Bootstrap"],
    ["MOBILE","Android companion, Java, QR scanner"],
    ["APPLICATION","Java, Spring Boot, REST API"],
    ["SECURITY","Spring Security, verification, event-scoped RBAC"],
    ["PERSISTENCE","Spring Data JPA, Hibernate, MySQL"],
    ["QR / BUILD","ZXing or compatible library, Maven"],
  ];
  rows.forEach((r,i)=>{text(s,`Stack label ${i}`,r[0],220,150+i*67,240,44,22,{bold:true}); text(s,`Stack value ${i}`,r[1],500,150+i*67,620,44,20,{});});
  text(s,"Deployment note","Deployment on UniKL infrastructure depends on hosting access, Java/MySQL compatibility, HTTPS and Android reachability.",170,585,940,34,12,{color:C.gray,align:"center"});
  note(s,"The shared backend is central: the web and Android clients must not implement different permission rules.",["Approval-amended proposal defense, slide 13","Amended Chapter 1, section 1.5.3"]);
}

// 14. Requirements
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,14,"Software, Hardware and Languages","Development and test requirements","Technology Stack");
  addCard(s,76,150,340,380,"Software","Java JDK and Maven\nSpring Boot and Spring Security\nAndroid Studio\nMySQL\nBrowser and QR libraries\nGit and test tools","01",C.sage);
  addCard(s,470,150,340,380,"Hardware","Development laptop\nCamera-enabled Android phone\nOptional browser webcam\nPrinted or on-screen QR labels\nCompatible server or approved demo host","02",C.cream);
  addCard(s,864,150,340,380,"Languages","Java for backend and Android\nHTML for structure\nCSS for presentation\nJavaScript for web interaction\nSQL for relational storage","03",C.sage);
  text(s,"Privacy reminder","No real private student dataset is required for prototype testing.",300,570,680,40,18,{bold:true,align:"center"});
  note(s,"Test on a physical Android device early. Use synthetic accounts and equipment data for development.",["Approval-amended proposal defense, slide 14"]);
}

// 15. Methodology
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,15,"Iterative Software Development Life Cycle","Design, prototype, test and refine in vertical slices","Methodology");
  const phases=[
    ["Scope check","Validate roles, authority, hosting and source documents"],
    ["System design","Architecture, UML, schema, permissions and API contracts"],
    ["Incremental build","Proposal, committees, QR, inventory, Android and guides"],
    ["Integration","Connect web, Android, API, MySQL and authorization"],
    ["Evaluation","Functional, security, QR, usability and data-consistency tests"],
  ];
  phases.forEach((v,i)=>{addCard(s,48+i*245,190,218,280,v[0],v[1],String(i+1).padStart(2,"0"),i%2?C.cream:C.sage); if(i<4)text(s,`Phase arrow ${i}`,"→",268+i*245,300,22,26,18,{bold:true,align:"center"});});
  text(s,"Method note","Each increment exits with demonstrable evidence, not only completed code.",240,548,800,50,20,{bold:true,align:"center",valign:"middle"});
  note(s,"Use use-case acceptance evidence at each increment. The separate decision register defines the proposed 60% checkpoint.",["Approval-amended proposal defense, slide 15","Amended Chapter 1, evaluation paragraph"]);
}

// 16. Work plan
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,16,"Proposed FYP Work Plan","FYP2 periods remain relative until the academic calendar is confirmed","Gantt Chart");
  const cols=["FYP2 A","FYP2 B","FYP2 C","FYP2 D","FYP2 E"];
  cols.forEach((c,i)=>text(s,`Period ${i}`,c,430+i*140,150,130,40,15,{bold:true,align:"center",valign:"middle",fill:C.dark,color:C.white}));
  const work=[
    ["Authority and hosting decisions",[1,0,0,0,0]],
    ["Accounts, proposal revisions, events",[1,1,0,0,0]],
    ["Committees, tasks, Android QR",[0,1,1,0,0]],
    ["Visitor QR and inventory approval",[0,0,1,1,0]],
    ["Issue/return and guide versioning",[0,0,0,1,1]],
    ["Integration, testing and evaluation",[0,0,0,1,1]],
  ];
  work.forEach((r,j)=>{
    text(s,`Work label ${j}`,r[0],70,220+j*62,330,42,16,{bold:j===0});
    r[1].forEach((on,i)=>box(s,`Work cell ${j}-${i}`,430+i*140,220+j*62,130,38,on?(j<2?C.gold:C.sage):C.pale,"#D8D4CC",4));
  });
  text(s,"Timing note","Sequence is decision-led. Physical handover waits for authority confirmation; Android starts before reporting.",170,610,940,28,12,{color:C.gray,align:"center"});
  note(s,"Do not present the relative periods as official calendar dates.",["Approval-amended proposal defense, slide 16","Revised implementation plan, work packages"]);
}

// 17. Use case overview
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,17,"Six Use-Case Areas","Each module has different authorized actors","Use Case Diagrams");
  const labels=["Event proposal and management","Committee and tasks","Attendance and visitor check-in","Inventory and borrowing","Reporting and knowledge","Accounts and permissions"];
  labels.forEach((l,i)=>addCard(s,76+(i%3)*375,145+Math.floor(i/3)*230,345,190,l,"Actors and permissions are defined per event, department and workflow state.",String(i+1).padStart(2,"0"),i%2?C.cream:C.sage));
  text(s,"Actors","Actors: System Administrator  ·  Program Director  ·  High Committee  ·  Department Leader  ·  Committee Member  ·  Visitor",100,600,1080,30,14,{align:"center"});
  note(s,"This is the six-area inventory. Progress should be measured by testable use cases, not by counting modules.",["Approval-amended proposal defense, slide 17","Decision register, proposed 60% plan"]);
}

// 18. Proposal use cases
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,18,"Event Proposal and Status Tracking","Submission history is confirmed; internal review authority is provisional","Use Case Diagrams");
  addCard(s,90,170,380,340,"SRC Program Director","Create draft\nCreate revision\nSubmit or resubmit\nRespond to comments\nMaintain event details",null,C.sage);
  addCard(s,810,170,380,340,"Provisional reviewer","Read assigned revision\nRecord comment or action\nRequest revision\nRecord outcome\nMaintain status history",null,C.pink);
  box(s,"Proposal hub",535,230,210,210,C.dark,"none",105);
  text(s,"Proposal hub text","PROPOSAL\nREVISIONS\nAND HISTORY",550,270,180,120,20,{bold:true,color:C.white,align:"center",valign:"middle"});
  text(s,"Flow left","→",475,310,55,40,26,{bold:true,align:"center"}); text(s,"Flow right","→",750,310,55,40,26,{bold:true,align:"center"});
  addUnresolved(s,"reviewer identity, outcome wording and event-readiness rules");
  note(s,"Formal university approval remains outside EVENTRA. Evidence may be stored separately.",["Approval-amended proposal defense, slide 18","Amended Chapter 1, Module 01"]);
}

// 19. Committee use cases
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,19,"Dynamic Committee and Task Management","Reusable templates become independent event copies","Use Case Diagrams");
  const actors=[
    ["Program Director","Apply template; appoint High Committee; monitor event"],
    ["High Committee","Appoint leaders or members when permitted; coordinate progress"],
    ["Department Leader","Manage own members; assign tasks; maintain department records"],
    ["Committee Member","View assigned guidance and update permitted task status"],
  ];
  actors.forEach((a,i)=>addCard(s,76+(i%2)*565,155+Math.floor(i/2)*230,535,200,a[0],a[1],String(i+1).padStart(2,"0"),i%2?C.cream:C.sage));
  text(s,"Isolation","Editing an event department or guide binding does not modify the source template or another event.",160,600,960,30,14,{bold:true,align:"center"});
  note(s,"Use one accountable person per task in the reduced-complexity baseline.",["Approval-amended proposal defense, slide 19","Amended Chapter 1, Module 02","Decision register, R-03 and R-04"]);
}

// 20. Attendance use cases
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,20,"Attendance and Visitor Check-In","Shared visitor QR and individual committee QR remain separate","Use Case Diagrams");
  addCard(s,75,160,340,360,"Visitor","Scan shared entrance QR\nRead event and privacy notice\nSubmit anonymous check-in\nNo EVENTRA account required",null,C.sage);
  addCard(s,470,160,340,360,"Committee Member","Hold active event assignment\nDisplay individual committee QR\nReceive accepted or duplicate result",null,C.cream);
  addCard(s,865,160,340,360,"Department Leader","Authenticate in Android\nScan member QR\nPass event and department checks\nReview committee summary",null,C.sage);
  text(s,"Metric note","Visitor results are QR check-in submissions. Committee results are assignment-validated attendance records.",130,582,1020,48,18,{bold:true,align:"center",valign:"middle"});
  note(s,"Repeat the limitation plainly: anonymous visitor check-in is useful for engagement trends, not exact physical footfall.",["Approval-amended proposal defense, slide 20","Amended Chapter 1, Module 03"]);
}

// 21. Inventory use cases
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,21,"Inventory and Borrowing","Department Leader approval is confirmed; release actor remains open","Use Case Diagrams");
  addCard(s,75,160,340,350,"Committee Member","View stock or scan asset QR\nSubmit borrowing request\nReceive decision\nReturn equipment",null,C.sage);
  addCard(s,470,160,340,350,"Department Leader","Review own department request\nApprove or reject\nCannot approve own request\nReview department history",null,C.cream);
  addCard(s,865,160,340,350,"Handover actor, TBC","Record permitted issue\nRecord return and condition\nFlag damaged, missing or overdue\nExisting role to be confirmed",null,C.pink);
  text(s,"No role","EVENTRA adds no new custodian role",410,555,460,36,18,{bold:true,align:"center",color:C.red});
  addUnresolved(s,"physical handover actor and any prior High Committee acceptance step");
  note(s,"Do not assign the handover action to System Administrator or Event Organizer without confirmation.",["Approval-amended proposal defense, slide 21","Amended Chapter 1, Module 04","Decision register, questions A-03 to A-06"]);
}

// 22. Reporting use cases
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,22,"Reporting and Knowledge Transfer","Module 05 reuses Module 02 evidence and publishes new versions","Use Case Diagrams");
  const cards=[
    ["Department Leader","Review tasks and checklist\nSubmit department report\nPropose guide change"],
    ["High Committee","Review event-wide results when permitted\nComment on lessons"],
    ["Event Organizer","Review combined event report\nApprove operational close where permitted"],
    ["Publisher, provisional","Accept or reject guide change\nPublish new immutable guide version"],
  ];
  cards.forEach((a,i)=>addCard(s,76+(i%2)*565,150+Math.floor(i/2)*220,535,190,a[0],a[1],String(i+1).padStart(2,"0"),i===3?C.pink:(i%2?C.cream:C.sage)));
  addUnresolved(s,"the report-review sequence and guide publication authority");
  note(s,"Historical event guidance must remain unchanged after a new version is published.",["Approval-amended proposal defense, slide 22","Amended Chapter 1, Module 05"]);
}

// 23. Accounts use cases
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,23,"User Accounts and Event Permissions","Mailbox verification does not prove SRC status or event entitlement","Use Case Diagrams");
  const items=[
    ["UniKL student","Register; verify approved email; sign in; recover access"],
    ["Program Director","Receive eligibility; submit proposal; hold event assignment"],
    ["System Administrator","Manage accounts and eligibility; assign no event role automatically"],
    ["Event authorities","Assign event and department permissions within confirmed authority"],
  ];
  items.forEach((a,i)=>addCard(s,76+(i%2)*565,150+Math.floor(i/2)*220,535,190,a[0],a[1],String(i+1).padStart(2,"0"),i%2?C.cream:C.sage));
  addUnresolved(s,"who validates SRC eligibility and Program Director status");
  note(s,"Keep system administration distinct from formal approval and from event-scoped assignments.",["Approval-amended proposal defense, slide 23","Amended Chapter 1, Module 06"]);
}

// 24. Web vs mobile
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,24,"Web and Android Use-Case Allocation","The companion stays mandatory without duplicating administration","Use Case Diagrams");
  addCard(s,76,148,535,410,"Web application","Proposal records, revisions and provisional review\nCommittee templates, roles and tasks\nGuide and report administration\nInventory catalogue and borrowing approval\nAnonymous visitor QR landing page\nUser and audit administration",null,C.sage);
  addCard(s,635,148,535,410,"Android companion","Shared backend authentication\nAuthorized committee QR scan\nEvent and department validation\nEquipment QR lookup\nSelected approved inventory actions\nClear network and permission errors",null,C.cream);
  text(s,"Shared","BOTH CLIENTS USE ONE SPRING BOOT API AND ONE MYSQL DATABASE",180,592,920,40,18,{bold:true,align:"center",valign:"middle",fill:C.dark,color:C.white,radius:10});
  note(s,"The mandatory Android companion is a focused operational tool, not a second administration platform.",["Approval-amended proposal defense, slide 24","Amended Chapter 1, mobile companion paragraph"]);
}

// 25. Deliverables
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,25,"Expected Project Deliverables","Outputs align with the approved scope and explicit limitations","Expected Output");
  const outs=[
    ["01","Centralized event workspace","Proposal revision trail, committee structure, tasks and event details"],
    ["02","Controlled QR records","Committee attendance plus anonymous visitor submission counts"],
    ["03","Traceable equipment history","Owner, QR, Department Leader decision, permitted issue, return and condition"],
    ["04","Knowledge archive","Task-backed reports and immutable guide versions"],
    ["05","Web and Android clients","Shared API and permission-controlled operational scanning"],
    ["06","Evaluation evidence","Functional, integration, access-control, usability and QR tests"],
  ];
  outs.forEach((a,i)=>addCard(s,76+(i%2)*565,132+Math.floor(i/2)*172,535,150,a[1],a[2],a[0],i%2?C.cream:C.sage));
  note(s,"A deliverable is complete only when its use case and permission tests pass.",["Approval-amended proposal defense, slide 25","Revised PRD acceptance conditions"]);
}

// 26. SDG
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,26,"Sustainable Development Goals","Digital process innovation is primary; responsible reuse is secondary","SDG");
  box(s,"SDG9 block",100,150,470,410,"#F36D25","none",24); text(s,"SDG9 number","09",130,175,160,110,72,{bold:true,color:C.white}); text(s,"SDG9 title","INDUSTRY, INNOVATION\nAND INFRASTRUCTURE",130,300,390,80,24,{bold:true,color:C.white}); text(s,"SDG9 body","Integrated digital workflows for event records, QR transactions, web/Android integration and knowledge continuity.",130,410,390,95,18,{color:C.white});
  box(s,"SDG12 block",710,150,470,410,"#BF8B2E","none",24); text(s,"SDG12 number","12",740,175,160,110,72,{bold:true,color:C.white}); text(s,"SDG12 title","RESPONSIBLE CONSUMPTION\nAND PRODUCTION",740,300,390,80,21,{bold:true,color:C.white}); text(s,"SDG12 body","Owner-aware borrowing, condition records and responsible reuse reduce unnecessary replacement and improve accountability.",740,410,390,95,18,{color:C.white});
  note(s,"SDG 9 is the main contribution. SDG 12 is supported through better equipment reuse and condition tracking.",["Approval-amended proposal defense, slide 26"]);
}

// 27. Conclusion
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,27,"Conclusion","Primary setting: SRC UniKL MIIT under SDCL administrative oversight","Conclusion");
  text(s,"Conclusion statement","EVENTRA SUPPORTS SRC EVENT OPERATIONS, CONTROLLED QR CHECK-INS, APPROVAL-BASED INVENTORY MANAGEMENT AND KNOWLEDGE TRANSFER THROUGH A SHARED WEB PLATFORM AND ANDROID COMPANION.",80,128,1120,118,24,{align:"center",valign:"middle"});
  addCard(s,110,285,500,130,"Integration","One event record connects proposals, roles, tasks, QR records and equipment.",null,C.sage);
  addCard(s,670,285,500,130,"Traceability","Revisions, comments, permissions, borrowing decisions and history remain visible.",null,C.cream);
  addCard(s,110,450,500,130,"Continuity","Reports can create a new guide version without rewriting the past.",null,C.cream);
  addCard(s,670,450,500,130,"Honest evaluation","Tests cover web/Android integration, role access, QR limitations and stock integrity.",null,C.sage);
  note(s,"Close by distinguishing what EVENTRA records from what it cannot prove or authorize.",["Approval-amended proposal defense, slide 27","Amended Chapter 1, section 1.6"]);
}

// 28. References 1
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,28,"References 1 of 2","Sources supporting the academic proposal","References");
  const refs=[
    "Amoanu, S., Nuakoh, B. W., and Asiedu, S. (2026). A session-bound attendance protocol with rotating QR codes and uncertainty-aware geofencing. International Journal of Advanced Computer Science and Applications, 17(10).",
    "Galan, N. (2023). Knowledge loss induced by organizational member turnover: A review of empirical literature, synthesis and future research directions. The Learning Organization, 30(2), 137-161.",
    "Kurniawan, Y. (2021). Room and laboratory equipment lending based on smartphone application using QR code technology. Journal of Electrical, Electronics and Informatics, 5(2), 57-65.",
    "Marzele, M. A. U., and Jalil, R. A. (2025). Web-based UTHM event management system. Applied Information Technology and Computer Science, 6(1), 1782-1799.",
  ];
  refs.forEach((r,i)=>{text(s,`Ref number ${i}`,String(i+1).padStart(2,"0"),90,140+i*120,60,40,20,{bold:true,color:C.gold}); text(s,`Ref text ${i}`,r,165,140+i*120,1000,90,15,{});});
  note(s,"These are the first four references retained from the approved proposal.",["Approval-amended proposal defense, slide 28","Amended Chapter 1, references"]);
}

// 29. References 2
{
  const s=presentation.slides.add(); s.background.fill=C.cream; header(s,29,"References 2 of 2","Sources supporting the academic proposal","References");
  const refs=[
    "Noranual, M. N. A. (2019). Students attendance system using QR code. Journal of Computing Technologies and Creative Content, 4(1).",
    "Saetang, N., Thaosombat, N., Polyong, C. P., and Boonchai, B. (2026). Occupational health and safety measurement equipment management system integrated with QR code and LINE API communication. Journal of Applied Research on Science and Technology.",
    "Siew, E. S. K., Chong, Z. Y., Sze, S. N., and Hardi, R. (2024). Streamlining attendance management in education: A web-based system combining facial recognition and QR code technology. Journal of Advanced Research in Applied Sciences and Engineering Technology, 33(2), 198-208.",
    "Syed Mohd, S. M. A., and Sulaiman, N. L. (2025). ITC event management system. Applied Information Technology and Computer Science, 6(1), 842-860.",
  ];
  refs.forEach((r,i)=>{text(s,`Ref number ${i}`,String(i+5).padStart(2,"0"),90,140+i*120,60,40,20,{bold:true,color:C.gold}); text(s,`Ref text ${i}`,r,165,140+i*120,1000,90,15,{});});
  note(s,"These are the remaining references retained from the approved proposal.",["Approval-amended proposal defense, slide 29","Amended Chapter 1, references"]);
}

// 30. Closing
{
  const s=presentation.slides.add(); s.background.fill=C.cream;
  box(s,"Top rail",8,26,1264,70,C.dark); text(s,"FYP label","FYP 1 - EVENTRA",72,45,250,30,16,{color:C.white});
  text(s,"Page label","Page",1115,47,56,25,12,{color:C.white,align:"right"}); box(s,"Page number tile",1185,42,54,42,C.cream); text(s,"Page number","30",1185,42,54,42,16,{bold:true,align:"center",valign:"middle"});
  text(s,"Title","THANK YOU",80,250,1120,100,58,{color:C.taupe,align:"center",valign:"middle"});
  text(s,"Presenters","Azfar Ajwad Bin Aiesa  |  52213125203\nQurratu’Aini Binti Mohd Nahar  |  52213125994",100,500,520,70,15,{});
  text(s,"Faculty","Supervisor: Sir Mohammad Adib Baihaqi Bin Ahamad\nAssessor: Madam Hana Munira Muhd Mukhtar",650,500,520,70,15,{align:"right"});
  box(s,"Bottom rail",8,680,1264,28,C.dark);
  note(s,"Invite questions. If asked about authority, direct the audience to the pending decisions rather than presenting assumptions.",["Approval-amended proposal defense, slide 30"]);
}

await fs.mkdir(BUILD, { recursive: true });
await fs.mkdir(OUT, { recursive: true });

for (const [index, slide] of presentation.slides.items.entries()) {
  const stem = `slide-${String(index + 1).padStart(2, "0")}`;
  const png = await presentation.export({ slide, format: "png", scale: 1 });
  await fs.writeFile(path.join(BUILD, `${stem}.png`), new Uint8Array(await png.arrayBuffer()));
  const layout = await slide.export({ format: "layout" });
  await fs.writeFile(path.join(BUILD, `${stem}.layout.json`), await layout.text());
}
const montage = await presentation.export({ format: "webp", montage: true });
await fs.writeFile(path.join(BUILD, "deck-montage.webp"), new Uint8Array(await montage.arrayBuffer()));

const candidatePath = path.join(BUILD, "EVENTRA_Proposal_Defense_Revision_2.0_candidate.pptx");
await (await PresentationFile.exportPptx(presentation)).save(candidatePath);

const { finalizePresentation } = await import(pathToFileURL(path.join(SKILL_DIR, "container_tools/artifact_tool_utils.mjs")).href);
const finalPath = path.join(OUT, "EVENTRA_Proposal_Defense_Revision_2.0.pptx");
const result = await finalizePresentation({
  workspaceDir: ROOT,
  candidatePath,
  finalPath,
  explicitTotalSlideCount: 30,
  requiredNativeTableOwnerSlides: [],
  requiredNativeChartOwnerSlides: [],
  pythonExecutable: RUNTIME_PYTHON,
  integrityValidatorPath: path.join(SKILL_DIR, "container_tools/inspect_presentation_package_integrity.py"),
  layoutValidatorPath: path.join(SKILL_DIR, "container_tools/inspect_presentation_layout_geometry.py"),
  layoutArgs: ["--expected-slide-size-emu", "12192000,6858000", "--validate-bullet-geometry"],
  fontPolicy: { basis: "design", families: [FONT] },
  verifyArtifactToolImport: true,
  receiptPath: path.join(BUILD, "EVENTRA_Proposal_Defense_Revision_2.0.validation.json"),
});

console.log(JSON.stringify({ finalPath, result }, null, 2));
