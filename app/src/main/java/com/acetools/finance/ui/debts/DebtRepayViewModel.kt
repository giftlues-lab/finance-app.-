// DebtRepayViewModel — ViewModel диалога погашения долга.
// Сумма по умолчанию = остаток. Кнопка «Вернуть всё» ставит сумму = остаток.

package com.acetools.finance.ui.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.entity.DebtPaymentEntity
import com.acetools.finance.data.repository.DebtRepository
import com.acetools.finance.ui.components.MoneyParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class DebtRepayViewModel @Inject constructor(
    private val debtRepository: DebtRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DebtRepayUiState())
    val state: StateFlow<DebtRepayUiState> = _state.asStateFlow()

    fun openForRepay(debtId: Long) {
        viewModelScope.launch {
            val debt = debtRepository.getById(debtId) ?: return@launch
            val totalPaid = debtRepository.getTotalPaid(debtId)
            val remaining = (debt.initialAmount - totalPaid).coerceAtLeast(0L)
            _state.value = DebtRepayUiState(
                visible = true,
                debtId = debtId,
                counterparty = debt.counterparty,
                type = debt.type,
                initialAmountMinor = debt.initialAmount,
                remainingMinor = remaining,
                amountText = MoneyParser.fromMinor(remaining),
                paidAtEpochDay = LocalDate.now().toEpochDay(),
                canSave = remaining > 0
            )
        }
    }

    fun onAmountChange(text: String) {
        val filtered = text.filter { it.isDigit() || it == '.' || it == ',' }
        _state.update { it.copy(amountText = filtered) }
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
        return amount > 0 && amount <= s.remainingMinor
    }

    fun dismiss() { _state.value = DebtRepayUiState() }

    fun save() {
        val s = _state.value
        val amount = MoneyParser.toMinor(s.amountText) ?: return
        val id = s.debtId ?: return
        if (amount <= 0 || amount > s.remainingMinor) return

        viewModelScope.launch {
            val debt = debtRepository.getById(id) ?: return@launch
            debtRepository.repay(
                debt = debt,
                payment = DebtPaymentEntity(
                    debtId = id,
                    amount = amount,
                    paidAt = s.paidAtEpochDay,
                    note = s.note.trim().ifEmpty { null }
                )
            )
            _state.update { it.copy(saved = true) }
        }
    }
}