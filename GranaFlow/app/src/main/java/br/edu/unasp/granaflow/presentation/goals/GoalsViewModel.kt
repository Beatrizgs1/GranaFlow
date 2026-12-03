package br.edu.unasp.granaflow.presentation.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.granaflow.core.Session
import br.edu.unasp.granaflow.data.local.GoalEntity
import br.edu.unasp.granaflow.data.local.TransactionEntity
import br.edu.unasp.granaflow.data.repository.FinanceRepository
import br.edu.unasp.granaflow.data.repository.RateRepository
import br.edu.unasp.granaflow.data.repository.RateResult
import br.edu.unasp.granaflow.data.repository.SelicRate
import br.edu.unasp.granaflow.domain.FinanceCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SelicUiState {
    data object Loading : SelicUiState
    data class Success(val rate: SelicRate) : SelicUiState
    data class Error(val message: String) : SelicUiState
}

data class GoalsUiState(
    val goals: List<GoalEntity> = emptyList(),
    val totalSaved: Long = 0,
    val level: Int = 1,
    val xpToNext: Long = FinanceCalculator.XP_PER_LEVEL,
    val levelProgress: Float = 0f,
    val activeCount: Int = 0,
    val planned: List<TransactionEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class GoalsViewModel(
    private val repository: FinanceRepository,
    private val rateRepository: RateRepository,
    private val session: Session
) : ViewModel() {

    private val _selic = MutableStateFlow<SelicUiState>(SelicUiState.Loading)
    val selic: StateFlow<SelicUiState> = _selic

    val state: StateFlow<GoalsUiState> = combine(
        session.userId.flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeGoals(id) },
        session.userId.flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeTransactions(id) }
    ) { goals, transactions ->
        val saved = FinanceCalculator.totalSaved(goals)
        val xp = FinanceCalculator.xp(saved)
        GoalsUiState(
            goals = goals,
            totalSaved = saved,
            level = FinanceCalculator.level(xp),
            xpToNext = FinanceCalculator.xpToNext(xp),
            levelProgress = FinanceCalculator.levelProgress(xp),
            activeCount = goals.count { !FinanceCalculator.isCompleted(it) },
            planned = transactions.filter { it.planned }.sortedBy { it.dateMillis }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalsUiState())

    init {
        loadSelic(false)
    }

    fun loadSelic(force: Boolean = true) {
        _selic.value = SelicUiState.Loading
        viewModelScope.launch {
            _selic.value = when (val result = rateRepository.selic(force)) {
                is RateResult.Success -> SelicUiState.Success(result.rate)
                is RateResult.Failure -> SelicUiState.Error(result.message)
            }
        }
    }

    fun saveGoal(existing: GoalEntity?, title: String, icon: String, targetCents: Long) {
        val userId = session.userId.value ?: return
        val goal = existing?.copy(title = title, icon = icon, targetCents = targetCents)
            ?: GoalEntity(
                userId = userId,
                title = title,
                icon = icon,
                savedCents = 0,
                targetCents = targetCents,
                createdAt = System.currentTimeMillis()
            )
        viewModelScope.launch { repository.saveGoal(goal) }
    }

    fun contribute(goal: GoalEntity, amountCents: Long) {
        viewModelScope.launch { repository.contribute(goal.id, amountCents) }
    }

    fun delete(goal: GoalEntity) {
        viewModelScope.launch { repository.deleteGoal(goal) }
    }

    fun confirm(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.saveTransaction(
                transaction.copy(planned = false, dateMillis = minOf(transaction.dateMillis, System.currentTimeMillis()))
            )
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch { repository.deleteTransaction(transaction) }
    }
}
