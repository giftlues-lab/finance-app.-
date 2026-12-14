// HomeUiState — состояние главного экрана.
// Sealed-иерархия: Loading / Content.

package com.acetools.finance.ui.home

import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.model.AccountWithBalance
import com.acetools.finance.data.local.model.DebtWithRemaining
import com.acetools.finance.ui.components.Period

sealed interface HomeUiState {

    // Данные ещё загружаются (первый кадр)
    data object Loading : HomeUiState

    // Основное состояние экрана с данными
    data class Content(
        val selectedPeriod: Period,
        val totalBalanceMinor: Long,
        val periodIncomeMinor: Long,
        val periodExpenseMinor: Long,
        val accounts: List<AccountWithBalance>,
        val incomeCategories: List<CategoryEntity>,
        val expenseCategories: List<CategoryEntity>,
        // Суммы по категориям за период: categoryId -> totalAmountMinor
        val incomeTotals: Map<Long, Long>,
        val expenseTotals: Map<Long, Long>,
        // Долги (для плашки)
        val owedToMeMinor: Long,
        val iOweMinor: Long
    ) : HomeUiState
}