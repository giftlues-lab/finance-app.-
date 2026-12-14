// DebtEntity — таблица долгов (только «я должен» и «мне должны»).
// Долги полностью независимы от счетов и операций:
// создание и погашение долга НЕ меняет баланс счетов и НЕ попадает в Transaction.

package com.acetools.finance.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "debts",
    indices = [Index(value = ["type", "isClosed"])]
)
data class DebtEntity(
    // Автогенерируемый первичный ключ
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    // Тип долга: I_OWE (я должен) или OWED_TO_ME (мне должны)
    val type: DebtType,

    // Контрагент: имя человека/банка/описание (например, «Вася», «Рассрочка Телефон»)
    val counterparty: String,

    // Исходная сумма долга в минимальных единицах
    val initialAmount: Long,

    // Дата возникновения долга в epochDay
    val createdAt: Long,

    // Срок возврата в epochDay (опционально, без уведомлений)
    val dueDate: Long? = null,

    // Заметка
    val note: String? = null,

    // Закрыт ли долг (true, когда остаток = 0)
    val isClosed: Boolean = false
)