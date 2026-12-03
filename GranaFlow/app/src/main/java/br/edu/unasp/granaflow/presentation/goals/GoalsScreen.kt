package br.edu.unasp.granaflow.presentation.goals

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.unasp.granaflow.core.Money
import br.edu.unasp.granaflow.data.local.GoalEntity
import br.edu.unasp.granaflow.data.repository.SelicRate
import br.edu.unasp.granaflow.domain.FinanceCalculator
import br.edu.unasp.granaflow.presentation.AppViewModelProvider
import br.edu.unasp.granaflow.presentation.components.AgendaSheet
import br.edu.unasp.granaflow.presentation.components.ConfirmDialog
import br.edu.unasp.granaflow.presentation.components.EmptyState
import br.edu.unasp.granaflow.presentation.components.GoalIcon
import br.edu.unasp.granaflow.presentation.components.GranaCard
import br.edu.unasp.granaflow.presentation.components.GranaTextField
import br.edu.unasp.granaflow.presentation.components.HeaderIconButton
import br.edu.unasp.granaflow.presentation.components.IconTile
import br.edu.unasp.granaflow.presentation.components.PrimaryButton
import br.edu.unasp.granaflow.presentation.components.ScreenHeader
import br.edu.unasp.granaflow.ui.theme.Dimens
import br.edu.unasp.granaflow.ui.theme.GranaTheme
import br.edu.unasp.granaflow.ui.theme.Green500
import br.edu.unasp.granaflow.ui.theme.Green900
import br.edu.unasp.granaflow.ui.theme.Mint
import java.math.BigDecimal
import java.text.NumberFormat
import kotlin.math.cos
import kotlin.math.sin

private fun percent(value: BigDecimal): String {
    val format = NumberFormat.getNumberInstance(Money.locale)
    format.minimumFractionDigits = 2
    format.maximumFractionDigits = 2
    return format.format(value) + "%"
}

@Composable
fun GoalsScreen(vm: GoalsViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by vm.state.collectAsStateWithLifecycle()
    val selic by vm.selic.collectAsStateWithLifecycle()
    val c = GranaTheme.colors
    var showNew by rememberSaveable { mutableStateOf(false) }
    var showAgenda by rememberSaveable { mutableStateOf(false) }
    var selectedId by rememberSaveable { mutableLongStateOf(-1L) }
    val selected = state.goals.firstOrNull { it.id == selectedId }
    val rate = (selic as? SelicUiState.Success)?.rate

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            ScreenHeader("Cada passo desbloqueia seu futuro", "Suas missões") {
                HeaderIconButton(Icons.Outlined.Notifications, "Previstas", { showAgenda = true }, badge = state.planned.size)
            }
        }
        item { LevelCard(state) }
        item { SelicCard(selic, state.totalSaved, onRetry = { vm.loadSelic(true) }) }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.screenPadding)
                    .padding(top = 24.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(Modifier.weight(1f)) {
                    Text("${state.activeCount} ${if (state.activeCount == 1) "ATIVA" else "ATIVAS"}", style = MaterialTheme.typography.labelSmall, color = c.muted)
                    Text("Mapa de conquistas", style = MaterialTheme.typography.headlineMedium, color = c.ink)
                }
                Row(
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.mintSoft)
                        .clickable { showNew = true }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Add, null, tint = c.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Nova missão", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.primary)
                }
            }
        }
        if (state.goals.isEmpty()) {
            item { EmptyState("Nenhuma missão ainda", "Crie sua primeira missão e acompanhe cada real guardado.") }
        }
        itemsIndexed(state.goals, key = { _, g -> g.id }) { index, goal ->
            MissionRow(index + 1, goal, isLast = index == state.goals.lastIndex) { selectedId = goal.id }
        }
    }

    if (showNew) {
        GoalSheet(null, null, onDismiss = { showNew = false }, onSave = { t, i, v -> vm.saveGoal(null, t, i, v); showNew = false })
    }
    if (selected != null) {
        GoalSheet(
            goal = selected,
            rate = rate,
            onDismiss = { selectedId = -1L },
            onSave = { t, i, v -> vm.saveGoal(selected, t, i, v); selectedId = -1L },
            onContribute = { vm.contribute(selected, it); selectedId = -1L },
            onDelete = { vm.delete(selected); selectedId = -1L }
        )
    }
    if (showAgenda) {
        AgendaSheet(state.planned, vm::confirm, vm::deleteTransaction) { showAgenda = false }
    }
}

