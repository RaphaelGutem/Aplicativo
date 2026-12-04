# Perguntas de defesa e respostas fundamentadas

**Por que Kotlin e Coroutines?** Kotlin suporta classes de dados, nulabilidade e funções suspensas. Coroutines permitem operações assíncronas sem bloquear a UI; cancelamento é preservado, não convertido em sucesso.

**Como Compose é usado?** Composables observam estado dos ViewModels e recompõem a interface. O design compartilhado continua em tema/componentes; não houve redesign global para adicionar o assistente.

**Como MVVM separa responsabilidades?** UI emite eventos; DemandaViewModel, CidadaoViewModel e NovaDemandaViewModel coordenam estado. Use Cases validam regras e interfaces desacoplam persistência/serviço. A UI não consulta Room diretamente.

**Qual o papel do Repository?** Contratos do domínio permitem trocar fonte e usar fakes em testes. Implementações convertem modelos/entidades e delegam ao DAO; estado é verificado novamente em atualização/transação para concorrência.

**Quais são os três módulos?** Perfil local, registro de demandas e consulta/acompanhamento/cancelamento. São módulos funcionais; há um único módulo Gradle app.

**Como os dados sobrevivem à reabertura?** Room4 usa arquivo interno. Migrações1→2 (mesmo esquema),2→3 (perfil),3→4 (status/checkpoints) são preservadas. Nesta extensão apenas se exportou o schema; não mudou versão nem houve migração destrutiva. E2E usa arquivo de teste isolado e o reabre.

**Como funciona a retenção?** Canceladas/Recusadas elegíveis após24h verificadas; outros estados não são apagados. Worker e consulta iniciam limpeza idempotente. UTC+tempo monotônico/checkpoint protegem contra relógio alterado; tempo desligado/sem checkpoint após reboot pode atrasar exclusão. A data do estado é persistida e transições a reiniciam.

**O perfil é uma conta?** Não. Há um nome/e-mail local por instalação, sem senha/autenticação, comprovação de identidade ou propriedade do e-mail. Login/reset demonstrativos não constituem controle de acesso.

**O chat já usa IA real?** Não existe backend/provedor. Há cliente HTTPS/contrato, estados, consentimento e revisão editável preparados. Sem URL configurada, formulário manual segue disponível e chat informa indisponibilidade.

**Quando o chat grava?** Nunca durante conversa. Um rascunho completo pode abrir revisão; somente Registrar demanda chama o fluxo existente. E2E verifica Room vazio antes e preenchido após confirmação. Respostas de teste não são apresentadas como IA real.

**Por que não colocar chave no APK?** O APK pode ser inspecionado. O provedor deve ser chamado por backend seguro, com chave no servidor, autenticação e limites. A configuração aceita apenas URL pública HTTPS; não configura credencial.

**Como são tratados erros?** Falha de cadastro libera retry sem sucesso fictício; chat mantém texto/histórico, cancela resposta antiga e informa erro. A listagem atual transforma falha em vazio: limitação de UX documentada, não resolvida para evitar refatoração fora da prioridade.

**Quais testes foram aprovados?**60 unitários,23 instrumentados locais. Instrumentados incluem Room/Worker/migração, contrato HTTPS com transporte controlado, formulário contra envio duplicado, Compose com fake e dois E2E com Room de arquivo real.

**Há mocks/fakes?** Sim, interfaces permitem repositórios/serviços/relógios controlados. Testes de UI usam fakes quando o objetivo é navegação; os E2E adicionais conectam UI às camadas reais e a Room isolado. Não se chama fake de integração com provedor.

**Como foram usados EP e BVA?** Classes branco/válido/inválido de nome/e-mail/relato; fronteiras de24h±1ms e estados elegíveis; chat1/4000/4001 caracteres e20/21 mensagens, resposta parcial/inválida. [Rastreabilidade](rastreabilidade.md) identifica classes/testes.

**A cobertura supera70%?** Central241/259=93,05%, incluindo domínio, Use Cases, Repository, todos os ViewModels e DAO autoral. Global267/1568=17,03%, com UI/tema/gerados. O gate exige70% central; isso não significa93% do app inteiro ou qualidade sem falhas.

**O que mede o JMeter?** Carga de10 usuários x20 consultas contra SQLite desktop com schema exportado,100 registros sintéticos e SQL do DAO.200 consultas,zero erros,p95=10ms. Não mede renderização Android, Room concorrente em dispositivo ou API/IA.

**Foi feito scanner de segurança?** A atualização OWASP Dependency-Check13 falhou na NVD por chave ausente/inválida; nenhuma varredura foi concluída. Inspeção e lint foram feitos; não comprovam ausência de CVEs. O teste não funcional exigido foi atendido pela alternativa JMeter.

**Houve usuários reais?** Não. Foram aplicadas análise de personas hipotéticas e benchmarking documental de fontes oficiais. Questionário/protocolo estão preparados; modelos vazios não são respostas coletadas.

**Como a IA ajudou a qualidade?** Codex apoiou leitura do enunciado, limites/testes, inspeção de concorrência, diagnóstico de selectors/layout e documentação. XML/logs comprovam resultados; revisão e defesa humanas permanecem necessárias. [Registro](uso_ia_qualidade.md).

**Como Git/CI são usados?** Branch isolada feat/conformidade-academica-chat, commits por tema e nenhum merge automático. Push em branches, PR para main e execução manual; build/unitários/lint/JaCoCo/gate e instrumentação API35 em jobs separados. Run46519655778 do código7e11990 aprovou ambos.

**Existe CD?** Não há deploy, Play Store ou release assinado. Publicar APK de debug como artefato da CI não equivale a distribuição de produção.

**Há certificação ISO ou de acessibilidade?** Não. A matriz documenta metas/evidências/limites. Sem avaliação com usuários/TalkBack, scanner concluído ou latências completas, não se declara conformidade formal.
