// DebtPaymentEntity — таблица погашений долга (частичных и полных).
// Остаток долга = DebtEntity.initialAmount - SUM(DebtPaymentEntity.amount).

package com.acetools.finance.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "debt_payments",
    foreignKeys = [
        // Платёж привязан к долгу; при удалении долга удаляется каскадно.
        ForeignKey(
            entity = DebtEntity::class,
            parentColumns = ["id"],
            childColumns = ["debtId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["debtId"])]
)
data class DebtPaymentEntity(
    // Автогенерируемый первичный ключ
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    // ID долга, к которому относится платёж
    val debtId: Long,

    // Сумма платежа в минимальных единицах
    val amount: Long,

    // Дата платежа в epochDay
    val paidAt: Long,

    // Заметка к платежу
    val note: String? = null
)