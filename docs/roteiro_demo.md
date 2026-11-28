# Roteiro de demonstração - Voz Cidadã

1. Abrir o app e explicar que o login é demonstrativo: valida apenas campos não vazios, não autentica usuário.
2. Tentar entrar em branco e mostrar as mensagens de validação.
3. Informar dados de demonstração e entrar na Home.
4. Abrir **Nova demanda** e apontar os campos obrigatórios, categoria e localização opcional.
5. Mostrar que o botão permanece desabilitado sem título e descrição.
6. Registrar uma demanda válida e mostrar o retorno para a lista.
7. Demonstrar busca, filtros de categoria/status e abertura dos detalhes.
8. Voltar à lista, encerrar e reabrir o app; acessar a lista novamente para demonstrar a persistência Room.
9. Explicar a arquitetura: Compose/UI → ViewModel → use case/Repository → Room/DAO.
10. Mostrar os testes e CI: unitários, lint, build e teste DAO instrumentado; declarar claramente que não há autenticação real, backend ou painel administrativo.
