// TransactionEntity — таблица финансовых операций.
// Одна таблица для доходов, расходов и переводов:
//   • INCOME   — accountId = счёт зачисления, categoryId != null
//   • EXPENSE  — accountId = счёт списания, categoryId != null
//   • TRANSFER — accountId = счёт-источник, toAccountId = счёт-получатель, categoryId = null
//
// amount всегда положительный (в минимальных единицах), знак определяется по type.

package com.acetools.finance.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        // Счёт операции. При удалении счёта операции удаляются каскадно.
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        ),
        // Категория (nullable — null для переводов).
        // При удалении категории операция остаётся, categoryId становится null.
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        ),
        // Счёт-получатель (только для TRANSFER).
        // При удалении счёта-получателя перевод остаётся с toAccountId = null.
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["toAccountId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["accountId"]),
        Index(value = ["categoryId"]),
        Index(value = ["toAccountId"]),
        Index(value = ["date"])
    ]
)
data class TransactionEntity(
    // Автогенерируемый первичный ключ
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    // Тип операции
    val type: TransactionType,

    // Сумма в минимальных единицах (всегда положительная)
    val amount: Long,

    // Счёт-источник (для дохода — счёт зачисления)
    val accountId: Long,

    // Категория (null для переводов)
    val categoryId: Long? = null,

    // Счёт-получатель (только для переводов)
    val toAccountId: Long? = null,

    // Дата операции в epochDay (LocalDate.toEpochDay()) — без проблем с часовыми поясами
    val date: Long,

    // Комментарий пользователя
    val note: String? = null,

    // Точное время создания в millis — для стабильной сортировки внутри одного дня
    val createdAt: Long = System.currentTimeMillis()
)