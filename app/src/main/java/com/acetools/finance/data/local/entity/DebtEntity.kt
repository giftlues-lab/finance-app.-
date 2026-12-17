package com.acetools.finance.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "debts",
    foreignKeys = [
        // Этап 9.5: счёт, через который пришли/ушли деньги при создании долга
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["type", "isClosed"]),
        Index(value = ["accountId"])
    ]
)
data class DebtEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: DebtType,
    val counterparty: String,
    val initialAmount: Long,
    val createdAt: Long,
    val dueDate: Long? = null,
    val note: String? = null,
    val isClosed: Boolean = false,

    // Этап 9.5: счёт долга (обязателен при создании через UI)
    val accountId: Long? = null
)