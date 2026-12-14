// Period — перечисление периодов для главной панели и отчётов.
// Метод toDateRange возвращает LongRange (from..to) в epochDay.
// Периоды календарные (не «скользящие»), как в CoinKeeper.

package com.acetools.finance.ui.components

import java.time.LocalDate

enum class Period {
    DAY,
    WEEK,
    MONTH,
    YEAR;

    // Возвращает диапазон epochDay для выбранного периода.
    // today — можно передать в тестах.
    fun toDateRange(today: LocalDate = LocalDate.now()): LongRange {
        val (from, to) = when (this) {
            DAY -> today to today
            WEEK -> {
                // Неделя с понедельника по воскресенье
                val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
                monday to monday.plusDays(6)
            }
            MONTH -> {
                // Календарный месяц: 1-е — последний день
                val first = today.withDayOfMonth(1)
                first to today.withDayOfMonth(today.lengthOfMonth())
            }
            YEAR -> {
                // Календарный год: 1 января — 31 декабря
                val first = today.withDayOfYear(1)
                first to today.withDayOfYear(today.lengthOfYear())
            }
        }
        return from.toEpochDay()..to.toEpochDay()
    }
}