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
10. Mostrar Perfil e Sair, depois “Esqueci minha senha”: demonstrar validação e o aviso de que nenhum e-mail é enviado nem senha alterada.
11. Apresentar as evidências já registradas: 25 testes unitários, cinco instrumentados (três de UI), lint/build e CI. Distinguir a medição central de 94,68% da global de 11,32%, históricas e anteriores às novas telas.
12. Declarar as limitações: sem autenticação real, backend ou painel administrativo; elicitação preparada sem coleta e scanner de vulnerabilidades não executado. Usar [qualidade.md](qualidade.md) e o PDF consolidado como apoio.
