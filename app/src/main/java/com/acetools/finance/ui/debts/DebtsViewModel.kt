// DebtsViewModel — ViewModel экрана долгов.
// Комбинирует фильтр и общий поток долгов из репозитория.

package com.acetools.finance.ui.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.entity.DebtType
import com.acetools.finance.data.repository.DebtRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DebtsViewModel @Inject constructor(
    debtRepository: DebtRepository
) : ViewModel() {

    private val filter = MutableStateFlow(DebtFilter.ALL)

    val uiState: StateFlow<DebtsUiState> = combine(
        filter,
        debtRepository.observeAllWithRemaining()
    ) { f, debts ->
        val active = debts.filter { !it.debt.isClosed }
        val owedToMeTotal = active.filter { it.debt.type == DebtType.OWED_TO_ME }.sumOf { it.remainingAmount }
        val iOweTotal = active.filter { it.debt.type == DebtType.I_OWE }.sumOf { it.remainingAmount }

        val filtered = when (f) {
            DebtFilter.ALL -> debts
            DebtFilter.OWED_TO_ME -> debts.filter { it.debt.type == DebtType.OWED_TO_ME }
            DebtFilter.I_OWE -> debts.filter { it.debt.type == DebtType.I_OWE }
        }

        DebtsUiState(
            filter = f,
            owedToMeTotal = owedToMeTotal,
            iOweTotal = iOweTotal,
            activeDebts = filtered.filter { !it.debt.isClosed },
            closedDebts = filtered.filter { it.debt.isClosed }
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DebtsUiState())

    fun setFilter(f: DebtFilter) { filter.value = f }
}