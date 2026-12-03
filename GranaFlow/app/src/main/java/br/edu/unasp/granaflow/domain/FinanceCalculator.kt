package br.edu.unasp.granaflow.domain

import br.edu.unasp.granaflow.data.local.GoalEntity
import br.edu.unasp.granaflow.data.local.TransactionEntity
import br.edu.unasp.granaflow.data.local.TransactionType
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.abs

object FinanceCalculator {
    const val CENTS_PER_XP = 1_000L
    const val XP_PER_LEVEL = 140L

    fun signed(t: TransactionEntity): Long =
        if (t.type == TransactionType.INCOME) t.amountCents else -t.amountCents

    fun realized(list: List<TransactionEntity>): List<TransactionEntity> = list.filter { !it.planned }

    fun balance(list: List<TransactionEntity>): Long = realized(list).sumOf { signed(it) }

    fun balanceBefore(list: List<TransactionEntity>, millis: Long): Long =
        realized(list).filter { it.dateMillis < millis }.sumOf { signed(it) }

    fun inMonth(list: List<TransactionEntity>, month: YearMonth, zone: ZoneId): List<TransactionEntity> =
        realized(list).filter { YearMonth.from(Instant.ofEpochMilli(it.dateMillis).atZone(zone)) == month }

    fun income(list: List<TransactionEntity>): Long =
        list.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }

    fun expense(list: List<TransactionEntity>): Long =
        list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }

    fun net(list: List<TransactionEntity>): Long = income(list) - expense(list)

    fun expensesByCategory(list: List<TransactionEntity>): Map<Category, Long> =
        list.filter { it.type == TransactionType.EXPENSE }
            .groupBy { Category.from(it.category) }
            .mapValues { entry -> entry.value.sumOf { it.amountCents } }

    fun percentChange(current: Long, previous: Long): Double? =
        if (previous == 0L) null else (current - previous) * 100.0 / abs(previous)

    fun progress(saved: Long, target: Long): Int =
        if (target <= 0) 0 else (saved.coerceAtLeast(0) * 100 / target).coerceIn(0, 100).toInt()

    fun remaining(saved: Long, target: Long): Long = (target - saved).coerceAtLeast(0)

    fun isCompleted(goal: GoalEntity): Boolean = goal.targetCents > 0 && goal.savedCents >= goal.targetCents

    fun totalSaved(goals: List<GoalEntity>): Long = goals.sumOf { it.savedCents.coerceAtLeast(0) }

    fun xp(totalSavedCents: Long): Long = totalSavedCents.coerceAtLeast(0) / CENTS_PER_XP

    fun level(xp: Long): Int = (xp / XP_PER_LEVEL + 1).toInt()

    fun xpToNext(xp: Long): Long = XP_PER_LEVEL - xp % XP_PER_LEVEL

    fun levelProgress(xp: Long): Float = (xp % XP_PER_LEVEL).toFloat() / XP_PER_LEVEL

    fun yieldAfterYear(savedCents: Long, annualPercent: BigDecimal): Long {
        if (savedCents <= 0 || annualPercent.signum() <= 0) return 0
        val rate = annualPercent.divide(BigDecimal(100), MathContext.DECIMAL64)
        return BigDecimal(savedCents).multiply(rate).setScale(0, RoundingMode.HALF_EVEN).toLong()
    }
}
