package com.acetools.finance.ui.debts

import com.acetools.finance.data.local.entity.AccountEntity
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

    // Этап 9.5: счёт для погашения (по умолчанию = счёт долга, можно изменить)
    val accountId: Long? = null,
    val accounts: List<AccountEntity> = emptyList(),

    val canSave: Boolean = false,
    val saved: Boolean = false
)