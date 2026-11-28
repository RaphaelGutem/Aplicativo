# language: pt
Funcionalidade: Gestão de demandas
  Como cidadão
  Quero registrar e consultar demandas
  Para acompanhar problemas da comunidade no aplicativo

  Cenário: Registrar demanda válida
    Dado que estou na tela de nova demanda
    Quando informo um título e uma descrição válidos
    E seleciono uma categoria
    E confirmo o registro
    Então a demanda deve ser persistida com status "RECEBIDA"
    E devo ser direcionado à lista de demandas

  Cenário: Impedir registro sem título
    Dado que estou na tela de nova demanda
    Quando não informo o título
    Então a ação de registrar deve permanecer indisponível

  Cenário: Impedir registro com descrição em branco
    Dado que estou na tela de nova demanda
    Quando informo uma descrição composta apenas por espaços
    Então a demanda não deve ser persistida

  Cenário: Buscar demanda pelo título
    Dado que existem demandas registradas
    Quando busco por parte do título de uma demanda
    Então devo visualizar somente demandas com título correspondente

  Cenário: Filtrar demanda por categoria e status
    Dado que existem demandas de categorias e status diferentes
    Quando seleciono uma categoria e um status
    Então devo visualizar somente demandas que atendem aos dois filtros

  Cenário: Consultar detalhes
    Dado que visualizo uma demanda na lista
    Quando seleciono a demanda
    Então devo visualizar título, descrição, categoria, prioridade, status e localização
