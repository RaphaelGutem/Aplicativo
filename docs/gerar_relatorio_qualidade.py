"""Gera o PDF a partir de docs/qualidade.md e recusa mais de oito páginas."""
from pathlib import Path
import html
import re
import shutil
from pypdf import PdfReader
from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, PageBreak, Table, TableStyle

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "docs/qualidade.md"
OUTPUT = ROOT / "output/pdf/relatorio-qualidade-voz-cidada.pdf"
DOC_COPY = ROOT / "docs/relatorio-qualidade-voz-cidada.pdf"
GREEN = colors.HexColor("#0B5A2B")


def register_fonts():
    pairs = [
        (Path("C:/Windows/Fonts/arial.ttf"), Path("C:/Windows/Fonts/arialbd.ttf")),
        (Path("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"), Path("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf")),
    ]
    for regular, bold in pairs:
        if regular.exists() and bold.exists():
            pdfmetrics.registerFont(TTFont("Voz", str(regular)))
            pdfmetrics.registerFont(TTFont("Voz-Bold", str(bold)))
            pdfmetrics.registerFontFamily("Voz", normal="Voz", bold="Voz-Bold", italic="Voz", boldItalic="Voz-Bold")
            return "Voz", "Voz-Bold"
    return "Helvetica", "Helvetica-Bold"


def markup(text):
    text = html.escape(text, quote=True)
    text = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", text)
    text = re.sub(r"\[([^\]]+)\]\((https?://[^)]+)\)", r'<link href="\2" color="#0B5A2B">\1</link>', text)
    text = re.sub(r"\[([^\]]+)\]\([^)]+\)", r"\1", text)
    return text


def main():
    regular, bold = register_fonts()
    body = ParagraphStyle("body", fontName=regular, fontSize=9, leading=12, spaceAfter=6)
    h1 = ParagraphStyle("h1", parent=body, fontName=bold, fontSize=17, leading=21, textColor=GREEN, spaceAfter=13)
    h2 = ParagraphStyle("h2", parent=body, fontName=bold, fontSize=11, leading=14, textColor=GREEN, spaceBefore=9, spaceAfter=6)
    cell = ParagraphStyle("cell", parent=body, fontSize=8, leading=10, spaceAfter=0)
    head = ParagraphStyle("head", parent=cell, fontName=bold, textColor=colors.white)
    width = A4[0] - 3.2*cm

    def footer(canvas, doc):
        canvas.saveState()
        canvas.setFont(regular, 8)
        canvas.setFillColor(GREEN)
        canvas.drawString(1.6*cm, A4[1] - .9*cm, "VOZ CIDADÃ | Engenharia de Qualidade")
        canvas.setFillColor(colors.HexColor("#666666"))
        canvas.drawString(1.6*cm, .8*cm, "Auditoria de 30/11/2026 | Evidências e limites explícitos")
        canvas.drawRightString(A4[0] - 1.6*cm, .8*cm, f"Página {doc.page}/8")
        canvas.restoreState()

    lines = SOURCE.read_text(encoding="utf-8").splitlines()
    story = []
    index = 0
    while index < len(lines):
        line = lines[index].strip()
        if not line:
            index += 1
            continue
        if line == "<!-- page -->":
            story.append(PageBreak()); index += 1; continue
        if line.startswith("# "):
            story.append(Paragraph(markup(line[2:]), h1)); index += 1; continue
        if line.startswith("## "):
            story.append(Paragraph(markup(line[3:]), h2)); index += 1; continue
        if line.startswith("|"):
            rows = []
            while index < len(lines) and lines[index].strip().startswith("|"):
                parts = [v.strip() for v in lines[index].strip().strip("|").split("|")]
                if not all(re.fullmatch(r":?-+:?", v or " ") for v in parts):
                    rows.append(parts)
                index += 1
            count = len(rows[0])
            ratios = {2: [.43, .57], 3: [.28, .25, .47], 4: [.13, .40, .17, .30]}.get(count, [1/count]*count)
            if count == 4 and "característica" in rows[0][0]:
                ratios = [.22, .29, .21, .28]
            table = Table([[Paragraph(markup(value), head if r == 0 else cell) for value in row] for r,row in enumerate(rows)],
                          colWidths=[width*v for v in ratios], repeatRows=1, hAlign="LEFT")
            table.setStyle(TableStyle([
                ("BACKGROUND", (0,0), (-1,0), GREEN),
                ("ROWBACKGROUNDS", (0,1), (-1,-1), [colors.white, colors.HexColor("#F5F7F2")]),
                ("GRID", (0,0), (-1,-1), .35, colors.HexColor("#D1D8CF")),
                ("VALIGN", (0,0), (-1,-1), "TOP"),
                ("TOPPADDING", (0,0), (-1,-1), 5),
                ("BOTTOMPADDING", (0,0), (-1,-1), 5),
                ("LEFTPADDING", (0,0), (-1,-1), 6),
                ("RIGHTPADDING", (0,0), (-1,-1), 6),
            ]))
            story.extend([table, Spacer(1,7)])
            continue
        if line.startswith("- "):
            story.append(Paragraph("- " + markup(line[2:]), body)); index += 1; continue
        paragraph = [line]
        index += 1
        while index < len(lines) and lines[index].strip() and not lines[index].lstrip().startswith(("#", "|", "- ", "<!--")):
            paragraph.append(lines[index].strip()); index += 1
        story.append(Paragraph(markup(" ".join(paragraph)), body))

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    temporary = OUTPUT.with_name("relatorio-qualidade-voz-cidada.validacao.pdf")
    doc = SimpleDocTemplate(str(temporary), pagesize=A4, leftMargin=1.6*cm, rightMargin=1.6*cm,
                            topMargin=1.5*cm, bottomMargin=1.4*cm,
                            title="Voz Cidadã - Engenharia de Qualidade", author="Equipe Voz Cidadã")
    doc.build(story, onFirstPage=footer, onLaterPages=footer)
    reader = PdfReader(str(temporary))
    if len(reader.pages) > 8:
        raise RuntimeError(f"PDF tem {len(reader.pages)} páginas; revisar fonte/layout antes de entregar")
    if len(reader.pages) != 8:
        raise RuntimeError(f"Esperadas oito seções/páginas; encontrado {len(reader.pages)}")
    if not all((page.extract_text() or "").strip() for page in reader.pages):
        raise RuntimeError("Página vazia não aceita")
    temporary.replace(OUTPUT)
    shutil.copyfile(OUTPUT, DOC_COPY)
    print(f"{OUTPUT} | {len(reader.pages)} páginas | cópia em {DOC_COPY}")


if __name__ == "__main__":
    main()
