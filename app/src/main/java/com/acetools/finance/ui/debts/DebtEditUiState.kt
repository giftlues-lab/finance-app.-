package com.acetools.finance.ui.debts

import com.acetools.finance.data.local.entity.AccountEntity
import com.acetools.finance.data.local.entity.DebtType
import java.time.LocalDate

data class DebtEditUiState(
    val visible: Boolean = false,
    val isEdit: Boolean = false,
    val editingId: Long? = null,
    val type: DebtType = DebtType.I_OWE,
    val counterparty: String = "",
    val initialAmountText: String = "",
    val createdAtEpochDay: Long = LocalDate.now().toEpochDay(),
    val dueDateEpochDay: Long? = null,
    val note: String = "",
    val hasPayments: Boolean = false,

    // Этап 9.5: счёт долга и список доступных счетов для выпадающего списка
    val accountId: Long? = null,
    val accounts: List<AccountEntity> = emptyList(),

    val canSave: Boolean = false,
    val saved: Boolean = false,
    val deleted: Boolean = false,
    val showDeleteConfirm: Boolean = false,
    val deleteBlocked: Boolean = false
)