// AccountEntity — таблица счетов.

package com.acetools.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val initialBalance: Long = 0L,
    val currency: String = "RUB",
    val color: Long = 0xFFF2C94C,
    val icon: String = "payments",
    val sortOrder: Int = 0,
    val isArchived: Boolean = false
)