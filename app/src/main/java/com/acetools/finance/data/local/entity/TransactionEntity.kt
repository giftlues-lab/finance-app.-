package com.acetools.finance.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["toAccountId"],
            onDelete = ForeignKey.SET_NULL
        ),
        // Этап 9.5: FK на долг — при удалении долга его транзакции удаляются каскадно
        ForeignKey(
            entity = DebtEntity::class,
            parentColumns = ["id"],
            childColumns = ["debtId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["accountId"]),
        Index(value = ["categoryId"]),
        Index(value = ["toAccountId"]),
        Index(value = ["date"]),
        Index(value = ["debtId"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: TransactionType,
    val amount: Long,
    val accountId: Long,
    val categoryId: Long? = null,
    val toAccountId: Long? = null,
    val date: Long,
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis(),

    // Этап 9.5: участие в отчётах (доходы/расходы).
    // true  — обычная операция (учитывается в «Доходы/Расходы» и отчётах);
    // false — долговая операция (влияет на баланс счёта, но не на отчёты).
    val affectsReports: Boolean = true,

    // Ссылка на долг (только для долговых операций). При удалении долга — CASCADE.
    val debtId: Long? = null,

    // true — транзакция СОЗДАНИЯ долга (одна на долг);
    // false — транзакция ПОГАШЕНИЯ (их может быть много).
    val isDebtCreation: Boolean = false
)