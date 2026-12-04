# language: pt
@US06
Funcionalidade: Coleta conversacional com revisão
  Como cidadão
  Quero revisar um relato organizado pelo assistente
  Para confirmar pessoalmente os dados antes da gravação

  Cenário: Backend ainda não configurado
    Dado que não existe endpoint de IA configurado
    Quando abro Nova demanda
    Então devo receber a informação de que o cadastro é manual
    E nenhum relato deve ser enviado a uma IA

  Cenário: Proposta não autoriza persistência
    Dado que um serviço de coleta configurado retorna uma proposta
    Quando escolho revisar e corrijo o título
    Então a demanda ainda não deve existir no banco
    Quando confirmo Registrar demanda
    Então somente os dados revisados devem ser persistidos

  Cenário: Falha do serviço preserva o relato
    Dado que o serviço configurado está indisponível
    Quando tento enviar uma mensagem
    Então meu texto deve ser preservado
    E devo poder continuar pelo formulário manual
