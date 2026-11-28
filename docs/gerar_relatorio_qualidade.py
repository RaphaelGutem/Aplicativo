from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    PageBreak,
    Paragraph,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)


ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "output" / "pdf" / "relatorio-qualidade-voz-cidada.pdf"
FONT = Path("C:/Windows/Fonts/arial.ttf")
FONT_BOLD = Path("C:/Windows/Fonts/arialbd.ttf")


def p(text, style):
    return Paragraph(text, style)


def footer(canvas, doc):
    canvas.saveState()
    canvas.setFont("Arial", 8)
    canvas.setFillColor(colors.HexColor("#536878"))
    canvas.drawString(2 * cm, 1.1 * cm, "Voz Cidadã - Relatório de qualidade")
    canvas.drawRightString(A4[0] - 2 * cm, 1.1 * cm, f"Página {doc.page}")
    canvas.restoreState()


def main():
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    pdfmetrics.registerFont(TTFont("Arial", str(FONT)))
    pdfmetrics.registerFont(TTFont("Arial-Bold", str(FONT_BOLD)))
    styles = getSampleStyleSheet()
    title = ParagraphStyle("Title", parent=styles["Title"], fontName="Arial-Bold", fontSize=22, leading=27, textColor=colors.HexColor("#0B4F6C"), alignment=TA_CENTER, spaceAfter=14)
    subtitle = ParagraphStyle("Subtitle", parent=styles["Normal"], fontName="Arial", fontSize=11, leading=15, alignment=TA_CENTER, textColor=colors.HexColor("#536878"), spaceAfter=20)
    h1 = ParagraphStyle("H1", parent=styles["Heading1"], fontName="Arial-Bold", fontSize=15, leading=19, textColor=colors.HexColor("#0B4F6C"), spaceBefore=10, spaceAfter=8)
    h2 = ParagraphStyle("H2", parent=styles["Heading2"], fontName="Arial-Bold", fontSize=11, leading=14, textColor=colors.HexColor("#0B4F6C"), spaceBefore=7, spaceAfter=5)
    body = ParagraphStyle("Body", parent=styles["BodyText"], fontName="Arial", fontSize=9.3, leading=13, spaceAfter=6)
    small = ParagraphStyle("Small", parent=body, fontSize=8, leading=10)
    story = [
        Spacer(1, 2.4 * cm),
        p("Relatório de Qualidade", title),
        p("Voz Cidadã | MVP Android | referência: 28/11/2026", subtitle),
        p("Finalidade", h1),
        p("Este documento consolida evidências técnicas reais da versão auditada. Ele avalia aspectos relacionados à ISO/IEC 25010, sem alegar certificação ou conformidade formal.", body),
        p("Escopo entregue", h1),
        p("O MVP permite acesso demonstrativo, cadastro de demanda, persistência local com Room, listagem, busca por título, filtros de categoria/status e detalhamento. Autenticação real, cadastro de cidadão, cancelamento, WorkManager, backend e sincronização não fazem parte desta branch de entrega.", body),
        p("Evidências verificadas", h1),
    ]
    evidence = [
        [p("Verificação", small), p("Resultado", small)],
        [p("Testes unitários", small), p("20 aprovados; use cases, modelos, repository e ViewModel.", small)],
        [p("Lint", small), p("lintDebug concluído sem erros bloqueantes.", small)],
        [p("Build", small), p("assembleDebug e assembleDebugAndroidTest concluídos.", small)],
        [p("Room instrumentado", small), p("Executado no emulador Android 17/API 37: OK (2 tests).", small)],
        [p("CI", small), p("Workflow versionado para testes unitários, lint e APK em main/PR.", small)],
    ]
    table = Table(evidence, colWidths=[4.2 * cm, 11.5 * cm], repeatRows=1)
    table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#0B4F6C")),
        ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
        ("FONTNAME", (0, 0), (-1, 0), "Arial-Bold"),
        ("GRID", (0, 0), (-1, -1), 0.35, colors.HexColor("#B8C7CE")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("BACKGROUND", (0, 1), (-1, -1), colors.HexColor("#F3F7F8")),
        ("LEFTPADDING", (0, 0), (-1, -1), 6),
        ("RIGHTPADDING", (0, 0), (-1, -1), 6),
        ("TOPPADDING", (0, 0), (-1, -1), 5),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
    ]))
    story += [table, PageBreak(), p("Avaliação de qualidade", h1)]
    quality = [
        ("Segurança", "Não há rede ou credenciais persistidas; inspeção estática não encontrou segredos textuais ou permissões de rede. Falta scanner de dependências/OWASP e política de privacidade e backup."),
        ("Usabilidade", "Material 3, campos rotulados, bloqueio de cadastro inválido e mensagem de erro de persistência. Faltam teste com usuários, acessibilidade e screenshots reais."),
        ("Confiabilidade", "Room, migração 1→2, tratamento de exceção no ViewModel, testes unitários e DAO instrumentado executado reduzem falhas. A persistência foi verificada após reinício."),
        ("Desempenho", "Consultas locais são ordenadas no DAO. Não existe medição com 100 demandas ou teste de carga."),
        ("Manutenibilidade", "Há Data/Domain/UI, Repository e use cases. Navegação por inteiros e estado em remember são débitos técnicos conhecidos."),
    ]
    for heading, text in quality:
        story += [p(heading, h2), p(text, body)]
    story += [p("Requisitos e BDD", h1), p("A especificação inclui 12 requisitos funcionais, 6 requisitos não funcionais mensuráveis, regras de negócio, priorização MoSCoW, duas técnicas de elicitação planejadas e duas personas de trabalho. Entrevistas e questionários não foram inventados: o documento afirma explicitamente que ainda não foram realizados. Seis cenários Gherkin descrevem registro, validação, busca, filtros e detalhes.", body)]
    story += [p("Riscos e ações antes da demonstração", h1)]
    risks = [
        "Executar connectedDebugAndroidTest em emulador/dispositivo e guardar a saída.",
        "Criar ao menos um teste Compose para cadastro e lista.",
        "Medir cobertura dos serviços centrais; não declarar 70% sem relatório.",
        "Executar análise de dependências e documentar o resultado.",
        "Apresentar apenas o escopo real do MVP e não recursos de branches não mescladas.",
    ]
    for item in risks:
        story.append(p(f"• {item}", body))
    story += [p("Conclusão", h1), p("O MVP está compilável e tem proteção automatizada básica. A prioridade acadêmica restante é produzir evidências executadas de dispositivo, UI, cobertura e segurança; tais evidências não foram simuladas neste relatório.", body)]
    doc = SimpleDocTemplate(str(OUTPUT), pagesize=A4, rightMargin=2 * cm, leftMargin=2 * cm, topMargin=1.8 * cm, bottomMargin=1.8 * cm, title="Relatório de Qualidade - Voz Cidadã")
    doc.build(story, onFirstPage=footer, onLaterPages=footer)
    print(OUTPUT)


if __name__ == "__main__":
    main()
