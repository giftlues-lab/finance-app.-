// MoneyParser — парсер и форматтер денег для форм ввода.
// Отличается от MoneyFormatter (там — красивое отображение с валютой и пробелами).

package com.acetools.finance.ui.components

import kotlin.math.abs

object MoneyParser {

    // Парсит строку суммы в минимальные единицы (копейки).
    // Поддерживает: "100", "100.50", "100,50", ".50", "100.", "-100", "-100.50".
    // allowNegative — разрешить минус (для начального баланса счёта).
    // Возвращает null при некорректном вводе.
    fun toMinor(text: String, allowNegative: Boolean = false): Long? {
        val clean = text.trim().replace(" ", "").replace(",", ".")
        if (clean.isEmpty()) return null
        val negative = allowNegative && clean.startsWith("-")
        val body = if (negative) clean.substring(1) else clean
        if (body.isEmpty()) return null
        val parts = body.split(".")
        if (parts.size > 2) return null
        val major = if (parts[0].isEmpty()) 0L else parts[0].toLongOrNull() ?: return null
        val minor = if (parts.size == 2) {
            val frac = parts[1].padEnd(2, '0').take(2)
            if (frac.isEmpty()) 0L else frac.toLongOrNull() ?: return null
        } else 0L
        val result = major * 100 + minor
        return if (negative) -result else result
    }

    // Обратное преобразование: Long → строка (без символа валюты).
    // 0 → "0", 10050 → "100.50", -10050 → "-100.50".
    fun fromMinor(minor: Long): String {
        val negative = minor < 0
        val abs = abs(minor)
        val major = abs / 100
        val frac = (abs % 100).toInt()
        val body = if (frac == 0) major.toString()
        else "$major.${frac.toString().padStart(2, '0')}"
        return if (negative) "-$body" else body
    }
}