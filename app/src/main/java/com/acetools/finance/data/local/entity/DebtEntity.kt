// DebtEntity — таблица долгов.

package com.acetools.finance.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "debts",
    indices = [Index(value = ["type", "isClosed"])]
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
    val isClosed: Boolean = false
)