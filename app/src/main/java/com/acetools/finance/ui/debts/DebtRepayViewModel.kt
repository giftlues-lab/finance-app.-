// DebtRepayViewModel — ViewModel диалога погашения долга.
// Этап 9.5: добавлен выбор счёта (по умолчанию — счёт долга).

package com.acetools.finance.ui.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.entity.DebtPaymentEntity
import com.acetools.finance.data.repository.AccountRepository
import com.acetools.finance.data.repository.DebtRepository
import com.acetools.finance.ui.components.MoneyParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class DebtRepayViewModel @Inject constructor(
    private val debtRepository: DebtRepository,
    private val accountRepository: AccountRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DebtRepayUiState())
    val state: StateFlow<DebtRepayUiState> = _state.asStateFlow()

    fun openForRepay(debtId: Long) {
        viewModelScope.launch {
            val debt = debtRepository.getById(debtId) ?: return@launch
            val totalPaid = debtRepository.getTotalPaid(debtId)
            val remaining = (debt.initialAmount - totalPaid).coerceAtLeast(0L)
            val accounts = accountRepository.observeActiveAccounts().first()
            _state.value = DebtRepayUiState(
                visible = true,
                debtId = debtId,
                counterparty = debt.counterparty,
                type = debt.type,
                initialAmountMinor = debt.initialAmount,
                remainingMinor = remaining,
                amountText = MoneyParser.fromMinor(remaining),
                paidAtEpochDay = LocalDate.now().toEpochDay(),
                accountId = debt.accountId,
                accounts = accounts,
                canSave = remaining > 0 && debt.accountId != null
            )
        }
    }

    fun onAmountChange(text: String) {
        val filtered = text.filter { it.isDigit() || it == '.' || it == ',' }
        _state.update { it.copy(amountText = filtered) }
        recomputeCanSave()
    }

    fun onAccountSelected(id: Long) {
        _state.update { it.copy(accountId = id) }
        recomputeCanSave()
    }

    fun onDateChange(epochDay: Long) {
        _state.update { it.copy(paidAtEpochDay = epochDay) }
    }

    fun onNoteChange(text: String) {
        _state.update { it.copy(note = text) }
    }

    fun fillAll() {
        _state.update { it.copy(amountText = MoneyParser.fromMinor(it.remainingMinor)) }
        recomputeCanSave()
    }

    private fun recomputeCanSave() {
        _state.update { it.copy(canSave = validate(it)) }
    }

    private fun validate(s: DebtRepayUiState): Boolean {
        val amount = MoneyParser.toMinor(s.amountText) ?: return false
        return amount > 0 && amount <= s.remainingMinor && s.accountId != null
    }

    fun dismiss() { _state.value = DebtRepayUiState() }

    fun save() {
        val s = _state.value
        val amount = MoneyParser.toMinor(s.amountText) ?: return
        val id = s.debtId ?: return
        val accountId = s.accountId ?: return
        if (amount <= 0 || amount > s.remainingMinor) return

        viewModelScope.launch {
            val debt = debtRepository.getById(id) ?: return@launch
            debtRepository.repay(
                debt = debt,
                payment = DebtPaymentEntity(
                    debtId = id,
                    amount = amount,
                    paidAt = s.paidAtEpochDay,
                    note = s.note.trim().ifEmpty { null },
                    accountId = accountId
                )
            )
            _state.update { it.copy(saved = true) }
        }
    }
}