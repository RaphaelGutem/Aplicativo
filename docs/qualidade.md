# Relatório de qualidade - Voz Cidadã

Data de referência: 28/11/2026. Esta avaliação usa evidências do MVP e não declara certificação ISO/IEC 25010.

## Evidências reais

O MVP entrega cadastro, persistência local, consulta, busca, filtros e detalhes. Na verificação local mais recente, `testDebugUnitTest` aprovou 20 testes, `lintDebug` não encontrou erros bloqueantes e `assembleDebug` e `assembleDebugAndroidTest` concluíram. No emulador Pixel_9_Pro (Android 17/API 37), o runner ADB executou dois testes instrumentados com resultado `OK (2 tests)`, incluindo o DAO Room.

| Característica | Evidência | Limitação e ação |
|---|---|---|
| Segurança | Não há comunicação remota nem credenciais persistidas; inspeção estática não encontrou segredos textuais ou permissões de rede. | Falta scanner OWASP/Snyk e política de backup/privacidade. |
| Usabilidade | Material 3, campos rotulados, bloqueio de cadastro inválido e erro de persistência. | Falta teste com usuários, acessibilidade e capturas reais. |
| Confiabilidade | Room, migração 1→2, tratamento de erro no ViewModel, testes unitários e DAO instrumentado executado. | Persistência foi validada após reinício; falta automatizar o fluxo de UI. |
| Desempenho | Consulta local ordenada pelo DAO. | Falta medição com volume de dados. |
| Manutenibilidade | Data/Domain/UI, Repository, use cases e CI. | Navegação por inteiros e estado em `remember`; evitar refatoração ampla no prazo. |

## Testes

| Nível | Evidência | Situação |
|---|---|---|
| Unitário | Use cases, modelos, repository com Fake DAO e ViewModel com Fake Repository | 20 aprovados |
| Integração | DAO Room in-memory em `androidTest` | Executado no emulador: aprovado |
| UI | Dependências Compose presentes | Não há teste de UI |
| Não funcional | Nenhuma ferramenta de carga ou segurança | Pendente |

Há casos válidos, campos ausentes/em branco, ordenação e falhas do repository. Não há relatório de cobertura; portanto não se afirma 70% de cobertura.

## CI/CD e ações imediatas

`.github/workflows/ci.yml` executa testes unitários, lint e build em `push` para `main` e pull requests para `main`. Não executa instrumentados, cobertura ou análise de segurança. A evidência válida de CI deve ser uma execução verde de pull request.

1. Criar teste Compose de cadastro e lista.
2. Medir cobertura e verificar dependências antes da apresentação.
