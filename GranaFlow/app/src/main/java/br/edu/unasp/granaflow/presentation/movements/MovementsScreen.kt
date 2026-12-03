package br.edu.unasp.granaflow.presentation.movements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.unasp.granaflow.core.DateUtils
import br.edu.unasp.granaflow.core.Money
import br.edu.unasp.granaflow.data.local.TransactionEntity
import br.edu.unasp.granaflow.data.local.TransactionType
import br.edu.unasp.granaflow.domain.Category
import br.edu.unasp.granaflow.presentation.AppViewModelProvider
import br.edu.unasp.granaflow.presentation.components.AgendaSheet
import br.edu.unasp.granaflow.presentation.components.EmptyState
import br.edu.unasp.granaflow.presentation.components.HeaderIconButton
import br.edu.unasp.granaflow.presentation.components.ScreenHeader
import br.edu.unasp.granaflow.presentation.components.SelectChip
import br.edu.unasp.granaflow.presentation.components.TransactionSheet
import br.edu.unasp.granaflow.presentation.components.categoryIcon
import br.edu.unasp.granaflow.ui.theme.Dimens
import br.edu.unasp.granaflow.ui.theme.GranaTheme
import java.time.YearMonth

@Composable
fun MovementsScreen(vm: MovementsViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by vm.state.collectAsStateWithLifecycle()
    val c = GranaTheme.colors
    var showAgenda by rememberSaveable { mutableStateOf(false) }
    var showMonthsSearch by remember { mutableStateOf(false) }
    var showMonthsChip by remember { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableLongStateOf(-1L) }
    val editing = state.items.firstOrNull { it.id == editingId }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            ScreenHeader(
                overline = "${DateUtils.monthName(state.month)} · seu fluxo em história",
                title = "Caminho do dinheiro"
            ) {
                HeaderIconButton(Icons.Outlined.Notifications, "Previstas", { showAgenda = true }, badge = state.planned.size)
            }
        }
        item {
            TextField(
                value = state.query,
                onValueChange = vm::setQuery,
                singleLine = true,
                placeholder = { Text("Buscar movimentação", color = c.muted) },
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = c.muted) },
                trailingIcon = {
                    Box {
                        IconButton(onClick = { showMonthsSearch = true }) {
                            Icon(Icons.Outlined.Tune, "Escolher mês", tint = c.muted)
                        }
                        MonthMenu(showMonthsSearch, state.months, { vm.setMonth(it); showMonthsSearch = false }, { showMonthsSearch = false })
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = c.surface,
                    unfocusedContainerColor = c.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = c.ink,
                    unfocusedTextColor = c.ink,
                    cursorColor = c.primary
                ),
                modifier = Modifier
                    .padding(horizontal = Dimens.screenPadding)
                    .padding(top = 20.dp)
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black.copy(alpha = 0.06f))
                    .border(1.dp, c.line, RoundedCornerShape(18.dp))
            )
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = Dimens.screenPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 14.dp)
            ) {
                items(MovementFilter.entries.toList()) { f ->
                    SelectChip(f.label, state.filter == f, { vm.setFilter(f) })
                }
                item {
                    Box {
                        SelectChip(
                            DateUtils.monthLabel(state.month),
                            false,
                            { showMonthsChip = true },
                            leading = { Icon(Icons.Outlined.CalendarMonth, null, modifier = Modifier.size(16.dp)) }
                        )
                        MonthMenu(showMonthsChip, state.months, { vm.setMonth(it); showMonthsChip = false }, { showMonthsChip = false })
                    }
                }
            }
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.screenPadding, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Seu fluxo em ${DateUtils.monthName(state.month).lowercase()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    Money.formatSigned(state.monthNet),
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = if (state.monthNet >= 0) c.income else c.expense,
                    modifier = Modifier.weight(1f)
                )
                if (state.monthHasData) {
                    Text(
                        if (state.monthNet >= 0) "Entrou mais do que saiu" else "Saiu mais do que entrou",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.monthNet >= 0) c.income else c.expense,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
        if (state.items.isEmpty()) {
            item {
                EmptyState(
                    if (state.query.isNotBlank()) "Nada encontrado" else "Nenhuma movimentação",
                    if (state.query.isNotBlank()) "Tente buscar por outro nome ou categoria." else "Use o botão + na tela Fluxo para registrar receitas e despesas."
                )
            }
        }
        items(state.items, key = { it.id }) { item ->
            TimelineItem(
                item = item,
                isFirst = item.id == state.items.first().id,
                isLast = item.id == state.items.last().id,
                onClick = { editingId = item.id }
            )
        }
    }

    if (editing != null) {
        TransactionSheet(
            initial = editing,
            onDismiss = { editingId = -1L },
            onSave = { vm.save(editing, it); editingId = -1L },
            onDelete = { vm.delete(it); editingId = -1L }
        )
    }
    if (showAgenda) {
        AgendaSheet(
            items = state.planned,
            onConfirm = vm::confirm,
            onDelete = vm::delete,
            onDismiss = { showAgenda = false }
        )
    }
}

@Composable
private fun MonthMenu(
    expanded: Boolean,
    months: List<YearMonth>,
    onSelect: (YearMonth) -> Unit,
    onDismiss: () -> Unit
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        months.forEach { month ->
            DropdownMenuItem(text = { Text(DateUtils.monthLabel(month)) }, onClick = { onSelect(month) })
        }
    }
}

@Composable
private fun TimelineItem(item: TransactionEntity, isFirst: Boolean, isLast: Boolean, onClick: () -> Unit) {
    val c = GranaTheme.colors
    val expense = item.type == TransactionType.EXPENSE
    val accent = if (expense) c.expense else c.income
    val category = Category.from(item.category)
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.screenPadding)
    ) {
        Column(
            Modifier
                .width(52.dp)
                .padding(top = 20.dp)
        ) {
            Text(DateUtils.dayLabel(item.dateMillis), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.ink)
            Text(DateUtils.time(item.dateMillis), fontSize = 10.sp, color = c.muted)
        }
        Box(
            Modifier
                .width(44.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Column(Modifier.fillMaxHeight()) {
                Box(
                    Modifier
                        .weight(1f)
                        .width(2.dp)
                        .background(if (isFirst) Color.Transparent else c.line)
                )
                Box(
                    Modifier
                        .weight(1f)
                        .width(2.dp)
                        .background(if (isLast) Color.Transparent else c.line)
                )
            }
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(c.surface)
                    .border(1.5.dp, accent.copy(alpha = 0.35f), CircleShape)
                    .background(accent.copy(alpha = 0.08f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(categoryIcon(category), null, tint = accent, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(
            Modifier
                .weight(1f)
                .padding(vertical = 16.dp)
        ) {
            Text(if (expense) "Dinheiro seguiu para" else "Dinheiro entrou", fontSize = 10.sp, color = c.muted)
            Text(item.title, style = MaterialTheme.typography.titleSmall, color = c.ink, maxLines = 1)
            Text(category.label, fontSize = 11.sp, color = c.muted)
        }
        Text(
            (if (expense) "- " else "+ ") + Money.format(item.amountCents),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .padding(start = 8.dp)
        )
    }
}
