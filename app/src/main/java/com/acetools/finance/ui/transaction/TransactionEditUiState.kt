// TransactionEditUiState — состояние формы новой операции.

package com.acetools.finance.ui.transaction

import com.acetools.finance.data.local.entity.TransactionType
import java.time.LocalDate

data class TransactionEditUiState(
    // Тип операции (по умолчанию — расход)
    val type: TransactionType = TransactionType.EXPENSE,

    // Введённая сумма как строка (парсится в копейки в ViewModel)
    val amountText: String = "",

    // Выбранная категория (для INCOME/EXPENSE)
    val selectedCategoryId: Long? = null,

    // Счёт-источник (для INCOME — счёт зачисления; для TRANSFER — счёт списания)
    val selectedAccountId: Long? = null,

    // Счёт-получатель (только для TRANSFER)
    val selectedToAccountId: Long? = null,

    // Дата операции в epochDay (по умолчанию — сегодня)
    val dateEpochDay: Long = LocalDate.now().toEpochDay(),

    // Комментарий
    val note: String = "",

    // Флаг «можно сохранить» — вычисляется ViewModel'ю
    val canSave: Boolean = false,

    // Флаг «операция сохранена» — UI по нему закрывает экран
    val saved: Boolean = false
)