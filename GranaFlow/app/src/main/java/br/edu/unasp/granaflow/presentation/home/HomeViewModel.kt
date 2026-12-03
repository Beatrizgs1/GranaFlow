package br.edu.unasp.granaflow.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.granaflow.core.DateUtils
import br.edu.unasp.granaflow.core.Money
import br.edu.unasp.granaflow.core.Session
import br.edu.unasp.granaflow.data.local.TransactionEntity
import br.edu.unasp.granaflow.data.repository.AuthRepository
import br.edu.unasp.granaflow.data.repository.FinanceRepository
import br.edu.unasp.granaflow.domain.Category
import br.edu.unasp.granaflow.domain.FinanceCalculator
import br.edu.unasp.granaflow.presentation.components.TransactionDraft
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

data class FlowSignal(val positive: Boolean, val label: String, val message: String)

data class HomeUiState(
    val name: String = "",
    val photoPath: String? = null,
    val balance: Long = 0,
    val monthChange: Double? = null,
    val categories: Map<Category, Long> = emptyMap(),
    val signal: FlowSignal = FlowSignal(true, "COMECE SEU FLUXO", "Registre sua primeira movimentação"),
    val upcoming: List<TransactionEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    authRepository: AuthRepository,
    private val repository: FinanceRepository,
    private val session: Session
) : ViewModel() {

    val state: StateFlow<HomeUiState> = combine(
        authRepository.currentUser,
        session.userId.flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeTransactions(id) }
    ) { user, transactions ->
        val zone = DateUtils.zone
        val month = YearMonth.now(zone)
        val thisMonth = FinanceCalculator.inMonth(transactions, month, zone)
        val lastMonth = FinanceCalculator.inMonth(transactions, month.minusMonths(1), zone)
        val balance = FinanceCalculator.balance(transactions)
        val startBalance = FinanceCalculator.balanceBefore(transactions, DateUtils.startOfMonth(month))
        HomeUiState(
            name = user?.name.orEmpty(),
            photoPath = user?.photoPath,
            balance = balance,
            monthChange = FinanceCalculator.percentChange(balance, startBalance),
            categories = FinanceCalculator.expensesByCategory(thisMonth),
            signal = buildSignal(thisMonth, lastMonth),
            upcoming = transactions.filter { it.planned }.sortedBy { it.dateMillis }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private fun buildSignal(thisMonth: List<TransactionEntity>, lastMonth: List<TransactionEntity>): FlowSignal {
        if (thisMonth.isEmpty()) return FlowSignal(true, "COMECE SEU FLUXO", "Registre sua primeira movimentação do mês")
        val current = FinanceCalculator.net(thisMonth)
        val previous = FinanceCalculator.net(lastMonth)
        val change = FinanceCalculator.percentChange(current, previous)
        return when {
            change != null && previous > 0 && change >= 0 ->
                FlowSignal(true, "SINAL POSITIVO", "Seu fluxo está ${String.format(Money.locale, "%.0f", change)}% mais saudável")
            change != null && previous > 0 ->
                FlowSignal(false, "SINAL DE ATENÇÃO", "Seu fluxo está ${String.format(Money.locale, "%.0f", -change)}% menor que no mês passado")
            current >= 0 -> FlowSignal(true, "SINAL POSITIVO", "Entrou mais do que saiu este mês")
            else -> FlowSignal(false, "SINAL DE ATENÇÃO", "Saiu mais do que entrou este mês")
        }
    }

    fun save(draft: TransactionDraft) {
        val userId = session.userId.value ?: return
        viewModelScope.launch {
            repository.saveTransaction(
                TransactionEntity(
                    userId = userId,
                    title = draft.title,
                    category = draft.category.name,
                    amountCents = draft.amountCents,
                    type = draft.type,
                    dateMillis = draft.dateMillis,
                    planned = draft.planned
                )
            )
        }
    }

    fun confirm(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.saveTransaction(
                transaction.copy(planned = false, dateMillis = minOf(transaction.dateMillis, System.currentTimeMillis()))
            )
        }
    }

    fun delete(transaction: TransactionEntity) {
        viewModelScope.launch { repository.deleteTransaction(transaction) }
    }
}
