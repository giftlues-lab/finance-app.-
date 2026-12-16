// TransactionEditUiState — состояние формы новой операции.
// Этап 8: добавлено поле selectedSubcategoryId (опциональное для INCOME/EXPENSE).

package com.acetools.finance.ui.transaction

import com.acetools.finance.data.local.entity.TransactionType
import java.time.LocalDate

data class TransactionEditUiState(
    val type: TransactionType = TransactionType.EXPENSE,
    val amountText: String = "",
    val selectedCategoryId: Long? = null,
    // Подкатегория (опционально). null = операция на корневой категории.
    val selectedSubcategoryId: Long? = null,
    val selectedAccountId: Long? = null,
    val selectedToAccountId: Long? = null,
    val dateEpochDay: Long = LocalDate.now().toEpochDay(),
    val note: String = "",
    val canSave: Boolean = false,
    val saved: Boolean = false
)