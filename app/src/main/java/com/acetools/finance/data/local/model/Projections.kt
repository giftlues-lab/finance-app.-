// Projections.kt — вспомогательные модели для результатов SQL-запросов DAO.

package com.acetools.finance.data.local.model

import androidx.room.Embedded
import com.acetools.finance.data.local.entity.AccountEntity
import com.acetools.finance.data.local.entity.DebtEntity
import com.acetools.finance.data.local.entity.TransactionType

// Сумма по категории за период
data class CategoryTotal(
    val categoryId: Long,
    val totalAmount: Long
)

// Итог по типу операции за период (INCOME / EXPENSE)
data class TypeTotal(
    val type: TransactionType,
    val totalAmount: Long
)

// Долг + вычисленный остаток к возврату
data class DebtWithRemaining(
    @Embedded val debt: DebtEntity,
    val remainingAmount: Long
)

// Счёт + вычисленный текущий баланс
// (initial + доходы − расходы + входящие переводы − исходящие переводы)
data class AccountWithBalance(
    @Embedded val account: AccountEntity,
    val balance: Long
)