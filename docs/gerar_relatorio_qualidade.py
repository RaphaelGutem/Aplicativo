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
    header = ParagraphStyle("TableHeader", parent=small, fontName="Arial-Bold", textColor=colors.white)
    story = [
        Spacer(1, 2.4 * cm),
        p("Relatório de Qualidade", title),
        p("Voz Cidadã | MVP Android | consolidação: 30/11/2026 | base: 3d58516", subtitle),
        p("Finalidade", h1),
        p("Este documento consolida evidências já executadas, relacionadas à ISO/IEC 25010, sem alegar certificação ou conformidade formal. Testes da aplicação e cobertura não foram reexecutados no fechamento documental. As fontes são docs/qualidade.md, docs/estrategia_testes.md e os registros em docs/evidencias/.", body),
        p("Escopo entregue", h1),
        p("O MVP permite acesso demonstrativo, Home, cadastro de demanda, Room local, listagem, busca por título, filtros e detalhes, Perfil demonstrativo e orientação de redefinição de senha. Não há autenticação, envio de e-mail, conta persistida, cancelamento, WorkManager, backend ou sincronização.", body),
        p("Evidências verificadas", h1),
    ]
    evidence = [
        [p("Verificação", header), p("Resultado", header)],
        [p("Testes unitários", small), p("25 aprovados; use cases, modelos, Repository, ViewModel e factory.", small)],
        [p("Lint", small), p("lintDebug concluído sem erros bloqueantes.", small)],
        [p("Build", small), p("assembleDebug e assembleDebugAndroidTest concluídos.", small)],
        [p("Instrumentados e UI", small), p("OK (5 tests): três de UI Compose com fake, um DAO Room em memória e um de contexto. Android 17/API 37; entrega 763c710, código 03cecaf.", small)],
        [p("Cobertura central", small), p("94,68% (89/94 linhas), JaCoCo, medição histórica 6e1038c.", small)],
        [p("Cobertura global", small), p("11,32% (98/866 linhas), escopo distinto e anterior às novas telas.", small)],
        [p("CI remoto", small), p("Runs 46397630287 (PR) e 46396962693 (push main): success, conforme registro já verificado em ci-cd.md.", small)],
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
        ("Segurança", "Inspeção estática e árvore de dependências resolvidas; backup automático desabilitado. Room sem criptografia de banco e login demonstrativo. Scanner de vulnerabilidades não foi executado; não se conclui ausência de CVEs."),
        ("Usabilidade", "Campos rotulados, validações, capturas reais, semântica básica e fonte a 130% em Login, Perfil e Redefinição. Não houve coleta com usuários nem teste manual com TalkBack; teclado virtual não validado visualmente."),
        ("Confiabilidade", "Room, migração 1→2, tratamento de exceção no ViewModel, 25 unitários e cinco instrumentados aprovados. Os três testes de UI usam Repository fake. A persistência com Room real foi observada após reinício por ADB."),
        ("Desempenho", "Consultas locais são ordenadas no DAO. Não existe medição com 100 demandas ou teste de carga."),
        ("Manutenibilidade", "Há Data/Domain/UI, Repository e use cases. Navegação por inteiros e estado em remember são débitos técnicos conhecidos."),
    ]
    for heading, text in quality:
        story += [p(heading, h2), p(text, body)]
    story += [p("Requisitos, elicitação e BDD", h1), p("Há 12 requisitos funcionais priorizados, seis requisitos não funcionais mensuráveis, regras e personas hipotéticas. Foram preparados teste de usabilidade moderado, questionário pós-teste e modelos anônimos. Não houve coleta real: não há participantes, respostas, amostra ou resultados. Seis cenários Gherkin especificam aceitação; o .feature não é uma suíte Cucumber executada.", body)]
    story += [p("Cobertura: leitura correta", h1), p("O relatório central inclui domain/model, domain/usecase, data/repository e DemandaViewModel*, incluindo factory/coroutines. A meta de 70% foi superada apenas nesse escopo da medição registrada. O global inclui UI, tema e Room gerado. Não se atribui 94,68% ao app inteiro nem às telas novas; os números não foram recalculados neste fechamento.", body)]
    story += [p("Pendências reais", h1)]
    risks = [
        "Realizar a coleta consentida com usuários e analisar dados reais; depende de participação humana.",
        "Executar scanner de vulnerabilidades e registrar/tratar resultados; inspeção estática não substitui varredura.",
        "Revisar esta consolidação e decidir sua publicação/integração; sem push ou merge automático.",
    ]
    for item in risks:
        story.append(p(f"• {item}", body))
    story += [PageBreak(), p("Caixa-preta e rastreabilidade", h1)]
    cases = [
        [p("Caso", header), p("Resultado e evidência existente", header)],
        [p("CP-01: cadastro válido", small), p("Aprovado no teste Compose com fake; cadastro e listagem com Room real capturados em ui-captures/cadastro-valido.png e listagem.png.", small)],
        [p("CP-02: obrigatórios vazios", small), p("Botão indisponível, aprovado no teste Compose e captura cadastro-inicial.png.", small)],
        [p("CP-03: espaços", small), p("Rejeição exercida por unitários de validação/registro/ViewModel e por descrição em branco no teste Compose.", small)],
        [p("CP-04 e CP-05: lista/detalhes", small), p("Aprovados no fluxo Compose; capturas listagem.png e detalhes.png do app com Room real.", small)],
        [p("CP-06: reinício", small), p("Demanda preservada no roteiro por ADB; persistencia.png. Não é parte do teste Compose com fake.", small)],
        [p("CP-07: enum inválido", small), p("Não executado: não há seleção arbitrária pela UI. Não prova resistência a corrupção do banco ou entrada externa.", small)],
    ]
    case_table = Table(cases, colWidths=[4.2 * cm, 11.5 * cm], repeatRows=1)
    case_table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#0B4F6C")),
        ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
        ("GRID", (0, 0), (-1, -1), 0.35, colors.HexColor("#B8C7CE")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ]))
    story += [case_table, p("Assinatura do APK disponível", h1), p("Neste fechamento foi executado apksigner verify --verbose sobre o APK Debug já existente, sem recompilar o app. Resultado: Verifies; v2 verificado; um assinante. Outros esquemas e SourceStamp não verificados nesse artefato. Não é scanner nem certificação de segurança.", body), p("SHA-256: 2F5EA28E18AFEE9CCC1B814FFEEFED521A5B995A6878D15A87AACA65DEB238C0", small)]
    story += [p("Conciliação de branches", h1), p("Do commit correto 6e7a8f5 (feat/finalizacao-academica), foram adaptados os casos de caixa-preta; a assinatura foi verificada no APK disponível e o PDF foi regenerado. O texto antigo de CI não verificada não foi incorporado. Não houve merge ou cherry-pick integral.", body), p("feature/cadastro-cidadao duplica telas/navegação e também adiciona cadastro, cancelamento, WorkManager/limpeza e alterações Room fora do MVP. Não deve ser reincorporada ao fechamento. feature/design-system já possui tokens equivalentes e a mesma imagem de referência integrados.", body)]
    story += [p("Fontes e conclusão", h1), p("Consultar docs/qualidade.md, docs/estrategia_testes.md, docs/requisitos.md, docs/elicitation/ e docs/evidencias/{ui-acessibilidade,ci-cd,seguranca-estatica}.md. Capturas são evidências de estado, complementadas pelos testes e roteiros registrados. O MVP tem evidências técnicas de funcionamento; coleta real e scanner permanecem pendentes para os critérios acadêmicos que os exigirem.", body)]
    doc = SimpleDocTemplate(str(OUTPUT), pagesize=A4, rightMargin=2 * cm, leftMargin=2 * cm, topMargin=1.8 * cm, bottomMargin=1.8 * cm, title="Relatório de Qualidade - Voz Cidadã")
    doc.build(story, onFirstPage=footer, onLaterPages=footer)
    print(OUTPUT)


if __name__ == "__main__":
    main()
