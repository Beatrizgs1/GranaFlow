package br.edu.unasp.granaflow.data.repository

import androidx.room.withTransaction
import br.edu.unasp.granaflow.data.local.AppDatabase
import br.edu.unasp.granaflow.data.local.GoalEntity
import br.edu.unasp.granaflow.data.local.TransactionEntity
import br.edu.unasp.granaflow.data.local.TransactionType
import br.edu.unasp.granaflow.domain.Category
import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val database: AppDatabase) {
    private val transactions = database.transactionDao()
    private val goals = database.goalDao()

    fun observeTransactions(userId: Long): Flow<List<TransactionEntity>> = transactions.observeAll(userId)

    fun observeGoals(userId: Long): Flow<List<GoalEntity>> = goals.observeAll(userId)

    suspend fun allTransactions(userId: Long): List<TransactionEntity> = transactions.getAll(userId)

    suspend fun saveTransaction(transaction: TransactionEntity) {
        if (transaction.id == 0L) transactions.insert(transaction) else transactions.update(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) = transactions.delete(transaction)

    suspend fun saveGoal(goal: GoalEntity) {
        if (goal.id == 0L) goals.insert(goal) else goals.update(goal)
    }

    suspend fun deleteGoal(goal: GoalEntity) = goals.delete(goal)

    suspend fun contribute(goalId: Long, amountCents: Long) {
        database.withTransaction {
            val goal = goals.get(goalId) ?: return@withTransaction
            goals.update(goal.copy(savedCents = goal.savedCents + amountCents))
            transactions.insert(
                TransactionEntity(
                    userId = goal.userId,
                    title = goal.title,
                    category = Category.INVESTI.name,
                    amountCents = amountCents,
                    type = TransactionType.EXPENSE,
                    dateMillis = System.currentTimeMillis()
                )
            )
        }
    }
}
