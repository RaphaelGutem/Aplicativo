# language: pt
Funcionalidade: Gestão de demandas
  Como cidadão
  Quero registrar e consultar demandas
  Para acompanhar problemas da comunidade no aplicativo

  @US01 @RF02
  Cenário: Registrar demanda válida
    Dado que estou na tela de nova demanda
    Quando informo um título e uma descrição válidos
    E seleciono uma categoria
    E confirmo o registro
    Então a demanda deve ser persistida com status "RECEBIDA"
    E devo ser direcionado à lista de demandas

  @US01 @RF03
  Cenário: Impedir registro sem título
    Dado que estou na tela de nova demanda
    Quando não informo o título
    Então a ação de registrar deve permanecer indisponível

  @US01 @RF03
  Cenário: Impedir registro com descrição em branco
    Dado que estou na tela de nova demanda
    Quando informo uma descrição composta apenas por espaços
    Então a demanda não deve ser persistida

  @US02 @RF06
  Cenário: Buscar demanda pelo título
    Dado que existem demandas registradas
    Quando busco por parte do título de uma demanda
    Então devo visualizar somente demandas com título correspondente

  @US02 @RF07
  Cenário: Filtrar demanda por categoria e status
    Dado que existem demandas de categorias e status diferentes
    Quando seleciono uma categoria e um status
    Então devo visualizar somente demandas que atendem aos dois filtros

  @US02 @RF08
  Cenário: Consultar detalhes
    Dado que visualizo uma demanda na lista
    Quando seleciono a demanda
    Então devo visualizar título, descrição, categoria, prioridade, status e localização

  @US03 @RF10
  Cenário: Cadastrar perfil local e preservar após reabrir
    Dado que não há perfil salvo nesta instalação
    Quando informo nome e e-mail válidos e confirmo o cadastro local
    E encerro e reabro o banco
    Então nome e e-mail devem permanecer disponíveis
    E o cadastro não deve representar autenticação real

  @US04 @RF09
  Cenário: Cancelamento exige confirmação
    Dado que existe uma demanda Recebida
    Quando abro o diálogo e escolho manter a demanda
    Então o estado deve continuar Recebida
    Quando confirmo o cancelamento
    Então o estado e a data de cancelamento devem ser persistidos

  @US05 @RF15
  Esquema do Cenário: Retenção de estados elegíveis
    Dado que uma demanda está no estado "<estado>" com tempo verificável de "<idade>" milissegundos
    Quando a limpeza persistente é executada
    Então o registro deve ser "<resultado>"
    Exemplos:
      | estado    | idade    | resultado |
      | CANCELADA | 86399999 | mantido   |
      | CANCELADA | 86400000 | excluído  |
      | CANCELADA | 86400001 | excluído  |
      | RECUSADA  | 86399999 | mantido   |
      | RECUSADA  | 86400000 | excluído  |
      | RECUSADA  | 86400001 | excluído  |
      | CONCLUIDA | 86400001 | mantido   |
