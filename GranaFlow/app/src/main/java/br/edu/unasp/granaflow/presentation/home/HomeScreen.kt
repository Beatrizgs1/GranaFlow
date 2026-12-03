package br.edu.unasp.granaflow.presentation.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.unasp.granaflow.core.DateUtils
import br.edu.unasp.granaflow.core.Money
import br.edu.unasp.granaflow.data.local.TransactionType
import br.edu.unasp.granaflow.domain.Category
import br.edu.unasp.granaflow.presentation.AppViewModelProvider
import br.edu.unasp.granaflow.presentation.components.AgendaSheet
import br.edu.unasp.granaflow.presentation.components.Avatar
import br.edu.unasp.granaflow.presentation.components.DateBadge
import br.edu.unasp.granaflow.presentation.components.GranaLogo
import br.edu.unasp.granaflow.presentation.components.HeaderIconButton
import br.edu.unasp.granaflow.presentation.components.TransactionSheet
import br.edu.unasp.granaflow.presentation.components.categoryIcon
import br.edu.unasp.granaflow.presentation.components.plannedLabel
import br.edu.unasp.granaflow.ui.theme.Dimens
import br.edu.unasp.granaflow.ui.theme.GranaTheme
import br.edu.unasp.granaflow.ui.theme.Green500
import br.edu.unasp.granaflow.ui.theme.Green900

private data class OrbitNode(val category: Category, val x: Float, val y: Float)

private val orbitNodes = listOf(
    OrbitNode(Category.ALIMENTACAO, 0.14f, 0.12f),
    OrbitNode(Category.LAZER, 0.86f, 0.18f),
    OrbitNode(Category.TRANSPORTE, 0.12f, 0.64f),
    OrbitNode(Category.CONTAS, 0.86f, 0.62f),
    OrbitNode(Category.INVESTI, 0.5f, 0.8f)
)

@Composable
fun HomeScreen(
    onOpenMovements: () -> Unit,
    onOpenProfile: () -> Unit,
    vm: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val c = GranaTheme.colors
    var hidden by rememberSaveable { mutableStateOf(false) }
    var showForm by rememberSaveable { mutableStateOf(false) }
    var showAgenda by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.screenPadding, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GranaLogo(modifier = Modifier.weight(1f))
                HeaderIconButton(Icons.Outlined.AutoAwesome, "Agenda do fluxo", { showAgenda = true }, badge = state.upcoming.size)
                Spacer(Modifier.width(10.dp))
                Avatar(
                    state.photoPath,
                    state.name,
                    Dimens.iconBox,
                    RoundedCornerShape(14.dp),
                    Modifier.clickable(onClick = onOpenProfile)
                )
            }
            Column(Modifier.padding(horizontal = Dimens.screenPadding)) {
                Spacer(Modifier.height(16.dp))
                Text("Seu dinheiro, em movimento", style = MaterialTheme.typography.bodyMedium, color = c.muted)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${DateUtils.greeting()}, ${state.name.substringBefore(" ")}.",
                    style = MaterialTheme.typography.headlineLarge,
                    color = c.ink
                )
            }
            Spacer(Modifier.height(8.dp))
            MoneyOrbit(
                balance = state.balance,
                change = state.monthChange,
                categories = state.categories,
                hidden = hidden,
                onToggleHidden = { hidden = !hidden },
                onCategoryClick = onOpenMovements
            )
            SignalCard(state.signal, onOpenMovements)
            Spacer(Modifier.height(24.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.screenPadding),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(Modifier.weight(1f)) {
                    Text("O que vem por aí", style = MaterialTheme.typography.bodyMedium, color = c.muted)
                    Text("Próximo no fluxo", style = MaterialTheme.typography.headlineMedium, color = c.ink)
                }
                Text(
                    "Ver agenda",
                    color = c.ink,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showAgenda = true }
                        .padding(6.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .padding(horizontal = Dimens.screenPadding)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(c.line)
            )
            val next = state.upcoming.firstOrNull()
            if (next == null) {
                Text(
                    "Nenhuma conta prevista. Toque em + e marque \"Movimentação prevista\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.muted,
                    modifier = Modifier.padding(horizontal = Dimens.screenPadding, vertical = 18.dp)
                )
            } else {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { showAgenda = true }
                        .padding(horizontal = Dimens.screenPadding, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DateBadge(next.dateMillis)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(next.title, style = MaterialTheme.typography.titleSmall, color = c.ink)
                        Text(plannedLabel(next), style = MaterialTheme.typography.bodySmall, color = c.muted)
                    }
                    Text(
                        if (hidden) "R$ •••" else Money.formatShort(next.amountCents),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (next.type == TransactionType.EXPENSE) c.expense else c.income
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = { showForm = true },
            containerColor = c.mint,
            contentColor = Color(0xFF0B3B1F),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(58.dp)
        ) {
            Icon(Icons.Outlined.Add, "Nova movimentação", modifier = Modifier.size(28.dp))
        }
    }

    if (showForm) {
        TransactionSheet(
            initial = null,
            onDismiss = { showForm = false },
            onSave = { vm.save(it); showForm = false }
        )
    }
    if (showAgenda) {
        AgendaSheet(
            items = state.upcoming,
            onConfirm = vm::confirm,
            onDelete = vm::delete,
            onDismiss = { showAgenda = false }
        )
    }
}

