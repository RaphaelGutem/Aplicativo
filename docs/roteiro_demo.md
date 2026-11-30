# Roteiro de demonstração - Voz Cidadã

Usar dados de teste. O aplicativo não envia demandas a órgão público nem autentica contas.

1. Abrir pelo launcher: mostrar ícone/splash e login demonstrativo; tentar campos vazios, depois entrar com dados de demonstração.
2. Se o perfil local ainda não existir, usar Cadastre-se, validar nome/e-mail e salvar. Se já existir, mostrar Perfil; não apagar dados para repetir cadastro. Voltar e entrar na Home.
3. Abrir Nova demanda. Sem backend configurado, mostrar o aviso honesto e o formulário funcional. Em Sobre o assistente, mostrar indisponibilidade; não prometer resposta de IA.
4. Demonstrar bloqueio com título/descrição em branco. Preencher relato identificado como teste e categoria; local é opcional. Confirmar Registrar demanda.
5. Na lista, localizar o registro, combinar busca/filtros, abrir detalhes e retornar.
6. Nos detalhes de demanda ativa, abrir Cancelar demanda, primeiro dispensar e depois confirmar. Mostrar estado Cancelada e ausência de novo cancelamento. Avisar sobre exclusão definitiva após24h verificadas e possível atraso do Android.
7. Encerrar/reabrir e conferir perfil/demanda persistidos. Não adiantar relógio real nem tentar esperar24h na apresentação: os limites são demonstrados pelos testes com relógio injetado.
8. Mostrar Redefinição demonstrativa e feedback de que não envia e-mail nem altera senha.
9. Explicar os três módulos funcionais e o caminho Compose → ViewModel → Use Cases/Repository → Room4, com migrações preservadas e Worker para limpeza.
10. Apresentar resultados:60 unitários e23 instrumentados locais; cobertura central93,05% e global17,03%; JMeter200 consultas/zero erros/p95 de10ms na SQLite desktop, sem atribuir esse tempo à UI Android.
11. Abrir a [CI verificada](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46519655778): dois jobs aprovados,23 instrumentados no Android15/API35. Usar [qualidade.md](qualidade.md), o PDF de oito páginas e [rastreabilidade](rastreabilidade.md).
12. Declarar limites: backend/provedor IA ausente; coleta real com usuários pendente; scanner não concluído por falha NVD; sem autenticação real, TalkBack manual ou latência UI cronometrada.

Somente quando existir serviço real configurado: consentir no chat, conversar, revisar/corrigir proposta e confirmar registro. Hoje esse fluxo foi verificado com serviço controlado em teste E2E; não há demonstração de IA real disponível. Papéis da equipe: [equipe.md](equipe.md).
