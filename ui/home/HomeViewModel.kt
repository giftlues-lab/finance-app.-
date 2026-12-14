// HomeViewModel — ViewModel главного экрана.
// Подписан на все репозитории, комбинирует потоки данных в HomeUiState.
// При смене периода пересчитывает суммы за период через flatMapLatest.

package com.acetools.finance.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.data.local.entity.DebtType
import com.acetools.finance.data.local.entity.TransactionType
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

    // Выбранный период (по умолчанию — месяц)
    private val selectedPeriod = MutableStateFlow(Period.MONTH)

    // Основной поток состояния экрана
    val uiState: StateFlow<HomeUiState> = selectedPeriod
        .flatMapLatest { period ->
            val range = period.toDateRange()
            val fromDay = range.first
            val toDay = range.last

            // Собираем все источники данных через combine.
            // combine с vararg возвращает Array<Any?> — кастуем по индексам.
            combine(
                accountRepository.observeActiveAccountsWithBalance(),
                categoryRepository.observeByType(CategoryType.INCOME),
                categoryRepository.observeByType(CategoryType.EXPENSE),
                categoryRepository.observeCategoryTotals(TransactionType.INCOME, fromDay, toDay),
                categoryRepository.observeCategoryTotals(TransactionType.EXPENSE, fromDay, toDay),
                transactionRepository.observeIncomeExpenseTotals(fromDay, toDay),
                debtRepository.observeAllWithRemaining()
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val accounts = values[0] as List<com.acetools.finance.data.local.model.AccountWithBalance>
                @Suppress("UNCHECKED_CAST")
                val incomeCats = values[1] as List<com.acetools.finance.data.local.entity.CategoryEntity>
                @Suppress("UNCHECKED_CAST")
                val expenseCats = values[2] as List<com.acetools.finance.data.local.entity.CategoryEntity>
                @Suppress("UNCHECKED_CAST")
                val incomeTotalsList = values[3] as List<com.acetools.finance.data.local.model.CategoryTotal>
                @Suppress("UNCHECKED_CAST")
                val expenseTotalsList = values[4] as List<com.acetools.finance.data.local.model.CategoryTotal>
                @Suppress("UNCHECKED_CAST")
                val totals = values[5] as List<com.acetools.finance.data.local.model.TypeTotal>
                @Suppress("UNCHECKED_CAST")
                val debts = values[6] as List<com.acetools.finance.data.local.model.DebtWithRemaining>

                val incomeForPeriod = totals.find { it.type == TransactionType.INCOME }?.totalAmount ?: 0L
                val expenseForPeriod = totals.find { it.type == TransactionType.EXPENSE }?.totalAmount ?: 0L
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
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.Loading
        )

    // Смена периода из UI
    fun setPeriod(period: Period) {
        selectedPeriod.value = period
    }
}