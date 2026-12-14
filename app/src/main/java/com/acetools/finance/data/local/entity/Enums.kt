// Enums.kt — перечисления предметной области.
// Хранятся в Room как строки (через Converters.kt) — читаемо в БД и безопасно при миграциях.

package com.acetools.finance.data.local.entity

// Тип операции:
// INCOME   — доход (на счёт)
// EXPENSE  — расход (со счёта)
// TRANSFER — перевод между счетами (не влияет на доходы/расходы в отчётах)
enum class TransactionType {
    INCOME,
    EXPENSE,
    TRANSFER
}

// Тип категории: только доходная или расходная
enum class CategoryType {
    INCOME,
    EXPENSE
}

// Тип долга:
// I_OWE       — я должен (обязательство)
// OWED_TO_ME  — мне должны (актив)
enum class DebtType {
    I_OWE,
    OWED_TO_ME
}