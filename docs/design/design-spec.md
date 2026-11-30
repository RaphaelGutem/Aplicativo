# Especificação visual — Voz Cidadã

## Fonte e medida

Referência: `docs/reference/Tela.png`, inspecionada localmente em 887 × 1774 px, com moldura de dispositivo. A área de conteúdo corresponde aproximadamente a 411 dp de largura; a conversão de trabalho é ~1,97 px/dp. Cores amostradas/confirmadas na referência: fundo `#FAF6EE`, verde principal `#0B5A2B`, superfície secundária `#EEF0DC`, análise `#FBE8B5/#A8650A`, andamento `#DCE9F8/#1F5FA8`, concluída `#DDEFD6/#2E7D32`.

## Tokens

- Fundo contínuo creme, inclusive atrás das barras do sistema; superfícies brancas/creme claro sem tom lilás Material.
- Padding horizontal 16–20 dp; seções separadas por 24 dp.
- Raio: hero 24 dp, cartões médios 20 dp, ícones 14 dp, campos 16 dp, botões/chips 999 dp.
- Títulos em peso bold quase preto; metadados em cinza; ícones de contorno verde.
- A barra inferior tem quatro destinos: Início, Nova demanda, Demandas e Perfil; destino ativo usa indicador verde-claro em pílula.

## Estrutura por tela

### Home

Marca à esquerda, sino e avatar à direita, divisor fino, saudação “Olá, Yuri”, hero verde com CTA e ilustração cívica. Abaixo: grade assimétrica com Nova demanda em destaque, Minhas demandas e Acompanhar; depois solicitações recentes reais e chips de status. Nenhum dado fictício será introduzido.

### Login

Marca e arte cívica no topo, campos arredondados com ícones, botão pílula e links de recuperação/cadastro. Mantém validação local atual.

### Demandas e detalhe

Busca suave e filtros em pílulas; itens com ícone por categoria, título, metadados amigáveis e `StatusChip`. O detalhe destaca título/status e agrupa dados reais em `InfoCard`.

### Cadastro, acompanhar, perfil e notificações

Cadastro usa grupos de campos, chips de categoria/prioridade e erro inline. Acompanhar deriva contagens dos dados reais. Perfil e notificações não simulam backend: as ações indisponíveis são desabilitadas e marcadas “Em breve”; Sair retorna ao login.

## Ativos

Logo, ícones e ilustração devem ser vetoriais/Compose quando forem semanticamente ícones. A ilustração cívica poderá usar um recorte da referência somente se uma versão vetorial não atingir fidelidade suficiente; a decisão será registrada no QA.
