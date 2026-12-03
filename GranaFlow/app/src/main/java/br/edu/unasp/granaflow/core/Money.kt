package br.edu.unasp.granaflow.core

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object Money {
    val locale: Locale = Locale("pt", "BR")

    private fun clean(text: String) = text.replace('\u00A0', ' ').replace('\u202F', ' ')

    fun format(cents: Long): String =
        clean(NumberFormat.getCurrencyInstance(locale).format(BigDecimal.valueOf(cents, 2)))

    fun formatShort(cents: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(locale)
        formatter.maximumFractionDigits = 0
        formatter.minimumFractionDigits = 0
        return clean(formatter.format(BigDecimal.valueOf(cents, 2)))
    }

    fun formatSigned(cents: Long): String = (if (cents >= 0) "+ " else "- ") + format(abs(cents))

    fun parse(input: String): Long? {
        var text = input.trim()
            .replace("R$", "")
            .replace(" ", "")
            .replace("\u00A0", "")
        if (text.isEmpty()) return null
        if (text.contains(',')) text = text.replace(".", "").replace(',', '.')
        return try {
            val value = BigDecimal(text).setScale(2, RoundingMode.HALF_UP)
            if (value.signum() <= 0) null else value.movePointRight(2).longValueExact()
        } catch (e: Exception) {
            null
        }
    }

    fun toInput(cents: Long): String = BigDecimal.valueOf(cents, 2).toPlainString().replace('.', ',')
}
