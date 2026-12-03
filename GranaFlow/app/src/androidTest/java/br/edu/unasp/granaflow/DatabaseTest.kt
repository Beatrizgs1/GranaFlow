package br.edu.unasp.granaflow

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.unasp.granaflow.data.local.AppDatabase
import br.edu.unasp.granaflow.data.local.GoalEntity
import br.edu.unasp.granaflow.data.local.TransactionEntity
import br.edu.unasp.granaflow.data.local.TransactionType
import br.edu.unasp.granaflow.data.local.UserEntity
import br.edu.unasp.granaflow.data.repository.FinanceRepository
import br.edu.unasp.granaflow.domain.Category
import br.edu.unasp.granaflow.domain.FinanceCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    private lateinit var db: AppDatabase
    private lateinit var repository: FinanceRepository
    private var userId = 0L

    @Before
    fun setUp() = runTest {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = FinanceRepository(db)
        userId = db.userDao().insert(
            UserEntity(name = "Beatriz", email = "bia@email.com", passwordHash = "h", salt = "s", createdAt = 0)
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun crudTransaction() = runTest {
        repository.saveTransaction(
            TransactionEntity(userId = userId, title = "Salário", category = Category.RECEITA.name, amountCents = 550_000, type = TransactionType.INCOME, dateMillis = 1)
        )
        repository.saveTransaction(
            TransactionEntity(userId = userId, title = "Netflix", category = Category.ASSINATURAS.name, amountCents = 3_990, type = TransactionType.EXPENSE, dateMillis = 2)
        )
        var list = repository.observeTransactions(userId).first()
        assertEquals(2, list.size)
        assertEquals(546_010L, FinanceCalculator.balance(list))

        val netflix = list.first { it.title == "Netflix" }
        repository.saveTransaction(netflix.copy(amountCents = 4_490))
        list = repository.observeTransactions(userId).first()
        assertEquals(545_510L, FinanceCalculator.balance(list))

        repository.deleteTransaction(list.first { it.title == "Netflix" })
        list = repository.observeTransactions(userId).first()
        assertEquals(1, list.size)
    }

    @Test
    fun contributeUpdatesGoalAndCreatesExpense() = runTest {
        repository.saveGoal(GoalEntity(userId = userId, title = "Viagem", icon = "VIAGEM", savedCents = 0, targetCents = 300_000, createdAt = 0))
        val goal = repository.observeGoals(userId).first().single()
        repository.contribute(goal.id, 180_000)
        val updated = repository.observeGoals(userId).first().single()
        assertEquals(180_000L, updated.savedCents)
        assertEquals(60, FinanceCalculator.progress(updated.savedCents, updated.targetCents))
        val tx = repository.observeTransactions(userId).first().single()
        assertEquals(Category.INVESTI.name, tx.category)
        assertEquals(TransactionType.EXPENSE, tx.type)
    }

    @Test
    fun transactionsAreSeparatedByUser() = runTest {
        val otherId = db.userDao().insert(
            UserEntity(name = "Outra", email = "outra@email.com", passwordHash = "h", salt = "s", createdAt = 0)
        )
        repository.saveTransaction(
            TransactionEntity(userId = userId, title = "Uber", category = Category.TRANSPORTE.name, amountCents = 2_480, type = TransactionType.EXPENSE, dateMillis = 1)
        )
        assertEquals(1, repository.allTransactions(userId).size)
        assertTrue(repository.allTransactions(otherId).isEmpty())
    }
}
