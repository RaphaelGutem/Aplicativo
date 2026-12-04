# Auditoria visual — Voz Cidadã

Data da captura: 30/11/2026. Fonte visual: `docs/reference/Tela.png`.

## Evidência inspecionada

Foram capturados o APK instalado no emulador em `docs/design/audit-captures/`.
`01-login-before.png` mostra a tela de entrada real antes da reconstrução; a tentativa de avançar não foi aceita porque os campos obrigatórios estavam vazios. As capturas são evidência do estado executável, não mocks.

## Achados

1. **[P1] Home não corresponde à composição de referência.** A implementação conserva o cabeçalho textual, o cartão “Ações rápidas” e “Como funciona”. A referência usa marca, saudação, hero ilustrado, grade de ações e lista densa de solicitações.
2. **[P1] Componentes Material usados diretamente.** As telas usam `Card`, `Button`, `OutlinedTextField` e `TopAppBar` sem uma camada visual compartilhada. Isso mantém contornos, elevações e cores padrão em partes do fluxo.
3. **[P1] Navegação inferior incompleta.** Há apenas Início e Demandas, sem ação principal, Perfil ou indicador em pílula.
4. **[P1] Lista expõe enum interno.** Categoria, prioridade e status são renderizados com `name.replace`, o que revela valores técnicos e não permite chips semânticos consistentes.
5. **[P2] Cadastro e detalhe são formulários/listas técnicas.** Faltam agrupamento, hierarquia, feedback inline e os blocos de informação previstos pela referência.
6. **[P2] Login é funcional, porém ainda tem campos com contorno pesado e sem marca/ilustração integradas ao restante do produto.** Evidência: `audit-captures/01-login-before.png`.

## Acessibilidade visível

- A referência tem hierarquia por tamanho, contraste e chips de status; a implementação atual depende principalmente de cor primária e texto.
- Os rótulos técnicos e a ausência de ícones/contexto nos itens prejudicam a leitura rápida.
- Não é possível declarar conformidade de acessibilidade apenas pelas capturas; contraste e leitores de tela serão verificados no QA posterior.

## Limites

O fluxo exige login local: sem preencher os campos, a Home não é acessível. A auditoria não atribui a falha à navegação, pois o bloqueio é a validação existente. A reconstrução preservará a validação e fará as capturas pós-implementação com credenciais demonstrativas válidas.
