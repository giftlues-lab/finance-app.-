// DebtRepayUiState — состояние диалога погашения долга.

package com.acetools.finance.ui.debts

import com.acetools.finance.data.local.entity.DebtType
import java.time.LocalDate

data class DebtRepayUiState(
    val visible: Boolean = false,
    val debtId: Long? = null,
    val counterparty: String = "",
    val type: DebtType = DebtType.I_OWE,
    val initialAmountMinor: Long = 0L,
    val remainingMinor: Long = 0L,
    val amountText: String = "",
    val paidAtEpochDay: Long = LocalDate.now().toEpochDay(),
    val note: String = "",
    val canSave: Boolean = false,
    val saved: Boolean = false
)