@Composable
private fun SelicCard(selic: SelicUiState, totalSaved: Long, onRetry: () -> Unit) {
    val c = GranaTheme.colors
    GranaCard(
        Modifier
            .padding(horizontal = Dimens.screenPadding)
            .padding(top = 14.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            when (selic) {
                SelicUiState.Loading -> {
                    CircularProgressIndicator(color = c.primary, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(14.dp))
                    Text("Consultando a Selic no Banco Central...", style = MaterialTheme.typography.bodyMedium, color = c.muted)
                }
                is SelicUiState.Error -> {
                    IconTile(Icons.Outlined.CloudOff, c.expense, c.expenseSoft, size = 40.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Selic indisponível", style = MaterialTheme.typography.titleSmall, color = c.ink)
                        Text(selic.message, style = MaterialTheme.typography.bodySmall, color = c.muted)
                    }
                    TextButton(onClick = onRetry) {
                        Text("Tentar de novo", color = c.primary, fontWeight = FontWeight.Bold)
                    }
                }
                is SelicUiState.Success -> {
                    IconTile(Icons.AutoMirrored.Outlined.ShowChart, c.primary, c.mintSoft, size = 40.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Selic hoje: ${percent(selic.rate.annualPercent)} ao ano", style = MaterialTheme.typography.titleSmall, color = c.ink)
                        val yearly = FinanceCalculator.yieldAfterYear(totalSaved, selic.rate.annualPercent)
                        Text(
                            if (yearly > 0) "Seu guardado renderia cerca de ${Money.format(yearly)} em 12 meses (estimativa bruta)"
                            else "Guarde em uma missão para ver quanto ela poderia render",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.muted
                        )
                        Text("Fonte: Banco Central do Brasil · ${selic.rate.date}", fontSize = 9.sp, color = c.muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelCard(state: GoalsUiState) {
    Row(
        Modifier
            .padding(horizontal = Dimens.screenPadding)
            .padding(top = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Green900, Color(0xFF0F3320))))
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Hexagon(state.level)
        Spacer(Modifier.width(18.dp))
        Column(Modifier.weight(1f)) {
            Text("Progresso geral", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
            Spacer(Modifier.height(4.dp))
            Text("${Money.formatShort(state.totalSaved)} guardados", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(state.levelProgress.coerceIn(0.02f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Mint)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("+${state.xpToNext} XP para o próximo nível", fontSize = 10.sp, color = Mint, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Hexagon(level: Int) {
    Box(Modifier.size(width = 74.dp, height = 82.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.height / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val path = Path()
            for (i in 0 until 6) {
                val angle = Math.toRadians((60.0 * i) - 90.0)
                val point = Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat())
                if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
            }
            path.close()
            drawPath(path, Brush.verticalGradient(listOf(Mint, Green500)))
            drawPath(path, Color.White.copy(alpha = 0.5f), style = Stroke(2.dp.toPx()))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.TrackChanges, null, tint = Green900, modifier = Modifier.size(18.dp))
            Text("NÍVEL", fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Green900)
            Text(level.toString().padStart(2, '0'), fontSize = 20.sp, fontWeight = FontWeight.Black, color = Green900, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun MissionRow(number: Int, goal: GoalEntity, isLast: Boolean, onClick: () -> Unit) {
    val c = GranaTheme.colors
    val progress = FinanceCalculator.progress(goal.savedCents, goal.targetCents)
    val remaining = FinanceCalculator.remaining(goal.savedCents, goal.targetCents)
    val visual = GoalIcon.from(goal.icon)
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(start = 12.dp, end = Dimens.screenPadding)
    ) {
        Box(Modifier.width(20.dp).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            val lineColor = c.mint
            Canvas(Modifier.fillMaxSize()) {
                drawLine(
                    lineColor,
                    Offset(size.width / 2, 0f),
                    Offset(size.width / 2, if (isLast) size.height * 0.85f else size.height),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )
                drawCircle(lineColor, radius = 5.dp.toPx(), center = Offset(size.width / 2, size.height * 0.35f))
                drawCircle(Color.White, radius = 2.dp.toPx(), center = Offset(size.width / 2, size.height * 0.35f))
            }
        }
        Spacer(Modifier.width(8.dp))
        GranaCard(
            Modifier
                .weight(1f)
                .padding(vertical = 8.dp)
        ) {
            Column(
                Modifier
                    .clickable(onClick = onClick)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconTile(visual.icon, visual.tint, visual.background, size = 52.dp, shape = RoundedCornerShape(16.dp))
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Green900),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(number.toString(), fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("MISSÃO ${number.toString().padStart(2, '0')}", style = MaterialTheme.typography.labelSmall, color = c.muted)
                        Text(goal.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Normal, color = c.ink, maxLines = 1)
                    }
                    Text("$progress%", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.ink, modifier = Modifier.align(Alignment.Top))
                }
                Spacer(Modifier.height(12.dp))
                SegmentedBar(progress)
                Spacer(Modifier.height(8.dp))
                Row {
                    Text("${Money.formatShort(goal.savedCents)} conquistados", fontSize = 10.sp, color = c.muted, modifier = Modifier.weight(1f))
                    Text(Money.formatShort(goal.targetCents), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = c.ink)
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AutoAwesome, null, tint = c.primary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (remaining == 0L) "Missão concluída!" else "Faltam ${Money.formatShort(remaining)} para desbloquear",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = c.ink
                    )
                }
            }
        }
    }
}

@Composable
private fun SegmentedBar(progress: Int) {
    val c = GranaTheme.colors
    val filled = (progress + 5) / 10
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
        repeat(10) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (index < filled) c.mint else c.line)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun GoalSheet(
    goal: GoalEntity?,
    rate: SelicRate?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit,
    onContribute: ((Long) -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val c = GranaTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by rememberSaveable { mutableStateOf(goal?.title ?: "") }
    var target by rememberSaveable { mutableStateOf(goal?.let { Money.toInput(it.targetCents) } ?: "") }
    var icon by rememberSaveable { mutableStateOf(goal?.icon ?: GoalIcon.VIAGEM.name) }
    var contribution by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = c.surface) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .imePadding()
        ) {
            Text(if (goal == null) "Nova missão" else goal.title, style = MaterialTheme.typography.headlineMedium, color = c.ink)
            if (goal != null && onContribute != null) {
                Text(
                    "${Money.format(goal.savedCents)} de ${Money.format(goal.targetCents)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.muted
                )
                if (rate != null && goal.savedCents > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Na Selic de ${percent(rate.annualPercent)}, esse valor renderia cerca de " +
                            "${Money.format(FinanceCalculator.yieldAfterYear(goal.savedCents, rate.annualPercent))} em 12 meses.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.primary
                    )
                }
                Spacer(Modifier.height(16.dp))
                GranaTextField(contribution, { contribution = it; error = null }, "Guardar valor (R$)", placeholder = "0,00", keyboardType = KeyboardType.Decimal)
                Spacer(Modifier.height(6.dp))
                Text("O valor entra como saída na categoria Investi.", style = MaterialTheme.typography.bodySmall, color = c.muted)
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Guardar na missão", onClick = {
                    val cents = Money.parse(contribution)
                    if (cents == null) error = "Informe um valor válido maior que zero." else onContribute(cents)
                })
                Spacer(Modifier.height(24.dp))
                Text("Editar missão", style = MaterialTheme.typography.titleMedium, color = c.ink)
            }
            Spacer(Modifier.height(14.dp))
            GranaTextField(title, { title = it; error = null }, "Nome da missão", placeholder = "Ex.: Viagem")
            Spacer(Modifier.height(14.dp))
            GranaTextField(target, { target = it; error = null }, "Valor da meta (R$)", placeholder = "0,00", keyboardType = KeyboardType.Decimal)
            Spacer(Modifier.height(14.dp))
            Text("Ícone", style = MaterialTheme.typography.labelMedium, color = c.ink)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GoalIcon.entries.forEach { option ->
                    val selected = option.name == icon
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) c.primary else Color.Transparent)
                            .clickable { icon = option.name }
                            .padding(3.dp)
                    ) {
                        IconTile(option.icon, option.tint, option.background, size = 46.dp, shape = RoundedCornerShape(14.dp))
                    }
                }
            }
            error?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, color = c.expense, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton(if (goal == null) "Criar missão" else "Salvar alterações", onClick = {
                val cents = Money.parse(target)
                when {
                    title.isBlank() -> error = "Informe o nome da missão."
                    cents == null -> error = "Informe um valor de meta válido."
                    else -> onSave(title.trim(), icon, cents)
                }
            })
            if (goal != null && onDelete != null) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Excluir missão", color = c.expense, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (confirmDelete && onDelete != null) {
        ConfirmDialog(
            title = "Excluir missão?",
            message = "A missão será removida. As movimentações já registradas continuam no histórico.",
            confirmText = "Excluir",
            onConfirm = { confirmDelete = false; onDelete() },
            onDismiss = { confirmDelete = false }
        )
    }
}
