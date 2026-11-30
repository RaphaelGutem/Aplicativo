# Rastreabilidade RF / US / RN / testes / evidências

Os IDs CT abaixo classificam casos reais, sem transformar a especificação Gherkin em uma execução Cucumber. As classes estão nos source sets Android convencionais, conforme `arquitetura.md`.

| RF / história / regra | Casos e técnica | Implementação | Automação e evidência |
|---|---|---|---|
| RF-01 / acesso / RN-07 | CT-01: usuário/senha vazios e preenchidos (EP) | `TelaLogin`, navegação | `FluxosUiInstrumentedTest`, E2E Room |
| RF-02/03/04 / US-01 / RN-01/02/03/04 | CT-02: vazio, brancos, 1 caractere, válidos (EP/BVA); localização nula | Validar/RegistrarDemandaUseCase, Repository, DAO | Unitários existentes; `FluxosRoomE2ETest`; XML de cobertura/instrumentação |
| RF-02 / US-01 / RN-07 | CT-03: dois toques durante persistência e retry após falha | `TelaCadastroDemanda.salvando` | `FormularioDemandaUiTest`; defeito D-01 corrigido |
| RF-05/06/07/08 / US-02 / RN-05/06 | CT-04: título corresponde/não corresponde, categoria/status combinados, detalhes | `TelaListaDemandas`, Repository/DAO | E2E Room busca/filtros/detalhes; unitários de ordenação |
| RF-09 / US-04 / RN-08 | CT-05: ativos/terminais, dispensar/confirmar (EP) | CancelarDemandaUseCase, SQL condicional | `CancelarDemandaUseCaseTest`, Room e E2E |
| RF-10 / US-03 / RN-09 | CT-06: nome 0/1/branco, e-mail válido/inválido, duplicidade | Validar/CadastrarCidadao, Repository/VM | Unitários + Room/E2E com reabertura |
| RF-11 / orientação | CT-07: vazio/preenchido, feedback sem envio | `TelaRedefinirSenha` | `FluxosUiInstrumentedTest`; não testa recuperação real inexistente |
| RF-15 / US-05 / RN-10 | CT-08: 24h−1ms, 24h, 24h+1ms; cancelada/recusada/outros; relógio/reboot/repetição | Política, helpers DAO, Repository, Worker | `AvaliarRetencaoDemandaUseCaseTest`, `DemandaRepositoryImplTest`, `RetencaoDemandaInstrumentedTest` |
| RF-13/14 / US-06 / RN-11/12 | CT-09: 1/4000/4001 caracteres; 20/21 mensagens; falha/resposta inválida (BVA/EP) | Caso de uso, ViewModel e contrato HTTPS | Unitários, `AssistenteHttpInstrumentedTest`; IA real pendente |
| RF-14 / US-06 / RN-11 | CT-10: proposta → corrigir → confirmar, zero registros antes do clique | Formulário revisável e fluxo existente | `FluxosRoomE2ETest`, serviço de teste controlado + Room real |
| RNF-01 / desempenho SQL | CT-NF-01: 10 threads ×20 consultas; 100 linhas ordenadas, <=2s | SQL real da listagem/schema exportado | JMeter, JTL e resumo em `evidencias/carga/`; não comprova UI Android |
| RNF-02/03 / manutenibilidade | CT-Q-01: >=70% linhas centrais, testes/lint/build sem erros | JaCoCo/gate/workflow | XMLs e métricas em `evidencias/auditoria/`; GitHub Actions |
| RNF-05 / confiabilidade | CT-Q-02: fechar/reabrir arquivo e conferir dados | Room/Repository | E2E Room, migrações e retenção instrumentados |
| RNF-06 / segurança | CT-Q-03: scanner de dependências | OWASP Dependency-Check 13.0.0 | Atualização NVD falhou; scan não concluído, meta não comprovada |
| RF-12 / sincronização | Fora do MVP | Sem backend | Não implementado nem apresentado como testado |

## EP/BVA: limites e oráculos

- Texto manual: válido não branco; inválido vazio ou somente espaços. Limites 0/1 caractere e Unicode. Não existe máximo de formulário no produto; não se inventa BVA de um máximo inexistente.
- Chat: transporte aceita de 1 a 4000 caracteres; 4001 rejeitado sem chamar serviço. Histórico até20; 21 rejeitado. São limites do chat, não do cadastro manual.
- Retenção: 86.399.999/86.400.000/86.400.001 ms, nos dois estados elegíveis; controles monotônicos e do relógio devem também permitir exclusão. Outros estados nunca são removidos pela regra.
- Estado: três ativos permitem cancelar; três terminais impedem. Nova transição reinicia marcação; repetir mesmo estado não renova prazo. Oráculo é o registro realmente mantido/removido e sua data, não somente retorno booleano.
- Desempenho SQL: zero amostras ou JTL vazio é erro; 200 amostras reais, zero falhas e p95<=2000ms. Oráculo do sampler inclui quantidade e ordenação, além do tempo.

## Defeitos e densidade observada

| ID | Achado confirmado | Correção/validação | Situação |
|---|---|---|---|
| D-01 | Formulário aceitava novas ativações enquanto aguardava callback de persistência; cada chamada podia produzir UUID diferente | Flag `salvando`, desabilitar ação e permitir retry após falha; `FormularioDemandaUiTest` | Corrigido |

Métrica restrita desta auditoria: 1 defeito de produto registrado / 2,336 KLOC físicas Kotlin = **0,428 defeito observado/KLOC**. Linhas incluem imports/comentários; método e contagem estão em `metricas.json`/`registrar_metricas.py`. Não há inventário histórico completo; não se presume zero defeitos desconhecidos nem se mede densidade histórica por contar PRs.

A ambiguidade do seletor Recebida e a necessidade de rolar até Acompanhar em tela menor são correções de testes, registradas no histórico de validação, não novos defeitos de produto.
