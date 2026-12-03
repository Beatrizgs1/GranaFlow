package br.edu.unasp.granaflow.presentation.movements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.granaflow.core.DateUtils
import br.edu.unasp.granaflow.core.Session
import br.edu.unasp.granaflow.data.local.TransactionEntity
import br.edu.unasp.granaflow.data.local.TransactionType
import br.edu.unasp.granaflow.data.repository.FinanceRepository
import br.edu.unasp.granaflow.domain.Category
import br.edu.unasp.granaflow.domain.FinanceCalculator
import br.edu.unasp.granaflow.presentation.components.TransactionDraft
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

enum class MovementFilter(val label: String) { TODOS("Todos"), DESPESAS("Despesas"), RECEITAS("Receitas") }

data class MovementsUiState(
    val query: String = "",
    val filter: MovementFilter = MovementFilter.TODOS,
    val month: YearMonth = YearMonth.now(),
    val months: List<YearMonth> = listOf(YearMonth.now()),
    val items: List<TransactionEntity> = emptyList(),
    val monthNet: Long = 0,
    val monthHasData: Boolean = false,
    val planned: List<TransactionEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class MovementsViewModel(
    private val repository: FinanceRepository,
    private val session: Session
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(MovementFilter.TODOS)
    private val month = MutableStateFlow(YearMonth.now(DateUtils.zone))

    private val transactions = session.userId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.observeTransactions(id)
    }

    val state: StateFlow<MovementsUiState> = combine(transactions, query, filter, month) { all, q, f, m ->
        val zone = DateUtils.zone
        val monthItems = FinanceCalculator.inMonth(all, m, zone)
        val months = (FinanceCalculator.realized(all).map { DateUtils.yearMonth(it.dateMillis) } + YearMonth.now(zone) + m)
            .distinct()
            .sortedDescending()
        val text = q.trim()
        val items = monthItems
            .filter {
                when (f) {
                    MovementFilter.TODOS -> true
                    MovementFilter.DESPESAS -> it.type == TransactionType.EXPENSE
                    MovementFilter.RECEITAS -> it.type == TransactionType.INCOME
                }
            }
            .filter {
                text.isEmpty() ||
                    it.title.contains(text, ignoreCase = true) ||
                    Category.from(it.category).label.contains(text, ignoreCase = true)
            }
            .sortedByDescending { it.dateMillis }
        MovementsUiState(
            query = q,
            filter = f,
            month = m,
            months = months,
            items = items,
            monthNet = FinanceCalculator.net(monthItems),
            monthHasData = monthItems.isNotEmpty(),
            planned = all.filter { it.planned }.sortedBy { it.dateMillis }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MovementsUiState())

    fun setQuery(value: String) { query.value = value }
    fun setFilter(value: MovementFilter) { filter.value = value }
    fun setMonth(value: YearMonth) { month.value = value }

    fun save(existing: TransactionEntity, draft: TransactionDraft) {
        val updated = existing.copy(
            title = draft.title,
            category = draft.category.name,
            amountCents = draft.amountCents,
            type = draft.type,
            dateMillis = draft.dateMillis,
            planned = draft.planned
        )
        viewModelScope.launch { repository.saveTransaction(updated) }
    }

    fun delete(transaction: TransactionEntity) {
        viewModelScope.launch { repository.deleteTransaction(transaction) }
    }

    fun confirm(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.saveTransaction(
                transaction.copy(planned = false, dateMillis = minOf(transaction.dateMillis, System.currentTimeMillis()))
            )
        }
    }
}
