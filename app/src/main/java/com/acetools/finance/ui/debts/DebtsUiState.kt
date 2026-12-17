// DebtsUiState — состояние экрана долгов.
// DebtFilter — фильтр списка (Все / Мне должны / Я должен).

package com.acetools.finance.ui.debts

import com.acetools.finance.data.local.model.DebtWithRemaining

enum class DebtFilter { ALL, OWED_TO_ME, I_OWE }

data class DebtsUiState(
    val filter: DebtFilter = DebtFilter.ALL,
    val owedToMeTotal: Long = 0L,
    val iOweTotal: Long = 0L,
    val activeDebts: List<DebtWithRemaining> = emptyList(),
    val closedDebts: List<DebtWithRemaining> = emptyList()
)