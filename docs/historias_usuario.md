# Histórias de usuário e aceitação

Os Gherkin correspondentes estão nos arquivos `.feature` vinculados por ID. São especificações; não há runner Cucumber. A automação é JUnit/Compose/Room, indicada na rastreabilidade, sem apresentar o `.feature` como teste executado.

## US-01 - Registrar uma demanda

Como cidadão, quero descrever uma demanda e confirmar o cadastro para consultá-la posteriormente.

Aceitação: título e descrição não brancos; localização opcional; categoria real; confirmação explícita; status Recebida e prioridade Média; impedir envio duplicado enquanto a persistência está pendente; informar falha sem falso sucesso.

Gherkin: `@US01` em [demandas.feature](features/demandas.feature). Automação: `ValidarDemandaUseCaseTest`, `RegistrarDemandaUseCaseTest`, `FormularioDemandaUiTest` e `FluxosRoomE2ETest`.

## US-02 - Encontrar e acompanhar demandas

Como cidadão, quero pesquisar e combinar filtros para localizar registros e abrir seus detalhes.

Aceitação: busca por título sem distinguir maiúsculas; combinar categoria/status; ordenar por criação decrescente; diferenciar vazio inicial e busca sem resultado; abrir detalhes reais e retornar à lista.

Gherkin: `@US02` em [demandas.feature](features/demandas.feature). Automação: `DemandaRepositoryImplTest`, `DemandaDaoInstrumentedTest` e fluxo UI/Room de busca/filtros/detalhes em `FluxosRoomE2ETest`.

## US-03 - Salvar perfil local

Como cidadão, quero salvar nome e e-mail no dispositivo para visualizar minha identificação na Home e no Perfil.

Aceitação: nome não branco; e-mail com validação básica; um perfil por instalação; preservar perfil existente; reabrir mantendo dados; não representar autenticação, validar identidade ou enviar e-mail.

Gherkin: `@US03` em [demandas.feature](features/demandas.feature). Automação: `CadastrarCidadaoUseCaseTest`, `ValidarCidadaoUseCaseTest`, `CidadaoRepositoryImplTest`, `CidadaoViewModelTest`, `CadastroCancelamentoInstrumentedTest` e `FluxosRoomE2ETest`.

## US-04 - Cancelar com confirmação

Como cidadão, quero cancelar uma demanda ativa após confirmar a ação para interromper seu acompanhamento ativo.

Aceitação: somente Recebida/Em análise/Em andamento; dispensar diálogo não altera banco; confirmar persiste Cancelada e data; não permitir cancelar estado terminal; permanecer consultável antes da retenção vencer.

Gherkin: `@US04` em [demandas.feature](features/demandas.feature). Automação: `CancelarDemandaUseCaseTest`, `DemandaViewModelTest`, `CadastroCancelamentoInstrumentedTest` e E2E com Room.

## US-05 - Aplicar retenção sem excluir cedo

Como responsável pelos dados locais, quero remover Canceladas/Recusadas após a retenção de 24 horas para limitar a manutenção desses registros.

Aceitação: abaixo de 24h não excluir; no limite ou acima, excluir somente estados elegíveis com tempo verificável; outras situações preservadas; repetição idempotente; nova transição reinicia prazo; não usar criação; sobreviver a reabertura. Reboot/relógio incerto podem atrasar, nunca antecipar deliberadamente a exclusão; legados iniciam janela na primeira observação.

Gherkin: `@US05` em [demandas.feature](features/demandas.feature). Automação: `AvaliarRetencaoDemandaUseCaseTest`, `RetencaoDemandaInstrumentedTest` e testes do Worker.

## US-06 - Assistência conversacional revisável (extensão)

Como cidadão, quero conversar com um assistente e revisar as informações organizadas antes de confirmar a demanda.

Aceitação: sem backend, informar indisponibilidade e manter cadastro manual; com serviço configurado, pedir consentimento antes de enviar mensagens; permitir perguntas complementares; dados ausentes não viram localização fictícia; categoria deve pertencer ao enum; revisão editável; nenhum registro antes do clique final; falha preserva texto.

Gherkin: [chat.feature](features/chat.feature). Automação de estados/contrato: `ConversarDemandaUseCaseTest`, `NovaDemandaViewModelTest`, `AssistenteHttpInstrumentedTest` e E2E com serviço controlado e Room. **Integração com IA real pendente** de backend, provedor, autenticação e validação. Fixtures não comprovam qualidade de um modelo.
