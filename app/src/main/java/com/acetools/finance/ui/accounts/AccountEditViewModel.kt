// AccountEditViewModel — ViewModel формы создания/редактирования счёта.
// ID счёта берётся из SavedStateHandle (передан через маршрут account_edit/{id}).
// id = -1 → создание; id > 0 → редактирование.

package com.acetools.finance.ui.accounts

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.entity.AccountEntity
import com.acetools.finance.data.repository.AccountRepository
import com.acetools.finance.ui.components.MoneyParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val accountRepository: AccountRepository
) : ViewModel() {

    // ID счёта из маршрута: -1 = новый, > 0 = редактирование
    private val accountId: Long = savedStateHandle.get<Long>("id") ?: -1L
    private val isEdit: Boolean = accountId > 0L

    private val _form = MutableStateFlow(AccountEditUiState(isEdit = isEdit))
    val form: StateFlow<AccountEditUiState> = _form.asStateFlow()

    init {
        if (isEdit) {
            viewModelScope.launch {
                val acc = accountRepository.getById(accountId)
                if (acc != null) {
                    _form.update {
                        it.copy(
                            name = acc.name,
                            initialBalanceText = MoneyParser.fromMinor(acc.initialBalance),
                            icon = acc.icon,
                            color = acc.color,
                            canSave = acc.name.isNotBlank()
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(text: String) {
        _form.update { it.copy(name = text) }
        recomputeCanSave()
    }

    fun onBalanceChange(text: String) {
        // Разрешаем цифры, точку, запятую и минус в начале
        val filtered = buildString {
            text.forEachIndexed { index, ch ->
                if (ch.isDigit() || ch == '.' || ch == ',') append(ch)
                else if (ch == '-' && index == 0) append(ch)
            }
        }
        _form.update { it.copy(initialBalanceText = filtered) }
    }

    fun onIconChange(icon: String) {
        _form.update { it.copy(icon = icon) }
    }

    fun onColorChange(color: Long) {
        _form.update { it.copy(color = color) }
    }

    private fun recomputeCanSave() {
        _form.update { it.copy(canSave = it.name.isNotBlank()) }
    }

    fun save() {
        val state = _form.value
        val name = state.name.trim()
        if (name.isEmpty()) return
        val balance = MoneyParser.toMinor(state.initialBalanceText, allowNegative = true) ?: 0L

        viewModelScope.launch {
            if (isEdit) {
                val existing = accountRepository.getById(accountId) ?: return@launch
                accountRepository.update(
                    existing.copy(
                        name = name,
                        initialBalance = balance,
                        icon = state.icon,
                        color = state.color
                    )
                )
            } else {
                accountRepository.add(
                    AccountEntity(
                        name = name,
                        initialBalance = balance,
                        currency = "RUB",
                        color = state.color,
                        icon = state.icon
                    )
                )
            }
            _form.update { it.copy(saved = true) }
        }
    }

    fun requestDelete() {
        _form.update { it.copy(showDeleteConfirm = true) }
    }

    fun cancelDelete() {
        _form.update { it.copy(showDeleteConfirm = false) }
    }

    fun confirmDelete() {
        if (!isEdit) return
        viewModelScope.launch {
            // Проверяем, есть ли операции (как по accountId, так и по toAccountId для переводов)
            val count = accountRepository.countTransactionsForAccount(accountId)
            if (count > 0) {
                _form.update { it.copy(showDeleteConfirm = false, deleteError = true) }
            } else {
                accountRepository.deleteById(accountId)
                _form.update { it.copy(showDeleteConfirm = false, deleted = true) }
            }
        }
    }

    fun dismissDeleteError() {
        _form.update { it.copy(deleteError = false) }
    }
}