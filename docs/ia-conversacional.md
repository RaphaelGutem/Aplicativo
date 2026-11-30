# Nova Demanda - integração conversacional preparada

## Estado real

O solicitante confirmou que ainda não existe backend/provedor. O app padrão mantém o cadastro manual e mostra **IA não configurada**. A área do assistente informa indisponibilidade e não fabrica respostas. O chat está implementado para receber um serviço HTTPS futuro, mas não há evidência de conversa com um modelo real.

Fluxo preparado: consentir envio de mensagens → descrever problema → receber pergunta complementar/proposta → revisar resumo → corrigir formulário → tocar em **Registrar demanda**. O único ponto de persistência continua sendo o fluxo existente do formulário. Não se criam protocolos oficiais: o ID continua sendo o UUID local do registro.

## Arquitetura e contrato

`TelaNovaDemanda` → `NovaDemandaViewModel` → `ConversarDemandaUseCase` → `AssistenteDemanda` → `AssistenteHttp` → **proxy HTTPS a disponibilizar**. O serviço não tem acesso ao Repository. A confirmação segue `DemandaViewModel`/`RegistrarDemandaUseCase`/Room 4; não foi necessária migração.

Configuração futura: propriedade Gradle pública `vozCidada.aiProxyUrl`, com URL HTTPS completa do endpoint. Não aceita HTTP, userinfo, query ou fragmento que possam transportar credenciais. O valor padrão vazio desabilita a integração. **Não coloque chave de provedor, token compartilhado ou segredo em Gradle/BuildConfig/Android.**

Request `POST`, `Content-Type: application/json; charset=utf-8`:

```json
{"mensagens":[{"papel":"USUARIO","texto":"Relato informado pelo cidadão"}]}
```

Resposta de pergunta complementar, sem completar dados desconhecidos:

```json
{"mensagem":"Pode detalhar o problema?","rascunho":null}
```

Resposta de proposta (estrutura ilustrativa de contrato, não uma execução de IA):

```json
{"mensagem":"Revise as informações","rascunho":{"titulo":"Texto fornecido/revisável","descricao":"Relato organizado","categoria":"OUTROS","localizacao":null}}
```

Categoria deve ser um nome real do enum `Categoria`. Campos ausentes permanecem vazios/nulos. Proposta só fica revisável com título/descrição não brancos e categoria válida. O usuário revisa tudo; essa validação não prova que um modelo não alucina. Dados não fornecidos, localização e categoria ambígua devem gerar pergunta do backend. Não há registro automático a partir de texto do assistente.

## Controles técnicos e pendências

- Consentimento antes de habilitar envio; somente histórico digitado naquela conversa. Perfil, senha demonstrativa e histórico Room não são enviados automaticamente.
- HTTPS com validação padrão de certificados, redirects desabilitados, timeout de conexão/leitura e resposta limitada a 64 KiB. Nenhum trust manager permissivo ou log de relatos/chaves.
- Limites de transporte: 20 mensagens no histórico e 4.000 caracteres por mensagem. São limites do chat, não novos limites para os campos manuais do MVP.
- Envios simultâneos bloqueados; falha preserva o texto e oferece formulário. Limpar cancela a consulta anterior para impedir resposta atrasada.
- O proxy deverá guardar o segredo do provedor fora do app, autenticar/autorizar clientes com credenciais de sessão reais, aplicar rate limit, definir privacidade/retenção, validar saída e não registrar relato automaticamente. O login demonstrativo atual **não fornece essa autenticação**. Não publicar um proxy aberto.
- Disponibilizar serviço, autenticação e provedor; validar perguntas, categorização, ausência de alucinações, falhas e privacidade com modelo real. Estas etapas continuam pendentes.

Testes de contrato e serviço controlado são fixtures de teste identificadas. Não são evidência de integração online ou avaliação de qualidade de IA.
