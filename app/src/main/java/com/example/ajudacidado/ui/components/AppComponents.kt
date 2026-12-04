package com.example.ajudacidado.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.domain.model.Categoria
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.model.StatusDemanda
import com.example.ajudacidado.domain.model.Prioridade
import com.example.ajudacidado.ui.theme.CivicNeutralChip
import com.example.ajudacidado.ui.theme.StatusAnalysisBackground
import com.example.ajudacidado.ui.theme.StatusAnalysisText
import com.example.ajudacidado.ui.theme.StatusProgressBackground
import com.example.ajudacidado.ui.theme.StatusProgressText
import com.example.ajudacidado.ui.theme.StatusResolvedBackground
import com.example.ajudacidado.ui.theme.StatusResolvedText
import com.example.ajudacidado.ui.theme.VozDimens
import com.example.ajudacidado.ui.theme.VozShapes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Categoria.label() = when (this) {
    Categoria.INFRAESTRUTURA -> "Infraestrutura"
    Categoria.SAUDE -> "Saúde"
    Categoria.EDUCACAO -> "Educação"
    Categoria.SEGURANCA -> "Segurança"
    Categoria.MEIO_AMBIENTE -> "Meio ambiente"
    Categoria.MOBILIDADE -> "Mobilidade"
    Categoria.ILUMINACAO_PUBLICA -> "Iluminação"
    Categoria.SANEAMENTO -> "Saneamento"
    Categoria.OUTROS -> "Outros"
}

fun StatusDemanda.label() = when (this) {
    StatusDemanda.RECEBIDA -> "Recebida"
    StatusDemanda.EM_ANALISE -> "Em análise"
    StatusDemanda.EM_ANDAMENTO -> "Em andamento"
    StatusDemanda.CONCLUIDA -> "Resolvida"
    StatusDemanda.RECUSADA -> "Recusada"
    StatusDemanda.CANCELADA -> "Cancelada"
}

fun Prioridade.label() = when (this) {
    Prioridade.BAIXA -> "Baixa"
    Prioridade.MEDIA -> "Média"
    Prioridade.ALTA -> "Alta"
    Prioridade.CRITICA -> "Crítica"
}

private fun Demanda.dataLabel() = SimpleDateFormat("dd 'de' MMM 'de' yyyy", Locale("pt", "BR")).format(Date(dataCriacao))

@Composable fun BrandLogo(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Default.Campaign, null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
        Text("Voz\nCidadã", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, lineHeight = MaterialTheme.typography.titleLarge.lineHeight)
    }
}

@Composable fun AppTopBar(title: String? = null, onBack: (() -> Unit)? = null, onNotifications: (() -> Unit)? = null, showAvatar: Boolean = false, onProfile: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = VozDimens.pageHorizontal, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        if (onBack != null) Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = MaterialTheme.colorScheme.primary) }
            if (title != null) Text(title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        }
        else if (title == null) BrandLogo() else Text(title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        if (onNotifications != null || showAvatar) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onNotifications != null) Surface(shape = VozShapes.pill, color = MaterialTheme.colorScheme.surfaceVariant) { IconButton(onClick = onNotifications) { Icon(Icons.Default.NotificationsNone, "Notificações") } }
            if (showAvatar) Surface(modifier = Modifier.size(48.dp).then(if (onProfile != null) Modifier.clickable(role = Role.Button, onClickLabel = "Abrir perfil", onClick = onProfile) else Modifier), shape = VozShapes.pill, color = MaterialTheme.colorScheme.primaryContainer) { Icon(Icons.Default.PersonOutline, "Perfil", modifier = Modifier.padding(12.dp), tint = MaterialTheme.colorScheme.primary) }
        } else Box(Modifier.width(48.dp))
    }
}

@Composable fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) = Button(onClick, modifier.heightIn(min = 52.dp), enabled = enabled, shape = VozShapes.pill, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text(text, style = MaterialTheme.typography.labelLarge) }
@Composable fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) = Button(onClick, modifier.heightIn(min = 48.dp), shape = VozShapes.pill, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.primary)) { Text(text, style = MaterialTheme.typography.labelLarge) }

@Composable fun AppTextField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, singleLine: Boolean = true, minLines: Int = 1, leadingIcon: ImageVector? = null, password: Boolean = false, passwordVisible: Boolean = false, onPasswordVisibilityChange: (() -> Unit)? = null, isError: Boolean = false) {
    OutlinedTextField(value, onValueChange, modifier, label = { Text(label) }, singleLine = singleLine, minLines = minLines, isError = isError, leadingIcon = leadingIcon?.let { { Icon(it, null) } }, trailingIcon = if (password && onPasswordVisibilityChange != null) {{ IconButton(onClick = onPasswordVisibilityChange) { Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, if (passwordVisible) "Ocultar senha" else "Mostrar senha") } }} else null, visualTransformation = if (password && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None, shape = VozShapes.field, colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant))
}

