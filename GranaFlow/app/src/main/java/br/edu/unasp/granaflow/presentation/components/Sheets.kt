package br.edu.unasp.granaflow.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.unasp.granaflow.core.DateUtils
import br.edu.unasp.granaflow.core.Money
import br.edu.unasp.granaflow.data.local.TransactionEntity
import br.edu.unasp.granaflow.data.local.TransactionType
import br.edu.unasp.granaflow.domain.Category
import br.edu.unasp.granaflow.ui.theme.GranaTheme

data class TransactionDraft(
    val title: String,
    val amountCents: Long,
    val type: TransactionType,
    val category: Category,
    val dateMillis: Long,
    val planned: Boolean
)

@Composable
fun SelectChip(text: String, selected: Boolean, onClick: () -> Unit, leading: (@Composable () -> Unit)? = null) {
    val c = GranaTheme.colors
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium) },
        leadingIcon = leading,
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = c.surface,
            labelColor = c.ink,
            iconColor = c.ink,
            selectedContainerColor = c.primary,
            selectedLabelColor = c.onPrimary,
            selectedLeadingIconColor = c.onPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = c.line,
            selectedBorderColor = c.primary
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionSheet(
    initial: TransactionEntity?,
    onDismiss: () -> Unit,
    onSave: (TransactionDraft) -> Unit,
    onDelete: ((TransactionEntity) -> Unit)? = null
) {
    val c = GranaTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var type by rememberSaveable { mutableStateOf(initial?.type ?: TransactionType.EXPENSE) }
    var title by rememberSaveable { mutableStateOf(initial?.title ?: "") }
    var amount by rememberSaveable { mutableStateOf(initial?.let { Money.toInput(it.amountCents) } ?: "") }
    var category by rememberSaveable { mutableStateOf(initial?.let { Category.from(it.category) } ?: Category.ALIMENTACAO) }
    var dateMillis by rememberSaveable { mutableLongStateOf(initial?.dateMillis ?: System.currentTimeMillis()) }
    var planned by rememberSaveable { mutableStateOf(initial?.planned ?: false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showPicker by remember { mutableStateOf(false) }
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
            Text(
                if (initial == null) "Nova movimentação" else "Editar movimentação",
                style = MaterialTheme.typography.headlineMedium,
                color = c.ink
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectChip("Despesa", type == TransactionType.EXPENSE, {
                    type = TransactionType.EXPENSE
                    if (category.type != type) category = Category.ALIMENTACAO
                })
                SelectChip("Receita", type == TransactionType.INCOME, {
                    type = TransactionType.INCOME
                    category = Category.RECEITA
                })
            }
            Spacer(Modifier.height(16.dp))
            GranaTextField(title, { title = it; error = null }, "Descrição", placeholder = if (type == TransactionType.EXPENSE) "Ex.: Supermercado" else "Ex.: Salário")
            Spacer(Modifier.height(14.dp))
            GranaTextField(amount, { amount = it; error = null }, "Valor (R$)", placeholder = "0,00", keyboardType = KeyboardType.Decimal)
            if (type == TransactionType.EXPENSE) {
                Spacer(Modifier.height(14.dp))
                Text("Categoria", style = MaterialTheme.typography.labelMedium, color = c.ink)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Category.forType(TransactionType.EXPENSE).forEach { item ->
                        SelectChip(item.label, category == item, { category = item }, leading = {
                            Icon(categoryIcon(item), null, modifier = Modifier.size(16.dp))
                        })
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Data", style = MaterialTheme.typography.labelMedium, color = c.ink)
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.field)
                    .border(1.dp, c.line, RoundedCornerShape(16.dp))
                    .clickable { showPicker = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.CalendarMonth, null, tint = c.muted)
                Spacer(Modifier.width(10.dp))
                Text(DateUtils.fullDate(dateMillis), color = c.ink)
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Movimentação prevista", style = MaterialTheme.typography.titleSmall, color = c.ink)
                    Text("Aparece em Próximo no fluxo até ser confirmada", style = MaterialTheme.typography.bodySmall, color = c.muted)
                }
                Switch(
                    checked = planned,
                    onCheckedChange = { planned = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = c.primary)
                )
            }
            error?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, color = c.expense, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton("Salvar", onClick = {
                val cents = Money.parse(amount)
                when {
                    title.isBlank() -> error = "Informe uma descrição."
                    cents == null -> error = "Informe um valor válido maior que zero."
                    else -> onSave(
                        TransactionDraft(
                            title = title.trim(),
                            amountCents = cents,
                            type = type,
                            category = if (type == TransactionType.INCOME) Category.RECEITA else category,
                            dateMillis = dateMillis,
                            planned = planned
                        )
                    )
                }
            })
            if (initial != null && onDelete != null) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Excluir movimentação", color = c.expense, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = DateUtils.millisToPicker(dateMillis))
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateMillis = DateUtils.pickerToMillis(it) }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancelar") } }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (confirmDelete && initial != null && onDelete != null) {
        ConfirmDialog(
            title = "Excluir movimentação?",
            message = "\"${initial.title}\" será removida e os totais serão recalculados.",
            confirmText = "Excluir",
            onConfirm = { confirmDelete = false; onDelete(initial) },
            onDismiss = { confirmDelete = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaSheet(
    items: List<TransactionEntity>,
    onConfirm: (TransactionEntity) -> Unit,
    onDelete: (TransactionEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val c = GranaTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = c.surface) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text("O que vem por aí", style = MaterialTheme.typography.bodyMedium, color = c.muted)
            Text("Agenda do fluxo", style = MaterialTheme.typography.headlineMedium, color = c.ink)
            Spacer(Modifier.height(12.dp))
            if (items.isEmpty()) {
                EmptyState("Nada previsto", "Use o botão + e marque \"Movimentação prevista\" para agendar contas e receitas.")
            }
            items.forEach { item ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DateBadge(item.dateMillis)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall, color = c.ink)
                        Text(plannedLabel(item), style = MaterialTheme.typography.bodySmall, color = c.muted)
                        Text(
                            Money.format(item.amountCents),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (item.type == TransactionType.EXPENSE) c.expense else c.income
                        )
                    }
                    TextButton(onClick = { onConfirm(item) }) {
                        Text("Confirmar", color = c.primary, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { onDelete(item) }) {
                        Icon(Icons.Outlined.DeleteOutline, "Excluir", tint = c.expense)
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(c.line)
                )
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = GranaTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        title = { Text(title, color = c.ink) },
        text = { Text(message, color = c.muted) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmText, color = c.expense, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = c.ink) }
        }
    )
}
