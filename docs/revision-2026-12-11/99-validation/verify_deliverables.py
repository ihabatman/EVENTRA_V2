from pathlib import Path
from zipfile import ZipFile, BadZipFile
import re
import sys


ROOT = Path(__file__).resolve().parents[1]
FILES = {
    "PRD": ROOT / "01-revised-documents" / "01_EVENTRA_PRD_Revision_2.0.docx",
    "TRD": ROOT / "01-revised-documents" / "02_EVENTRA_TRD_Revision_2.0.docx",
    "BSD": ROOT / "01-revised-documents" / "03_EVENTRA_BSD_Revision_2.0.docx",
    "IPD": ROOT / "01-revised-documents" / "04_EVENTRA_IPD_Revision_2.0.docx",
    "DEC": ROOT / "02-decision-register" / "EVENTRA_Scope_Complexity_Authority_Decision_Register.docx",
    "PPTX": ROOT / "03-defense-deck" / "EVENTRA_Proposal_Defense_Revision_2.0.pptx",
}

REQUIRED_DOC_TERMS = {
    "PRD": [
        "AN INTEGRATED WEB-BASED SYSTEM FOR STUDENT EVENT LOGISTICS",
        "proposal revision",
        "shared visitor QR",
        "No new custodian role",
        "mandatory companion",
        "guide version",
        "event-day exception expansion",
    ],
    "TRD": ["Android companion", "proposal revisions", "physical release permission", "Do not create a custodian"],
    "BSD": ["proposal_revisions", "proposal_review_records", "visitor_checkins", "guide_versions", "No permanent custodian"],
    "IPD": ["60% use-case evidence checkpoint", "Android committee scan", "event-day exception expansion"],
    "DEC": ["Proposed 60% use-case completion plan", "Proposed portfolio model", "Visitor foot-traffic design", "Authority questions requiring confirmation"],
}


def package_text(path: Path) -> str:
    with ZipFile(path) as zf:
        parts = []
        for name in zf.namelist():
            if name.endswith(".xml"):
                parts.append(zf.read(name).decode("utf-8", errors="ignore"))
        xml = "\n".join(parts)
    return re.sub(r"<[^>]+>", " ", xml).replace("&amp;", "&")


failures = []
for label, path in FILES.items():
    if not path.is_file() or path.stat().st_size == 0:
        failures.append(f"{label}: missing or empty: {path}")
        continue
    try:
        with ZipFile(path) as zf:
            bad = zf.testzip()
            if bad:
                failures.append(f"{label}: corrupt member: {bad}")
    except BadZipFile:
        failures.append(f"{label}: invalid OOXML package")

for label, required in REQUIRED_DOC_TERMS.items():
    text = package_text(FILES[label]).lower()
    for term in required:
        if term.lower() not in text:
            failures.append(f"{label}: missing required phrase: {term}")

with ZipFile(FILES["PPTX"]) as zf:
    slide_names = [n for n in zf.namelist() if re.fullmatch(r"ppt/slides/slide\d+\.xml", n)]
    note_names = [n for n in zf.namelist() if re.fullmatch(r"ppt/notesSlides/notesSlide\d+\.xml", n)]
    if len(slide_names) != 30:
        failures.append(f"PPTX: expected 30 slides, found {len(slide_names)}")
    if len(note_names) != 30:
        failures.append(f"PPTX: expected notes on 30 slides, found {len(note_names)}")

source_files = list((ROOT / "00-source-reference").glob("*"))
if len([p for p in source_files if p.is_file()]) != 10:
    failures.append(f"Sources: expected 10 preserved files, found {len(source_files)}")

render_receipt = ROOT / "99-validation" / "deck-build" / "EVENTRA_Proposal_Defense_Revision_2.0.validation.json"
if not render_receipt.is_file():
    failures.append("PPTX: missing final validation receipt")

if failures:
    print("VERIFICATION FAILED")
    for failure in failures:
        print(f"- {failure}")
    sys.exit(1)

print("VERIFICATION PASSED")
print("- 5 editable DOCX deliverables are valid OOXML packages")
print("- Required scope, authority, Android, QR, proposal, and guide-versioning phrases are present")
print("- PPTX is a valid 30-slide package with 30 speaker-notes parts")
print("- 10 original source files are preserved")
print("- Final deck validation receipt is present")