@Composable fun StatusChip(status: StatusDemanda) {
    val (bg, fg) = when (status) { StatusDemanda.EM_ANALISE -> StatusAnalysisBackground to StatusAnalysisText; StatusDemanda.EM_ANDAMENTO -> StatusProgressBackground to StatusProgressText; StatusDemanda.CONCLUIDA -> StatusResolvedBackground to StatusResolvedText; else -> CivicNeutralChip to MaterialTheme.colorScheme.onSurfaceVariant }
    Surface(color = bg, shape = VozShapes.pill) { Text(status.label(), Modifier.padding(horizontal = 12.dp, vertical = 7.dp), style = MaterialTheme.typography.labelLarge, color = fg) }
}

@Composable fun CategoryChip(text: String, selected: Boolean, onClick: () -> Unit) = FilterChip(selected, onClick, label = { Text(text) }, shape = VozShapes.pill)

@Composable fun InfoCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) = Card(modifier, shape = VozShapes.card, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) { content() }

@Composable fun ActionCard(title: String, subtitle: String? = null, icon: ImageVector, emphasized: Boolean = false, onClick: () -> Unit, modifier: Modifier = Modifier) = Card(modifier.clickable(onClick = onClick), shape = VozShapes.card, colors = CardDefaults.cardColors(containerColor = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Icon(icon, null, tint = if (emphasized) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary); Text(title, style = MaterialTheme.typography.titleMedium, color = if (emphasized) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface); if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = if (emphasized) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant) } }

@Composable fun SectionHeader(title: String, action: String? = null, onAction: (() -> Unit)? = null, modifier: Modifier = Modifier) = Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(title, style = MaterialTheme.typography.titleLarge); if (action != null && onAction != null) Text(action, modifier = Modifier.clickable(onClick = onAction).padding(4.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge) }

@Composable fun DemandListItem(demanda: Demanda, onClick: () -> Unit, modifier: Modifier = Modifier) = InfoCard(modifier.fillMaxWidth().clickable(onClick = onClick)) { Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) { Surface(Modifier.size(46.dp), shape = VozShapes.icon, color = MaterialTheme.colorScheme.secondaryContainer) { Icon(Icons.Default.WarningAmber, null, Modifier.padding(11.dp), tint = MaterialTheme.colorScheme.primary) }; Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) { Text(demanda.titulo, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis); Text("${demanda.categoria.label()}  •  ${demanda.dataLabel()}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis) }; StatusChip(demanda.status) } }

@Composable fun EmptyState(title: String, message: String, action: String? = null, onAction: (() -> Unit)? = null, modifier: Modifier = Modifier) = InfoCard(modifier.fillMaxWidth()) { Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) { Icon(Icons.Default.Campaign, null, Modifier.size(42.dp), tint = MaterialTheme.colorScheme.primary); Text(title, style = MaterialTheme.typography.titleMedium); Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant); if (action != null && onAction != null) SecondaryButton(action, onAction) } }

@Composable fun AppBottomBar(selected: Int, onSelect: (Int) -> Unit) { val labels = listOf("Início", "Nova demanda", "Demandas", "Perfil"); val icons = listOf(Icons.Default.Home, Icons.Default.AddCircleOutline, Icons.Default.Checklist, Icons.Default.PersonOutline); NavigationBar(containerColor = MaterialTheme.colorScheme.background) { labels.forEachIndexed { index, label -> NavigationBarItem(selected = selected == index, onClick = { onSelect(index) }, icon = { Icon(icons[index], null) }, label = { Text(label) }, colors = androidx.compose.material3.NavigationBarItemDefaults.colors(selectedIconColor = MaterialTheme.colorScheme.primary, selectedTextColor = MaterialTheme.colorScheme.primary, indicatorColor = MaterialTheme.colorScheme.primaryContainer, unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant, unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant)) } } }

@Composable fun AppScaffold(selectedTab: Int? = null, onSelectTab: ((Int) -> Unit)? = null, content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit) = Scaffold(containerColor = MaterialTheme.colorScheme.background, bottomBar = { if (selectedTab != null && onSelectTab != null) AppBottomBar(selectedTab, onSelectTab) }, content = content)
