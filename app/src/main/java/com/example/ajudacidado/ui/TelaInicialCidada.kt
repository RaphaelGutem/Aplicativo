package com.example.ajudacidado.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.R
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.ui.components.ActionCard
import com.example.ajudacidado.ui.components.AppTopBar
import com.example.ajudacidado.ui.components.DemandListItem
import com.example.ajudacidado.ui.components.EmptyState
import com.example.ajudacidado.ui.components.PrimaryButton
import com.example.ajudacidado.ui.components.SectionHeader
import com.example.ajudacidado.ui.theme.VozDimens
import com.example.ajudacidado.ui.theme.VozShapes

@Composable
fun TelaInicialCidada(
    onMinhasDemandas: () -> Unit,
    onCriarDemanda: () -> Unit,
    demandasRecentes: List<Demanda> = emptyList(),
    onAcompanhar: () -> Unit = {},
    onNotificacoes: () -> Unit = {},
    onPerfil: () -> Unit = {},
    nomeCidadao: String = "Yuri"
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                AppTopBar(onNotifications = onNotificacoes, showAvatar = true, onProfile = onPerfil)
                Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = VozDimens.pageHorizontal).height(1.dp), color = MaterialTheme.colorScheme.outlineVariant) {}
            }
        }
        item {
            Column(Modifier.padding(horizontal = VozDimens.pageHorizontal), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Olá, $nomeCidadao", style = MaterialTheme.typography.headlineLarge)
                Text("Bem-vindo ao Voz Cidadã", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Normal)
            }
        }
        item {
            Surface(
                modifier = Modifier.padding(horizontal = VozDimens.pageHorizontal).fillMaxWidth().height(244.dp),
                shape = VozShapes.hero,
                color = MaterialTheme.colorScheme.primary
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(
                        modifier = Modifier.weight(1f).padding(start = 22.dp, top = 22.dp, bottom = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Participe da\nsua cidade", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
                        Text("Registre demandas, sugira melhorias e ajude a construir uma cidade melhor.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary)
                        PrimaryButton("Registrar demanda  →", onCriarDemanda, Modifier.fillMaxWidth())
                    }
                    Image(
                        painter = painterResource(R.drawable.civic_hero_reference),
                        contentDescription = "Ilustração da cidade",
                        modifier = Modifier.width(158.dp).height(244.dp).clip(VozShapes.hero),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = VozDimens.pageHorizontal), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("O que você deseja fazer?", style = MaterialTheme.typography.titleLarge)
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    ActionCard("Nova\ndemanda", "Registre uma solicitação", Icons.Default.AddCircleOutline, true, onCriarDemanda, Modifier.weight(1f).fillMaxHeight().heightIn(min = 210.dp))
                    Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        ActionCard("Minhas\ndemandas", null, Icons.Default.Checklist, false, onMinhasDemandas, Modifier.fillMaxWidth().weight(1f))
                        ActionCard("Acompanhar", "Veja o andamento", Icons.Default.Timeline, false, onAcompanhar, Modifier.fillMaxWidth().weight(1f))
                    }
                }
            }
        }
        item { SectionHeader("Solicitações recentes", "Ver todas  ›", onMinhasDemandas, Modifier.padding(horizontal = VozDimens.pageHorizontal)) }
        if (demandasRecentes.isEmpty()) {
            item { EmptyState("Sua lista começa aqui", "Registre a primeira demanda para acompanhar sua cidade.", "Nova demanda", onCriarDemanda, Modifier.padding(horizontal = VozDimens.pageHorizontal)) }
        } else {
            items(demandasRecentes.take(3), key = { it.id }) { demanda ->
                DemandListItem(demanda, onMinhasDemandas, Modifier.padding(horizontal = VozDimens.pageHorizontal))
            }
        }
    }
}
