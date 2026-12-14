// MoneyFormatter — утилита форматирования денег.
// Деньги храним в минимальных единицах (копейки).
// Формат: "12 450 ₽" для целых сумм, "1 234,56 ₽" если есть копейки.
// Разделитель тысяч — пробел, копейки — через запятую (как в CoinKeeper).

package com.acetools.finance.ui.components

import kotlin.math.abs

object MoneyFormatter {

    // Форматирует сумму в минимальных единицах в строку.
    // amountMinor — например, 1245000L -> "12 450 ₽"
    // currencySymbol — символ валюты (по умолчанию рубль).
    fun format(amountMinor: Long, currencySymbol: String = "₽"): String {
        val sign = if (amountMinor < 0) "-" else ""
        val absValue = abs(amountMinor)
        val major = absValue / 100
        val minor = absValue % 100

        val formattedMajor = withThousands(major)

        return if (minor == 0L) {
            // Целая сумма — копейки не показываем
            "$sign$formattedMajor $currencySymbol"
        } else {
            // Есть копейки — показываем два знака
            val minorStr = minor.toString().padStart(2, '0')
            "$sign$formattedMajor,$minorStr $currencySymbol"
        }
    }

    // Вставляет пробел как разделитель тысяч: 12450 -> "12 450"
    private fun withThousands(value: Long): String {
        val str = value.toString()
        val sb = StringBuilder()
        for (i in str.indices) {
            if (i > 0 && (str.length - i) % 3 == 0) sb.append(' ')
            sb.append(str[i])
        }
        return sb.toString()
    }
}