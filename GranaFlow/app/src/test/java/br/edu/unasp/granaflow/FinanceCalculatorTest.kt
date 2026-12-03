package br.edu.unasp.granaflow

import br.edu.unasp.granaflow.core.Money
import br.edu.unasp.granaflow.core.Validators
import br.edu.unasp.granaflow.data.local.GoalEntity
import br.edu.unasp.granaflow.data.local.TransactionEntity
import br.edu.unasp.granaflow.data.local.TransactionType
import br.edu.unasp.granaflow.domain.Category
import br.edu.unasp.granaflow.domain.FinanceCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.YearMonth
import java.time.ZoneOffset

class FinanceCalculatorTest {
    private val zone = ZoneOffset.UTC
    private val june = YearMonth.of(2026, 6)
    private val day = june.atDay(10).atStartOfDay(zone).toInstant().toEpochMilli()

    private fun tx(cents: Long, type: TransactionType, category: Category, planned: Boolean = false) =
        TransactionEntity(userId = 1, title = "x", category = category.name, amountCents = cents, type = type, dateMillis = day, planned = planned)

    private val figma = listOf(
        tx(550_000, TransactionType.INCOME, Category.RECEITA),
        tx(72_000, TransactionType.INCOME, Category.RECEITA),
        tx(3_990, TransactionType.EXPENSE, Category.ASSINATURAS),
        tx(28_640, TransactionType.EXPENSE, Category.ALIMENTACAO),
        tx(2_480, TransactionType.EXPENSE, Category.TRANSPORTE),
        tx(1_850, TransactionType.EXPENSE, Category.ALIMENTACAO)
    )

    @Test
    fun monthNetMatchesPrototype() {
        assertEquals(585_040L, FinanceCalculator.net(FinanceCalculator.inMonth(figma, june, zone)))
    }

    @Test
    fun otherMonthIsEmpty() {
        assertTrue(FinanceCalculator.inMonth(figma, june.plusMonths(1), zone).isEmpty())
    }

    @Test
    fun plannedDoesNotAffectBalance() {
        val list = figma + tx(86_000, TransactionType.EXPENSE, Category.CONTAS, planned = true)
        assertEquals(FinanceCalculator.balance(figma), FinanceCalculator.balance(list))
    }

    @Test
    fun expensesGroupedByCategory() {
        val map = FinanceCalculator.expensesByCategory(figma)
        assertEquals(30_490L, map[Category.ALIMENTACAO])
        assertEquals(2_480L, map[Category.TRANSPORTE])
        assertNull(map[Category.RECEITA])
    }

    @Test
    fun goalProgressMatchesPrototype() {
        assertEquals(60, FinanceCalculator.progress(180_000, 300_000))
        assertEquals(53, FinanceCalculator.progress(240_000, 450_000))
        assertEquals(56, FinanceCalculator.progress(560_000, 1_000_000))
        assertEquals(120_000L, FinanceCalculator.remaining(180_000, 300_000))
        assertEquals(100, FinanceCalculator.progress(500, 100))
        assertEquals(0L, FinanceCalculator.remaining(500, 100))
    }

    @Test
    fun totalSavedAndLevel() {
        val goals = listOf(
            GoalEntity(userId = 1, title = "Viagem", icon = "VIAGEM", savedCents = 180_000, targetCents = 300_000, createdAt = 0),
            GoalEntity(userId = 1, title = "Notebook", icon = "NOTEBOOK", savedCents = 240_000, targetCents = 450_000, createdAt = 0),
            GoalEntity(userId = 1, title = "Reserva", icon = "RESERVA", savedCents = 560_000, targetCents = 1_000_000, createdAt = 0)
        )
        val saved = FinanceCalculator.totalSaved(goals)
        assertEquals(980_000L, saved)
        assertEquals(980L, FinanceCalculator.xp(saved))
        assertEquals(8, FinanceCalculator.level(980))
    }

    @Test
    fun percentChangeHandlesZero() {
        assertNull(FinanceCalculator.percentChange(100, 0))
        assertEquals(50.0, FinanceCalculator.percentChange(150, 100)!!, 0.001)
    }

    @Test
    fun yieldUsesAnnualRate() {
        assertEquals(137_500L, FinanceCalculator.yieldAfterYear(1_000_000, BigDecimal("13.75")))
        assertEquals(0L, FinanceCalculator.yieldAfterYear(0, BigDecimal("13.75")))
    }

    @Test
    fun moneyParsing() {
        assertEquals(123_456L, Money.parse("1.234,56"))
        assertEquals(3_990L, Money.parse("39,90"))
        assertEquals(1_050L, Money.parse("10.5"))
        assertEquals(550_000L, Money.parse("R$ 5.500,00"))
        assertNull(Money.parse("0"))
        assertNull(Money.parse("-5"))
        assertNull(Money.parse("abc"))
    }

    @Test
    fun validators() {
        assertTrue(Validators.isEmail("beatriz@email.com"))
        assertFalse(Validators.isEmail("beatriz@"))
        assertFalse(Validators.isPassword("12345"))
        assertTrue(Validators.isPassword("123456"))
    }
}
