package br.edu.unasp.granaflow.core

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit

object DateUtils {
    val zone: ZoneId get() = ZoneId.systemDefault()

    fun localDateTime(millis: Long): LocalDateTime =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDateTime()

    fun localDate(millis: Long): LocalDate = localDateTime(millis).toLocalDate()

    fun yearMonth(millis: Long): YearMonth = YearMonth.from(localDate(millis))

    fun startOfMonth(month: YearMonth): Long =
        month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()

    fun monthName(month: YearMonth): String =
        month.month.getDisplayName(TextStyle.FULL, Money.locale).replaceFirstChar { it.uppercase() }

    fun monthLabel(month: YearMonth): String =
        if (month.year == YearMonth.now(zone).year) monthName(month) else "${monthName(month)} ${month.year}"

    fun monthShort(millis: Long): String =
        localDate(millis).month.getDisplayName(TextStyle.SHORT, Money.locale).replace(".", "")

    fun dayLabel(millis: Long): String {
        val date = localDate(millis)
        val today = LocalDate.now(zone)
        return when (date) {
            today -> "Hoje"
            today.minusDays(1) -> "Ontem"
            today.plusDays(1) -> "Amanhã"
            else -> "${date.dayOfMonth} ${monthShort(millis)}"
        }
    }

    fun time(millis: Long): String = localDateTime(millis).format(DateTimeFormatter.ofPattern("HH:mm"))

    fun fullDate(millis: Long): String =
        localDate(millis).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

    fun daysUntil(millis: Long): Long = ChronoUnit.DAYS.between(LocalDate.now(zone), localDate(millis))

    fun pickerToMillis(pickerMillis: Long): Long {
        val date = Instant.ofEpochMilli(pickerMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return LocalDateTime.of(date, LocalTime.now(zone).withSecond(0).withNano(0))
            .atZone(zone).toInstant().toEpochMilli()
    }

    fun millisToPicker(millis: Long): Long =
        localDate(millis).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    fun greeting(): String = when (LocalTime.now(zone).hour) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }
}
