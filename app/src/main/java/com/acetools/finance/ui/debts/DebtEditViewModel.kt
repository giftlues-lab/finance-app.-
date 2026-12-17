// DebtEditViewModel — ViewModel диалога создания/редактирования долга.
// Если у долга уже есть погашения — тип и сумма заблокированы от изменения,
// удаление запрещено.

package com.acetools.finance.ui.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.entity.DebtEntity
import com.acetools.finance.data.local.entity.DebtType
import com.acetools.finance.data.repository.DebtRepository
import com.acetools.finance.ui.components.MoneyParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DebtEditViewModel @Inject constructor(
    private val debtRepository: DebtRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DebtEditUiState())
    val state: StateFlow<DebtEditUiState> = _state.asStateFlow()

    fun openForCreate(type: DebtType) {
        _state.value = DebtEditUiState(visible = true, isEdit = false, type = type)
    }

    fun openForEdit(debtId: Long) {
        viewModelScope.launch {
            val debt = debtRepository.getById(debtId) ?: return@launch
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
                hasPayments = hasPayments,
                canSave = debt.counterparty.isNotBlank()
            )
        }
    }

    fun onTypeChange(type: DebtType) {
        if (_state.value.hasPayments) return
        _state.update { it.copy(type = type) }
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
                        note = s.note.trim().ifEmpty { null }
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
                        note = s.note.trim().ifEmpty { null }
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