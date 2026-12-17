// DebtEditViewModel — ViewModel диалога создания/редактирования долга.
// Этап 9.5: добавлен выбор счёта (обязателен при создании).
// При наличии погашений тип и сумма заблокированы, но счёт менять можно.

package com.acetools.finance.ui.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.entity.DebtEntity
import com.acetools.finance.data.local.entity.DebtType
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
import javax.inject.Inject

@HiltViewModel
class DebtEditViewModel @Inject constructor(
    private val debtRepository: DebtRepository,
    private val accountRepository: AccountRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DebtEditUiState())
    val state: StateFlow<DebtEditUiState> = _state.asStateFlow()

    fun openForCreate(type: DebtType) {
        viewModelScope.launch {
            val accounts = accountRepository.observeActiveAccounts().first()
            _state.value = DebtEditUiState(
                visible = true,
                isEdit = false,
                type = type,
                accounts = accounts,
                accountId = null,
                canSave = false
            )
        }
    }

    fun openForEdit(debtId: Long) {
        viewModelScope.launch {
            val debt = debtRepository.getById(debtId) ?: return@launch
            val accounts = accountRepository.observeActiveAccounts().first()
            val hasPayments = debtRepository.hasPayments(debtId)
            _state.value = DebtEditUiState(
                visible = true,
                isEdit = true,
                editingId = debtId,
                type = debt.type,
                counterparty = debt.counterparty,
                initialAmountText = MoneyParser.fromMinor(debt.initialAmount),
                createdAtEpochDay = debt.createdAt,
                dueDateEpochDay = debt.dueDate,
                note = debt.note ?: "",
                accountId = debt.accountId,
                accounts = accounts,
                hasPayments = hasPayments,
                canSave = debt.counterparty.isNotBlank() && debt.accountId != null
            )
        }
    }

    fun onTypeChange(type: DebtType) {
        if (_state.value.hasPayments) return
        _state.update { it.copy(type = type) }
        recomputeCanSave()
    }

    fun onCounterpartyChange(text: String) {
        _state.update { it.copy(counterparty = text) }
        recomputeCanSave()
    }

    fun onAmountChange(text: String) {
        if (_state.value.hasPayments) return
        val filtered = text.filter { it.isDigit() || it == '.' || it == ',' }
        _state.update { it.copy(initialAmountText = filtered) }
        recomputeCanSave()
    }

    fun onAccountSelected(id: Long) {
        _state.update { it.copy(accountId = id) }
        recomputeCanSave()
    }

    fun onCreatedAtChange(epochDay: Long) {
        _state.update { it.copy(createdAtEpochDay = epochDay) }
    }

    fun onDueDateChange(epochDay: Long?) {
        _state.update { it.copy(dueDateEpochDay = epochDay) }
    }

    fun onNoteChange(text: String) {
        _state.update { it.copy(note = text) }
    }

    private fun recomputeCanSave() {
        _state.update { it.copy(canSave = validate(it)) }
    }

    private fun validate(s: DebtEditUiState): Boolean {
        if (s.counterparty.isBlank()) return false
        if (s.accountId == null) return false
        val amount = MoneyParser.toMinor(s.initialAmountText) ?: return false
        return amount > 0
    }

    fun dismiss() { _state.value = DebtEditUiState() }

    fun save() {
        val s = _state.value
        val amount = MoneyParser.toMinor(s.initialAmountText) ?: return
        if (amount <= 0) return
        val cp = s.counterparty.trim()
        if (cp.isEmpty()) return
        val accountId = s.accountId ?: return

        viewModelScope.launch {
            if (s.isEdit && s.editingId != null) {
                val existing = debtRepository.getById(s.editingId) ?: return@launch
                debtRepository.updateDebt(
                    existing.copy(
                        type = if (s.hasPayments) existing.type else s.type,
                        counterparty = cp,
                        initialAmount = if (s.hasPayments) existing.initialAmount else amount,
                        createdAt = s.createdAtEpochDay,
                        dueDate = s.dueDateEpochDay,
                        note = s.note.trim().ifEmpty { null },
                        accountId = accountId
                    )
                )
            } else {
                debtRepository.addDebt(
                    DebtEntity(
                        type = s.type,
                        counterparty = cp,
                        initialAmount = amount,
                        createdAt = s.createdAtEpochDay,
                        dueDate = s.dueDateEpochDay,
                        note = s.note.trim().ifEmpty { null },
                        accountId = accountId
                    )
                )
            }
            _state.update { it.copy(saved = true) }
        }
    }

    fun requestDelete() { _state.update { it.copy(showDeleteConfirm = true) } }
    fun cancelDelete() { _state.update { it.copy(showDeleteConfirm = false) } }

    fun confirmDelete() {
        val s = _state.value
        val id = s.editingId ?: return
        viewModelScope.launch {
            if (debtRepository.hasPayments(id)) {
                _state.update { it.copy(showDeleteConfirm = false, deleteBlocked = true) }
            } else {
                debtRepository.deleteDebtById(id)
                _state.update { it.copy(showDeleteConfirm = false, deleted = true) }
            }
        }
    }

    fun dismissDeleteBlocked() { _state.update { it.copy(deleteBlocked = false) } }
}