# Elicitação aplicada: personas e benchmarking documental

Data: 30/11/2026. Pesquisa de mesa conduzida nesta auditoria, sem login em plataformas, entrevistas, participantes ou coleta de respostas. O questionário em `protocolo_feedback.md` continua **preparado e não aplicado**.

## Técnica 1 - modelagem de personas como hipóteses

Procedimento: analisar o problema de registro disperso, os fluxos existentes e as tarefas de quem cadastra/consulta; separar objetivos e dificuldades esperadas; representar dois perfis hipotéticos; ligar objetivos a requisitos; preparar validação posterior pelo instrumento existente.

| Persona hipotética | Objetivo/necessidade inferida | Requisito e critério |
|---|---|---|
| Ana, 34 anos, registra ocorrências | Descrever, categorizar, conferir e salvar com retorno claro | RF-02/RF-03; confirmar com campos válidos, impedir duplicidade |
| Carlos, 59 anos, consulta demandas | Encontrar registros e compreender status sem navegação ambígua | RF-05 a RF-08; busca/filtros/detalhes e estado vazio claro |

Idades, nomes e necessidades são construção analítica, **não pessoas entrevistadas ou resultados empíricos**. Os perfis já existiam em `requisitos.md`; esta etapa explicita o método, a rastreabilidade e seus limites, sem apresentar uma nova coleta fictícia.

## Técnica 2 - benchmarking documental

Critérios previamente escolhidos: entrada da manifestação, revisão/confirmar, consulta e identificação do atendimento, fluxo conversacional. Fontes primárias públicas efetivamente consultadas:

- [Fala.BR - orientação oficial de registro e acompanhamento](https://www.gov.br/mdr/pt-br/acesso-a-informacao/sic/como-registrar-e-acompanhar-manifestacao/): apresenta classificação do relato, revisão antes do envio e consulta posterior com identificação do atendimento.
- [SP156 - perguntas frequentes da Prefeitura de São Paulo](https://www2.prefeitura.sp.gov.br/web/inovacao/w/acesso_a_informacao/350229): descreve solicitação por assistente virtual com perguntas e confirmação, além de consulta em canais digitais.

| Observação documental | Decisão para o MVP | Rastreabilidade |
|---|---|---|
| Relato organizado em campos/assunto e revisado antes do envio | Preservar título, descrição, categoria e confirmação explícita | RF-02/RF-03, RN-01/RN-03, US-01 |
| Cidadão acompanha o que já registrou | Preservar lista, filtros, detalhes e estado real do registro | RF-05 a RF-08, US-02 |
| Assistente coleta informações e solicita confirmação | Preparar contrato conversacional e revisão, sem fingir serviço conectado | RF-13/RF-14, RN-11/RN-12, US-06 |
| Plataformas públicas usam identificação de atendimento própria | Não copiar protocolo oficial; o MVP tem somente UUID local | RN-04, limitações do produto |

As decisões são inferências de análise para um aplicativo local acadêmico, não comparação de desempenho, segurança ou satisfação dos serviços. Não foram reproduzidas telas, testados fluxos autenticados, cadastradas manifestações ou inferidos detalhes de backend dessas plataformas.

## Resultado e validação futura

Há duas técnicas documentadas aplicadas no nível analítico permitido pelo enunciado: personas hipotéticas e benchmarking de fontes primárias. Isso **não significa validação com usuários reais**. Recrutamento, consentimento, respostas, análise empírica e confirmação das personas continuam pendentes e usam os modelos já existentes, sem preenchimento inventado.
