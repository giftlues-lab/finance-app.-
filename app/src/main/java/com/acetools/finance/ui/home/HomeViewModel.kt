// HomeViewModel — ViewModel главного экрана.
// Этап 8: категории на главной — только КОРНЕВЫЕ (observeActiveRootsByType).
// Суммы по корневым — агрегат (родитель + все подкатегории), это считает SQL в CategoryDao.

package com.acetools.finance.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.data.local.entity.DebtType
import com.acetools.finance.data.local.entity.TransactionType
import com.acetools.finance.data.local.model.AccountWithBalance
import com.acetools.finance.data.local.model.CategoryTotal
import com.acetools.finance.data.local.model.DebtWithRemaining
import com.acetools.finance.data.local.model.TypeTotal
import com.acetools.finance.data.repository.AccountRepository
import com.acetools.finance.data.repository.CategoryRepository
import com.acetools.finance.data.repository.DebtRepository
import com.acetools.finance.data.repository.TransactionRepository
import com.acetools.finance.ui.components.Period
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
    transactionRepository: TransactionRepository,
    debtRepository: DebtRepository
) : ViewModel() {

    private val selectedPeriod = MutableStateFlow(Period.MONTH)

    val uiState: StateFlow<HomeUiState> = selectedPeriod
        .flatMapLatest { period ->
            val range = period.toDateRange()
            val fromDay = range.first
            val toDay = range.last

            val accountsAndIncomeCats = combine(
                accountRepository.observeActiveAccountsWithBalance(),
                categoryRepository.observeActiveRootsByType(CategoryType.INCOME)
            ) { accounts, incomeCats -> accounts to incomeCats }

            val expenseCatsAndIncomeTotals = combine(
                categoryRepository.observeActiveRootsByType(CategoryType.EXPENSE),
                categoryRepository.observeCategoryTotals(TransactionType.INCOME, fromDay, toDay)
            ) { expenseCats, incomeTotals -> expenseCats to incomeTotals }

            val expenseTotalsAndTotals = combine(
                categoryRepository.observeCategoryTotals(TransactionType.EXPENSE, fromDay, toDay),
                transactionRepository.observeIncomeExpenseTotals(fromDay, toDay)
            ) { expenseTotals, totals -> expenseTotals to totals }

            val contextAndDebts = combine(
                accountsAndIncomeCats,
                expenseCatsAndIncomeTotals,
                debtRepository.observeAllWithRemaining()
            ) { a, b, debts -> Triple(a, b, debts) }

            combine(contextAndDebts, expenseTotalsAndTotals) { left, right ->
                val accountsAndIncomeCatsPart = left.first
                val expenseCatsAndIncomeTotalsPart = left.second
                val debts = left.third
                val expenseTotalsList = right.first
                val totals = right.second

                val accounts: List<AccountWithBalance> = accountsAndIncomeCatsPart.first
                val incomeCats: List<CategoryEntity> = accountsAndIncomeCatsPart.second
                val expenseCats: List<CategoryEntity> = expenseCatsAndIncomeTotalsPart.first
                val incomeTotalsList: List<CategoryTotal> = expenseCatsAndIncomeTotalsPart.second

                val incomeForPeriod = totals.firstOrNull { it.type == TransactionType.INCOME }?.totalAmount ?: 0L
                val expenseForPeriod = totals.firstOrNull { it.type == TransactionType.EXPENSE }?.totalAmount ?: 0L
                val totalBalance = accounts.sumOf { it.balance }

                val owedToMe = debts
                    .filter { it.debt.type == DebtType.OWED_TO_ME && !it.debt.isClosed }
                    .sumOf { it.remainingAmount }
                val iOwe = debts
                    .filter { it.debt.type == DebtType.I_OWE && !it.debt.isClosed }
                    .sumOf { it.remainingAmount }

                HomeUiState.Content(
                    selectedPeriod = period,
                    totalBalanceMinor = totalBalance,
                    periodIncomeMinor = incomeForPeriod,
                    periodExpenseMinor = expenseForPeriod,
                    accounts = accounts,
                    incomeCategories = incomeCats,
                    expenseCategories = expenseCats,
                    incomeTotals = incomeTotalsList.associate { it.categoryId to it.totalAmount },
                    expenseTotals = expenseTotalsList.associate { it.categoryId to it.totalAmount },
                    owedToMeMinor = owedToMe,
                    iOweMinor = iOwe
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = HomeUiState.Loading
        )

    fun setPeriod(period: Period) {
        selectedPeriod.value = period
    }
}