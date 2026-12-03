package br.edu.unasp.granaflow.domain

import br.edu.unasp.granaflow.data.local.GoalEntity
import br.edu.unasp.granaflow.data.local.TransactionEntity
import java.time.Instant
import java.time.ZoneId

enum class AchievementKind { RESERVA, FOCO, SEQUENCIA, PRIMEIRO_PASSO, MISSAO_CUMPRIDA }

data class Achievement(
    val kind: AchievementKind,
    val title: String,
    val description: String,
    val unlocked: Boolean
)

object Achievements {
    fun evaluate(
        transactions: List<TransactionEntity>,
        goals: List<GoalEntity>,
        zone: ZoneId
    ): List<Achievement> {
        val realized = transactions.filter { !it.planned }
        val activeDays = realized.map { Instant.ofEpochMilli(it.dateMillis).atZone(zone).toLocalDate() }.distinct().size
        return listOf(
            Achievement(AchievementKind.RESERVA, "Reserva", "Guarde dinheiro em uma missão.", goals.any { it.savedCents > 0 }),
            Achievement(AchievementKind.FOCO, "Foco", "Chegue a 50% de uma missão.", goals.any { FinanceCalculator.progress(it.savedCents, it.targetCents) >= 50 }),
            Achievement(AchievementKind.SEQUENCIA, "Sequência", "Registre movimentações em 7 dias diferentes.", activeDays >= 7),
            Achievement(AchievementKind.PRIMEIRO_PASSO, "Primeiro passo", "Registre sua primeira movimentação.", realized.isNotEmpty()),
            Achievement(AchievementKind.MISSAO_CUMPRIDA, "Missão cumprida", "Conclua uma missão.", goals.any { FinanceCalculator.isCompleted(it) })
        )
    }
}
