package com.example.ajudacidado.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.domain.model.UsuarioConta
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.data.local.entity.*
import com.example.ajudacidado.data.remote.DocumentoDemanda
import com.example.ajudacidado.ui.components.*
import com.example.ajudacidado.ui.theme.VozDimens

@Composable fun MensagemConta(estado: EstadoOperacaoConta) {
    estado.mensagem?.let { Text(it, Modifier.fillMaxWidth().padding(horizontal = VozDimens.pageHorizontal, vertical = 8.dp)
        .semantics { liveRegion = LiveRegionMode.Polite },
        color = if (estado.erro) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
    if (estado.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
}
@Composable fun TelaCriarConta(vm: ContaViewModel, estado: EstadoOperacaoConta, voltar: () -> Unit) {
    var nome by remember { mutableStateOf("") }; var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }; var confirmacao by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Cadastro de cidadão", onBack = { if (!estado.ocupado) voltar() })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(VozDimens.pageHorizontal),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Seu perfil na cidade", style = MaterialTheme.typography.headlineMedium)
            Text("Crie sua conta para acessar suas demandas em outros dispositivos.")
            AppTextField(nome, { nome = it }, "Nome", Modifier.fillMaxWidth(), leadingIcon = Icons.Default.PersonOutline)
            AppTextField(email, { email = it }, "E-mail", Modifier.fillMaxWidth(), leadingIcon = Icons.Default.Email)
            AppTextField(senha, { senha = it }, "Senha", Modifier.fillMaxWidth(), password = true)
            AppTextField(confirmacao, { confirmacao = it }, "Confirmar senha", Modifier.fillMaxWidth(), password = true)
            Text("Use pelo menos 6 caracteres. A política do projeto Firebase também é verificada.")
            PrimaryButton(if (estado.ocupado) "Criando conta…" else "Criar conta",
                { vm.cadastrar(nome, email, senha, confirmacao) }, Modifier.fillMaxWidth(),
                enabled = vm.configurado && !estado.ocupado)
            MensagemConta(estado)
        }
    }
}
@Composable fun TelaRecuperarConta(vm: ContaViewModel, estado: EstadoOperacaoConta, voltar: () -> Unit) {
    var email by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Redefinir senha", onBack = { if (!estado.ocupado) voltar() })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(VozDimens.pageHorizontal),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Recupere o acesso", style = MaterialTheme.typography.headlineMedium)
            Text("Informe o e-mail da conta. Se houver uma conta correspondente, o Firebase enviará as instruções.")
            AppTextField(email, { email = it }, "E-mail", Modifier.fillMaxWidth(), leadingIcon = Icons.Default.Email)
            PrimaryButton("Solicitar redefinição", { vm.redefinir(email) }, Modifier.fillMaxWidth(),
                enabled = vm.configurado && !estado.ocupado)
            MensagemConta(estado)
        }
    }
}
@Composable fun TelaPerfilConta(usuario: UsuarioConta, vm: ContaViewModel, estado: EstadoOperacaoConta,
    pendencias: List<PendenciaSyncEntity>, legadas: List<DemandaEntity>, demandas: List<Demanda>, sincronizar: () -> Unit,
    migrar: (List<String>) -> Unit, resolver: (String, Boolean) -> Unit) {
    var nome by remember(usuario.nome) { mutableStateOf(usuario.nome) }
    var sincronizacaoSolicitada by remember { mutableStateOf(false) }
    var importar by remember { mutableStateOf<List<String>?>(null) }
    var candidatas by remember { mutableStateOf<List<DemandaEntity>>(emptyList()) }
    var resolucao by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    if (importar != null) AlertDialog(onDismissRequest = { importar = null }, title = { Text("Associar demandas antigas?") },
        text = { Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
            Text("Selecione somente relatos que são seus. Serão vinculados a "+usuario.email+" e enviados ao Firestore. Demandas de outras contas não serão transferidas.")
            candidatas.forEach { d ->
                Row(Modifier.fillMaxWidth().toggleable(value = d.id in importar!!, role = Role.Checkbox,
                    onValueChange = { selecionado -> importar = if (selecionado) importar!! + d.id else importar!! - d.id })) {
                    Checkbox(d.id in importar!!, null); Text(d.titulo, Modifier.padding(vertical = 12.dp))
                }
            }
        } },
        confirmButton = { TextButton(enabled = !importar.isNullOrEmpty(), onClick = { migrar(importar!!); importar = null }) { Text("Confirmar associação") } },
        dismissButton = { TextButton(onClick = { importar = null }) { Text("Agora não") } })
    if (resolucao != null) AlertDialog(onDismissRequest = { resolucao = null }, title = { Text("Resolver conflito?") },
        text = { Text(if (resolucao!!.second) "Sua alteração será reenviada contra a versão remota revisada. Exclusão remota ou mudança para estado terminal podem exigir uma cópia com novo ID, preservando o histórico remoto."
            else "A versão da nuvem será aplicada. A alteração local deste registro será descartada, inclusive uma exclusão local pendente.") },
        confirmButton = { TextButton(onClick = { resolver(resolucao!!.first, resolucao!!.second); resolucao = null }) { Text("Confirmar resolução") } },
        dismissButton = { TextButton(onClick = { resolucao = null }) { Text("Voltar") } })
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Perfil")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(VozDimens.pageHorizontal),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(usuario.nome.ifBlank { "Complete seu perfil" }, style = MaterialTheme.typography.headlineMedium)
            Text(usuario.email)
            InfoCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Conta autenticada", style = MaterialTheme.typography.titleMedium)
                Text(if (usuario.emailVerificado) "E-mail verificado." else "E-mail ainda não verificado.")
                Text("Seus dados locais são separados por conta. Sair não apaga demandas.")
            } }
            AppTextField(nome, { nome = it }, "Nome", Modifier.fillMaxWidth(), leadingIcon = Icons.Default.PersonOutline)
            PrimaryButton("Salvar nome", { vm.atualizarNome(nome) }, Modifier.fillMaxWidth(), enabled = !estado.ocupado)
            MensagemConta(estado)
            Text("Sincronização", style = MaterialTheme.typography.titleLarge)
            StatusSincronizacao(usuario.uid)
            Text("${pendencias.size} envios pendentes · ${pendencias.count { it.falha }} com falha · ${pendencias.count { it.conflitoJson != null }} conflitos")
            Text("As alterações ficam no dispositivo e aguardam conexão. A consulta da nuvem ocorre em segundo plano; zero pendências não comprova uma consulta recente.")
            SecondaryButton("Sincronizar agora", { sincronizar(); sincronizacaoSolicitada = true }, Modifier.fillMaxWidth())
            if (sincronizacaoSolicitada) Text("Sincronização solicitada. Os envios aguardam conexão; acompanhe as pendências acima.",
                Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            if (legadas.isNotEmpty()) InfoCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${legadas.size} demandas antigas sem conta")
                Text("Nenhuma foi atribuída automaticamente.")
                SecondaryButton("Associar demandas antigas", { candidatas = legadas.toList(); importar = emptyList() }, Modifier.fillMaxWidth())
            } }
            pendencias.filter { it.conflitoJson != null }.forEach { p ->
                val remoto = remember(p.conflitoJson) { DocumentoDemanda.deJson(p.conflitoJson!!) }
                val local = demandas.firstOrNull { it.id == p.id }
                InfoCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Conflito: ${remoto.demanda?.titulo ?: "Exclusão na nuvem"}", style = MaterialTheme.typography.titleMedium)
                    Text(remoto.demanda?.descricao ?: "O relato remoto foi excluído.")
                    local?.let { Text("Sua versão: "+it.titulo+"\n"+it.descricao) }
                    Text("Alteração local: ${if (p.excluir) "exclusão" else "registro/atualização"}. Nenhuma versão foi sobrescrita automaticamente.")
                    SecondaryButton("Manter alteração local", { resolucao = p.id to true }, Modifier.fillMaxWidth())
                    SecondaryButton("Usar versão da nuvem", { resolucao = p.id to false }, Modifier.fillMaxWidth())
                } }
            }
            PrimaryButton("Sair", vm::sair, Modifier.fillMaxWidth(), enabled = !estado.ocupado)
        }
    }
}
