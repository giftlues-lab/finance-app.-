// Projections.kt — вспомогательные модели для DAO.

package com.acetools.finance.data.local.model

import androidx.room.Embedded
import com.acetools.finance.data.local.entity.AccountEntity
import com.acetools.finance.data.local.entity.DebtEntity
import com.acetools.finance.data.local.entity.TransactionType

data class CategoryTotal(val categoryId: Long, val totalAmount: Long)

data class TypeTotal(val type: TransactionType, val totalAmount: Long)

data class DebtWithRemaining(
    @Embedded val debt: DebtEntity,
    val remainingAmount: Long
)

data class AccountWithBalance(
    @Embedded val account: AccountEntity,
    val balance: Long
)