@Composable
private fun MoneyOrbit(
    balance: Long,
    change: Double?,
    categories: Map<Category, Long>,
    hidden: Boolean,
    onToggleHidden: () -> Unit,
    onCategoryClick: () -> Unit
) {
    val c = GranaTheme.colors
    val height = 340.dp
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(height)
            .padding(horizontal = 8.dp)
    ) {
        val width = maxWidth
        val centerX = width / 2
        val centerY = height * 0.4f
        val circle = 142.dp
        val lineColor = c.muted.copy(alpha = 0.35f)
        val ringColor = c.primary.copy(alpha = 0.06f)
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(centerX.toPx(), centerY.toPx())
            drawCircle(ringColor, radius = 150.dp.toPx(), center = center, style = Stroke(1.dp.toPx()))
            drawCircle(ringColor, radius = 112.dp.toPx(), center = center, style = Stroke(1.dp.toPx()))
            drawCircle(c.primary.copy(alpha = 0.05f), radius = 92.dp.toPx(), center = center)
            orbitNodes.forEach { node ->
                val end = Offset(width.toPx() * node.x, size.height * node.y)
                drawLine(
                    lineColor,
                    center,
                    end,
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
            }
            drawCircle(c.mint, radius = 3.5.dp.toPx(), center = Offset(width.toPx() * 0.74f, size.height * 0.24f))
            drawCircle(c.mint, radius = 3.5.dp.toPx(), center = Offset(width.toPx() * 0.74f, size.height * 0.55f))
        }
        Column(
            Modifier
                .offset(x = centerX - circle / 2, y = centerY - circle / 2)
                .size(circle)
                .shadow(24.dp, CircleShape, spotColor = Green900)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Green500, Green900))),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggleHidden)
                    .padding(2.dp)
            ) {
                Text("Saldo atual", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                Spacer(Modifier.width(4.dp))
                Icon(
                    if (hidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    if (hidden) "Mostrar saldo" else "Esconder saldo",
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (hidden) "R$ •••••" else Money.format(balance),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = if (balance >= 10_000_000 || balance <= -1_000_000) 14.sp else 17.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            Text(
                when {
                    hidden -> "•••"
                    change == null -> "início do fluxo"
                    else -> String.format(Money.locale, "%+.1f%% este mês", change)
                },
                color = if ((change ?: 0.0) < 0) Color(0xFFFFB4B4) else c.mint,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
        orbitNodes.forEach { node ->
            val nodeWidth = 96.dp
            OrbitCategory(
                category = node.category,
                value = categories[node.category] ?: 0L,
                hidden = hidden,
                onClick = onCategoryClick,
                modifier = Modifier.offset(x = width * node.x - nodeWidth / 2, y = height * node.y - 22.dp),
                width = nodeWidth
            )
        }
    }
}

@Composable
private fun OrbitCategory(category: Category, value: Long, hidden: Boolean, onClick: () -> Unit, modifier: Modifier, width: Dp) {
    val c = GranaTheme.colors
    Column(modifier.width(width), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(44.dp)
                .shadow(6.dp, RoundedCornerShape(14.dp), ambientColor = Color.Black.copy(alpha = 0.1f))
                .clip(RoundedCornerShape(14.dp))
                .background(c.surface)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(categoryIcon(category), category.label, tint = c.ink, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(category.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c.ink)
        Text(if (hidden) "R$ •••" else Money.formatShort(value), fontSize = 10.sp, color = c.muted)
    }
}

@Composable
private fun SignalCard(signal: FlowSignal, onClick: () -> Unit) {
    val c = GranaTheme.colors
    val accent = if (signal.positive) c.mint else c.expense
    val background = if (signal.positive) c.mintSoft else c.expenseSoft
    Row(
        Modifier
            .padding(horizontal = Dimens.screenPadding)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (signal.positive) Icons.Outlined.AutoAwesome else Icons.Outlined.WarningAmber,
                null,
                tint = if (signal.positive) Color(0xFF0B3B1F) else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(signal.label, style = MaterialTheme.typography.labelSmall, color = if (signal.positive) c.income else c.expense)
            Text(signal.message, style = MaterialTheme.typography.titleSmall, color = c.ink)
        }
        Icon(Icons.AutoMirrored.Outlined.ArrowForward, "Ver movimentos", tint = c.ink)
    }
}
