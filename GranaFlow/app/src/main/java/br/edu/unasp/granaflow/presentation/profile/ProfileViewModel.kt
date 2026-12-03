package br.edu.unasp.granaflow.presentation.profile

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.granaflow.core.DateUtils
import br.edu.unasp.granaflow.core.Session
import br.edu.unasp.granaflow.core.Validators
import br.edu.unasp.granaflow.data.local.TransactionEntity
import br.edu.unasp.granaflow.data.local.TransactionType
import br.edu.unasp.granaflow.data.local.UserEntity
import br.edu.unasp.granaflow.data.repository.AuthRepository
import br.edu.unasp.granaflow.data.repository.FinanceRepository
import br.edu.unasp.granaflow.domain.Achievement
import br.edu.unasp.granaflow.domain.Achievements
import br.edu.unasp.granaflow.domain.Category
import br.edu.unasp.granaflow.domain.FinanceCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.math.BigDecimal
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class ProfileUiState(
    val user: UserEntity? = null,
    val level: Int = 1,
    val daysOfFlow: Long = 1,
    val goalsCompleted: Int = 0,
    val achievements: List<Achievement> = emptyList(),
    val darkTheme: Boolean = false,
    val planned: List<TransactionEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(
    private val app: Application,
    private val auth: AuthRepository,
    private val finance: FinanceRepository,
    private val session: Session
) : ViewModel() {

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    val state: StateFlow<ProfileUiState> = combine(
        auth.currentUser,
        session.userId.flatMapLatest { id -> if (id == null) flowOf(emptyList()) else finance.observeTransactions(id) },
        session.userId.flatMapLatest { id -> if (id == null) flowOf(emptyList()) else finance.observeGoals(id) },
        session.darkTheme
    ) { user, transactions, goals, dark ->
        val days = user?.let {
            ChronoUnit.DAYS.between(DateUtils.localDate(it.createdAt), LocalDate.now(DateUtils.zone)) + 1
        } ?: 1
        ProfileUiState(
            user = user,
            level = FinanceCalculator.level(FinanceCalculator.xp(FinanceCalculator.totalSaved(goals))),
            daysOfFlow = days,
            goalsCompleted = goals.count { FinanceCalculator.isCompleted(it) },
            achievements = Achievements.evaluate(transactions, goals, DateUtils.zone),
            darkTheme = dark,
            planned = transactions.filter { it.planned }.sortedBy { it.dateMillis }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun clearMessage() { _message.value = null }

    fun setDarkTheme(enabled: Boolean) = session.setDarkTheme(enabled)

    fun logout() = auth.logout()

    fun updateName(name: String) {
        if (name.isBlank()) {
            _message.value = "Informe um nome."
            return
        }
        viewModelScope.launch {
            auth.updateName(name)
            _message.value = "Nome atualizado."
        }
    }

    fun changePassword(current: String, newPassword: String, onDone: () -> Unit) {
        if (!Validators.isPassword(newPassword)) {
            _message.value = "A nova senha precisa ter pelo menos 6 caracteres."
            return
        }
        viewModelScope.launch {
            val result = auth.changePassword(current, newPassword)
            _message.value = result.exceptionOrNull()?.message ?: "Senha alterada com sucesso."
            if (result.isSuccess) onDone()
        }
    }

    fun savePhoto(uri: Uri) {
        val userId = session.userId.value ?: return
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                runCatching {
                    val resolver = app.contentResolver
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                    var sample = 1
                    while (bounds.outWidth / (sample * 2) >= 512 && bounds.outHeight / (sample * 2) >= 512) sample *= 2
                    val bitmap = resolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
                    } ?: return@runCatching null
                    app.filesDir.listFiles { f -> f.name.startsWith("avatar_${userId}_") }?.forEach { it.delete() }
                    val file = File(app.filesDir, "avatar_${userId}_${System.currentTimeMillis()}.jpg")
                    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
                    file.absolutePath
                }.getOrNull()
            }
            if (path != null) {
                auth.updatePhoto(path)
                _message.value = "Foto atualizada."
            } else {
                _message.value = "Não foi possível carregar a imagem."
            }
        }
    }

    fun exportCsv(uri: Uri) {
        val userId = session.userId.value ?: return
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val rows = finance.allTransactions(userId)
                    val writer = app.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)
                        ?: error("sem acesso ao arquivo")
                    writer.use { out ->
                        out.write("\uFEFFdata;hora;descricao;categoria;tipo;valor;prevista\n")
                        rows.forEach { t ->
                            val value = BigDecimal.valueOf(t.amountCents, 2).toPlainString().replace('.', ',')
                            val type = if (t.type == TransactionType.INCOME) "Receita" else "Despesa"
                            val title = t.title.replace(";", ",").replace("\n", " ")
                            out.write(
                                "${DateUtils.fullDate(t.dateMillis)};${DateUtils.time(t.dateMillis)};$title;" +
                                    "${Category.from(t.category).label};$type;$value;${if (t.planned) "sim" else "não"}\n"
                            )
                        }
                    }
                }.isSuccess
            }
            _message.value = if (ok) "Histórico exportado." else "Não foi possível exportar os dados."
        }
    }

    fun confirm(transaction: TransactionEntity) {
        viewModelScope.launch {
            finance.saveTransaction(
                transaction.copy(planned = false, dateMillis = minOf(transaction.dateMillis, System.currentTimeMillis()))
            )
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch { finance.deleteTransaction(transaction) }
    }
}
