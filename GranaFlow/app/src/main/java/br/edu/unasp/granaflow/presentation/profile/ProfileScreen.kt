package br.edu.unasp.granaflow.presentation.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.unasp.granaflow.domain.Achievement
import br.edu.unasp.granaflow.domain.AchievementKind
import br.edu.unasp.granaflow.presentation.AppViewModelProvider
import br.edu.unasp.granaflow.presentation.components.AgendaSheet
import br.edu.unasp.granaflow.presentation.components.Avatar
import br.edu.unasp.granaflow.presentation.components.ConfirmDialog
import br.edu.unasp.granaflow.presentation.components.GranaCard
import br.edu.unasp.granaflow.presentation.components.GranaTextField
import br.edu.unasp.granaflow.presentation.components.HeaderIconButton
import br.edu.unasp.granaflow.presentation.components.IconTile
import br.edu.unasp.granaflow.presentation.components.ScreenHeader
import br.edu.unasp.granaflow.ui.theme.Dimens
import br.edu.unasp.granaflow.ui.theme.GranaTheme

private enum class ProfileDialog { NONE, NAME, PASSWORD, ACHIEVEMENTS, HELP, ABOUT, LOGOUT }

@Composable
fun ProfileScreen(vm: ProfileViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by vm.state.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val c = GranaTheme.colors
    val snackbar = remember { SnackbarHostState() }
    var dialog by remember { mutableStateOf(ProfileDialog.NONE) }
    var showAgenda by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(vm::savePhoto)
    }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let(vm::exportCsv)
    }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    val user = state.user
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            ScreenHeader("Sua conta", "Perfil") {
                HeaderIconButton(Icons.Outlined.Notifications, "Previstas", { showAgenda = true }, badge = state.planned.size)
            }
            Spacer(Modifier.height(20.dp))
            GranaCard(Modifier.padding(horizontal = Dimens.screenPadding)) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box {
                        Avatar(
                            user?.photoPath,
                            user?.name.orEmpty(),
                            96.dp,
                            RoundedCornerShape(30.dp),
                            Modifier.border(4.dp, c.mintSoft, RoundedCornerShape(30.dp))
                        )
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(c.primary)
                                .clickable {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Add, "Alterar foto", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        user?.name.orEmpty(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = c.ink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { dialog = ProfileDialog.NAME }
                            .padding(horizontal = 6.dp)
                    )
                    Text(user?.email.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = c.muted)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "FLUXO NÍVEL ${state.level.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.mintSoft)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                    Spacer(Modifier.height(18.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        Stat(state.daysOfFlow.toString(), "dias de fluxo", Modifier.weight(1f))
                        Box(Modifier.width(1.dp).fillMaxHeight().background(c.line))
                        Stat(state.goalsCompleted.toString().padStart(2, '0'), "metas concluídas", Modifier.weight(1f))
                        Box(Modifier.width(1.dp).fillMaxHeight().background(c.line))
                        Stat(state.achievements.count { it.unlocked }.toString().padStart(2, '0'), "conquistas", Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            GranaCard(Modifier.padding(horizontal = Dimens.screenPadding)) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Column(Modifier.weight(1f)) {
                            Text("PROGRESSO", style = MaterialTheme.typography.labelSmall, color = c.muted)
                            Text("Conquistas recentes", style = MaterialTheme.typography.headlineMedium, fontSize = 20.sp, color = c.ink)
                        }
                        Text(
                            "Ver todas",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.ink,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { dialog = ProfileDialog.ACHIEVEMENTS }
                                .padding(6.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    val unlocked = state.achievements.filter { it.unlocked }.take(3)
                    val tiles: List<Achievement?> = unlocked + listOf<Achievement?>(null)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        tiles.forEach { achievement ->
                            AchievementTile(achievement, Modifier.weight(1f)) { dialog = ProfileDialog.ACHIEVEMENTS }
                        }
                        repeat(4 - tiles.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            GranaCard(Modifier.padding(horizontal = Dimens.screenPadding)) {
                Column(Modifier.padding(vertical = 12.dp)) {
                    Text(
                        "Configurações",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Normal,
                        color = c.ink,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                    SettingRow(Icons.Outlined.LightMode, "Aparência", if (state.darkTheme) "Tema escuro" else "Tema claro", onClick = { vm.setDarkTheme(!state.darkTheme) }) {
                        Switch(
                            checked = state.darkTheme,
                            onCheckedChange = vm::setDarkTheme,
                            colors = SwitchDefaults.colors(checkedTrackColor = c.primary)
                        )
                    }
                    SettingRow(Icons.Outlined.Lock, "Segurança", "Senha e autenticação", onClick = { dialog = ProfileDialog.PASSWORD })
                    SettingRow(Icons.Outlined.Download, "Exportar dados", "Baixe seu histórico financeiro", onClick = { exporter.launch("granaflow_historico.csv") })
                    SettingRow(Icons.AutoMirrored.Outlined.HelpOutline, "Central de ajuda", "Dúvidas e atendimento", onClick = { dialog = ProfileDialog.HELP })
                    SettingRow(Icons.Outlined.Info, "Sobre o GranaFlow", "Versão 1.0.0", onClick = { dialog = ProfileDialog.ABOUT }, divider = false)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "Sair da conta",
                color = c.expense,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = Dimens.screenPadding)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(c.expenseSoft)
                    .clickable { dialog = ProfileDialog.LOGOUT }
                    .padding(vertical = 18.dp)
            )
            Spacer(Modifier.height(18.dp))
            Text(
                "Feito para ajudar você a crescer.",
                style = MaterialTheme.typography.bodySmall,
                color = c.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }

    when (dialog) {
        ProfileDialog.NAME -> NameDialog(user?.name.orEmpty(), { dialog = ProfileDialog.NONE }) {
            vm.updateName(it)
            dialog = ProfileDialog.NONE
        }
        ProfileDialog.PASSWORD -> PasswordDialog({ dialog = ProfileDialog.NONE }) { current, new ->
            vm.changePassword(current, new) { dialog = ProfileDialog.NONE }
        }
        ProfileDialog.ACHIEVEMENTS -> InfoDialog("Conquistas", { dialog = ProfileDialog.NONE }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.achievements.forEach { a ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(
                            achievementIcon(a.kind),
                            if (a.unlocked) c.primary else c.muted,
                            if (a.unlocked) c.mintSoft else c.field,
                            size = 40.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(a.title, style = MaterialTheme.typography.titleSmall, color = c.ink)
                            Text(a.description, style = MaterialTheme.typography.bodySmall, color = c.muted)
                        }
                        Text(if (a.unlocked) "✓" else "", color = c.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        ProfileDialog.HELP -> InfoDialog("Central de ajuda", { dialog = ProfileDialog.NONE }) {
            Text(
                "• Toque em + na tela Fluxo para registrar receitas e despesas.\n\n" +
                    "• Marque \"Movimentação prevista\" para contas futuras. Elas aparecem em Próximo no fluxo e não entram no saldo até serem confirmadas.\n\n" +
                    "• Em Movimentos, toque em um item para editar ou excluir.\n\n" +
                    "• Em Metas, crie missões e toque nelas para guardar dinheiro. Cada R$ 10 guardados vale 1 XP.\n\n" +
                    "• A taxa Selic é consultada no Banco Central e precisa de internet.",
                color = c.muted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        ProfileDialog.ABOUT -> InfoDialog("Sobre o GranaFlow", { dialog = ProfileDialog.NONE }) {
            Text(
                "GranaFlow 1.0.0\nSeu dinheiro em movimento, com clareza.\n\n" +
                    "Seus dados ficam salvos apenas neste aparelho. A taxa Selic vem da API de dados abertos do Banco Central do Brasil.",
                color = c.muted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        ProfileDialog.LOGOUT -> ConfirmDialog(
            title = "Sair da conta?",
            message = "Seus dados continuam salvos neste aparelho para quando você voltar.",
            confirmText = "Sair",
            onConfirm = { dialog = ProfileDialog.NONE; vm.logout() },
            onDismiss = { dialog = ProfileDialog.NONE }
        )
        ProfileDialog.NONE -> Unit
    }

    if (showAgenda) {
        AgendaSheet(state.planned, vm::confirm, vm::deleteTransaction) { showAgenda = false }
    }
}

private fun achievementIcon(kind: AchievementKind?): ImageVector = when (kind) {
    AchievementKind.RESERVA -> Icons.Outlined.Shield
    AchievementKind.FOCO -> Icons.Outlined.TrackChanges
    AchievementKind.SEQUENCIA -> Icons.Outlined.AutoAwesome
    AchievementKind.PRIMEIRO_PASSO -> Icons.Outlined.Star
    AchievementKind.MISSAO_CUMPRIDA -> Icons.Outlined.EmojiEvents
    null -> Icons.Outlined.Lock
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    val c = GranaTheme.colors
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = c.ink)
        Text(label, fontSize = 10.sp, color = c.muted, textAlign = TextAlign.Center)
    }
}

@Composable
private fun AchievementTile(achievement: Achievement?, modifier: Modifier, onClick: () -> Unit) {
    val c = GranaTheme.colors
    val locked = achievement == null
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(c.mintSoft.copy(alpha = if (locked) 0.5f else 1f))
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(achievementIcon(achievement?.kind), null, tint = if (locked) c.muted else c.primary, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(10.dp))
        Text(achievement?.title ?: "Em breve", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (locked) c.muted else c.ink, maxLines = 1)
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    divider: Boolean = true,
    trailing: (@Composable () -> Unit)? = null
) {
    val c = GranaTheme.colors
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTile(icon, c.ink, c.field, size = 40.dp, shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = c.ink)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.muted)
            }
            if (trailing != null) trailing() else Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = c.ink)
        }
        if (divider) {
            Box(
                Modifier
                    .padding(start = 74.dp, end = 20.dp)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(c.line)
            )
        }
    }
}

@Composable
private fun InfoDialog(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val c = GranaTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        title = { Text(title, color = c.ink) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) { content() } },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar", color = c.primary, fontWeight = FontWeight.Bold) } }
    )
}

@Composable
private fun NameDialog(current: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    val c = GranaTheme.colors
    var name by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        title = { Text("Editar nome", color = c.ink) },
        text = { GranaTextField(name, { name = it }, "Nome") },
        confirmButton = { TextButton(onClick = { onSave(name) }) { Text("Salvar", color = c.primary, fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = c.ink) } }
    )
}

@Composable
private fun PasswordDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    val c = GranaTheme.colors
    var current by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        title = { Text("Alterar senha", color = c.ink) },
        text = {
            Column {
                GranaTextField(current, { current = it }, "Senha atual", isPassword = true)
                Spacer(Modifier.height(12.dp))
                GranaTextField(new, { new = it }, "Nova senha", isPassword = true)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(current, new) }) { Text("Salvar", color = c.primary, fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = c.ink) } }
    )
}
