from pathlib import Path

from docx import Document
from pypdf import PdfReader


ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "00-source-reference"
OUT = ROOT / "99-validation" / "source-text"
OUT.mkdir(parents=True, exist_ok=True)


def extract_docx(path: Path) -> str:
    doc = Document(path)
    lines = [f"# {path.name}", ""]
    for paragraph in doc.paragraphs:
        text = paragraph.text.strip()
        if text:
            lines.append(text)
    for table_index, table in enumerate(doc.tables, 1):
        lines.extend(["", f"## Table {table_index}"])
        for row in table.rows:
            lines.append(" | ".join(cell.text.strip().replace("\n", " / ") for cell in row.cells))
    return "\n".join(lines)


def extract_pdf(path: Path) -> str:
    reader = PdfReader(path)
    lines = [f"# {path.name}", f"Pages: {len(reader.pages)}", ""]
    for index, page in enumerate(reader.pages, 1):
        lines.extend([f"## Page {index}", page.extract_text() or "", ""])
    return "\n".join(lines)


for source_path in sorted(SOURCE.iterdir()):
    if source_path.suffix.lower() == ".docx":
        text = extract_docx(source_path)
    elif source_path.suffix.lower() == ".pdf":
        text = extract_pdf(source_path)
    else:
        continue
    (OUT / f"{source_path.stem}.txt").write_text(text, encoding="utf-8")
    print(source_path.name, len(text))
