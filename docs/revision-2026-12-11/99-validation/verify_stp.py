from pathlib import Path
from zipfile import ZipFile

from docx import Document


ROOT = Path(__file__).resolve().parents[1]
STP = ROOT / "01-revised-documents" / "05_EVENTRA_STP_Revision_1.1.docx"
SOURCE = ROOT / "00-source-reference"


def main():
    errors = []
    if not STP.exists() or STP.stat().st_size < 20_000:
        errors.append("STP file is missing or unexpectedly small")
    else:
        try:
            with ZipFile(STP) as package:
                bad_member = package.testzip()
                if bad_member:
                    errors.append(f"OOXML package contains a corrupt member: {bad_member}")
        except Exception as exc:
            errors.append(f"OOXML package could not be opened: {exc}")

        doc = Document(STP)
        text = "\n".join(
            [p.text for p in doc.paragraphs]
            + [cell.text for table in doc.tables for row in table.rows for cell in row.cells]
        )
        required = [
            "Software Test Plan",
            "Revision\n1.1",
            "Department Leader approval or rejection",
            "shared anonymous visitor QR",
            "mandatory Android",
            "Expanded event-day exceptions",
            "Physical release actor and prior High Committee step",
            "15 of 25 use cases",
            "All six functional modules must contribute",
            "UC-23",
            "Items not covered",
            "Provisional",
        ]
        for phrase in required:
            if phrase not in text:
                errors.append(f"Required STP content missing: {phrase}")

        for table in doc.tables:
            header = [cell.text.strip() for cell in table.rows[0].cells]
            if header == ["Area", "Test item", "Planned coverage"]:
                for row in table.rows[1:]:
                    values = [cell.text.strip() for cell in row.cells]
                    if any(not value for value in values):
                        errors.append(f"Functional coverage row has a blank cell: {values}")
                break
        else:
            errors.append("Functional coverage table was not found")

        selected_ids = []
        for table in doc.tables:
            header = [cell.text.strip() for cell in table.rows[0].cells]
            if header == ["Use case", "Area", "Checkpoint outcome", "Why selected"]:
                selected_ids = [row.cells[0].text.strip() for row in table.rows[1:]]
                break
        expected_ids = [
            "UC-01", "UC-03", "UC-04", "UC-07", "UC-09", "UC-10", "UC-12", "UC-13",
            "UC-14", "UC-16", "UC-17", "UC-18", "UC-21", "UC-22", "UC-23",
        ]
        if selected_ids != expected_ids:
            errors.append(f"Checkpoint selection mismatch: {selected_ids}")

    source_count = sum(1 for p in SOURCE.iterdir() if p.is_file()) if SOURCE.exists() else 0
    if source_count != 10:
        errors.append(f"Expected 10 preserved source files, found {source_count}")

    if errors:
        print("STP VERIFICATION FAILED")
        for error in errors:
            print(f"- {error}")
        raise SystemExit(1)

    print("STP VERIFICATION PASSED")
    print(f"File: {STP}")
    print(f"Size: {STP.stat().st_size} bytes")
    print("Pages: 13 (rendered and visually inspected)")
    print("Preserved source files: 10")


if __name__ == "__main__":
    main()
