package com.example.ajudacidado.domain.model

data class UsuarioConta(val uid: String, val nome: String, val email: String, val emailVerificado: Boolean = false)
enum class ErroConta { CONFIGURACAO, CAMPOS, EMAIL, SENHA, CONFIRMACAO, CREDENCIAIS, EMAIL_EM_USO, CONEXAO, LIMITE, PERFIL_PENDENTE, SESSAO, SERVICO }
class FalhaConta(val codigo: ErroConta) : Exception(codigo.name)
fun ErroConta.mensagem() = when (this) {
    ErroConta.CONFIGURACAO -> "Firebase não configurado. Consulte a configuração do projeto; nenhum login foi realizado."
    ErroConta.CAMPOS -> "Preencha os campos obrigatórios."
    ErroConta.EMAIL -> "Informe um e-mail válido."
    ErroConta.SENHA -> "A senha deve ter pelo menos 6 caracteres e atender à política do projeto."
    ErroConta.CONFIRMACAO -> "A confirmação de senha não corresponde."
    ErroConta.CREDENCIAIS -> "E-mail ou senha inválidos."
    ErroConta.EMAIL_EM_USO -> "Não foi possível criar a conta: e-mail já cadastrado."
    ErroConta.CONEXAO -> "Sem conexão com o serviço. Verifique a rede e tente novamente."
    ErroConta.LIMITE -> "Limite temporário do serviço. Aguarde e tente novamente."
    ErroConta.PERFIL_PENDENTE -> "Conta criada, mas o nome não foi atualizado. Complete seu nome em Perfil."
    ErroConta.SESSAO -> "Entre novamente para continuar."
    ErroConta.SERVICO -> "Não foi possível concluir a operação. Tente novamente."
}
