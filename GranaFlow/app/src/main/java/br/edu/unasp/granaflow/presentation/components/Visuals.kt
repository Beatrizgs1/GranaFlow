package br.edu.unasp.granaflow.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import br.edu.unasp.granaflow.core.DateUtils
import br.edu.unasp.granaflow.data.local.TransactionEntity
import br.edu.unasp.granaflow.data.local.TransactionType
import br.edu.unasp.granaflow.domain.Category
import br.edu.unasp.granaflow.ui.theme.Green700
import br.edu.unasp.granaflow.ui.theme.MintSoft
import br.edu.unasp.granaflow.ui.theme.Orange
import br.edu.unasp.granaflow.ui.theme.OrangeSoft
import br.edu.unasp.granaflow.ui.theme.Sky
import br.edu.unasp.granaflow.ui.theme.SkySoft

fun categoryIcon(category: Category): ImageVector = when (category) {
    Category.ALIMENTACAO -> Icons.Outlined.Restaurant
    Category.LAZER -> Icons.Outlined.SmartDisplay
    Category.TRANSPORTE -> Icons.Outlined.DirectionsCar
    Category.CONTAS -> Icons.Outlined.CreditCard
    Category.INVESTI -> Icons.Outlined.ArrowUpward
    Category.ASSINATURAS -> Icons.Outlined.Subscriptions
    Category.RECEITA -> Icons.Outlined.Work
}

enum class GoalIcon(val icon: ImageVector, val tint: Color, val background: Color) {
    VIAGEM(Icons.AutoMirrored.Outlined.Send, Orange, OrangeSoft),
    NOTEBOOK(Icons.Outlined.Laptop, Sky, SkySoft),
    RESERVA(Icons.Outlined.Shield, Green700, MintSoft),
    CASA(Icons.Outlined.Home, Green700, MintSoft),
    CARRO(Icons.Outlined.DirectionsCar, Sky, SkySoft),
    ESTUDOS(Icons.Outlined.School, Orange, OrangeSoft);

    companion object {
        fun from(key: String): GoalIcon = entries.firstOrNull { it.name == key } ?: RESERVA
    }
}

fun plannedLabel(t: TransactionEntity): String {
    val kind = if (t.type == TransactionType.EXPENSE) "Saída prevista" else "Entrada prevista"
    val days = DateUtils.daysUntil(t.dateMillis)
    val whenText = when {
        days < 0 -> "atrasada há ${-days} ${if (days == -1L) "dia" else "dias"}"
        days == 0L -> "hoje"
        days == 1L -> "amanhã"
        else -> "em $days dias"
    }
    return "$kind · $whenText"
}
