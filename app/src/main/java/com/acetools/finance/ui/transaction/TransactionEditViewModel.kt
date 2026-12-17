// TransactionEditViewModel — ViewModel формы новой операции.
// Этап 10: читает предзаполнение из SavedStateHandle (accountId, categoryId,
// toAccountId, type) — приходит из маршрута после drop монетки.
// Также исправлен баг: при смене типа между INCOME и EXPENSE категория сбрасывается
// (раньше сбрасывалась только при переходе в TRANSFER).

package com.acetools.finance.ui.transaction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.entity.AccountEntity
import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.data.local.entity.TransactionEntity
import com.acetools.finance.data.local.entity.TransactionType
import com.acetools.finance.data.repository.AccountRepository
import com.acetools.finance.data.repository.CategoryRepository
import com.acetools.finance.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionEditViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _form = MutableStateFlow(TransactionEditUiState())
    val form: StateFlow<TransactionEditUiState> = _form.asStateFlow()

    // Корневые категории по выбранному типу
    val categories: StateFlow<List<CategoryEntity>> = _form
        .map { it.type }
        .distinctUntilChanged()
        .flatMapLatest { type ->
            when (type) {
                TransactionType.INCOME -> categoryRepository.observeActiveRootsByType(CategoryType.INCOME)
                TransactionType.EXPENSE -> categoryRepository.observeActiveRootsByType(CategoryType.EXPENSE)
                TransactionType.TRANSFER -> flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Подкатегории выбранной корневой категории
    val subcategories: StateFlow<List<CategoryEntity>> = _form
        .map { it.selectedCategoryId }
        .distinctUntilChanged()
        .flatMapLatest { rootId ->
            if (rootId == null) flowOf(emptyList())
            else categoryRepository.observeSubcategories(rootId)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val accounts: StateFlow<List<AccountEntity>> = accountRepository.observeActiveAccounts()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        // --- Предзаполнение из query-аргументов маршрута ---
        val accountId = savedStateHandle.get<String>("accountId")?.toLongOrNull()
        val categoryId = savedStateHandle.get<String>("categoryId")?.toLongOrNull()
        val toAccountId = savedStateHandle.get<String>("toAccountId")?.toLongOrNull()
        val typeName = savedStateHandle.get<String>("type")
        val type = typeName?.let {
            runCatching { TransactionType.valueOf(it) }.getOrNull()
        }

        if (accountId != null || categoryId != null || toAccountId != null || type != null) {
            _form.update {
                it.copy(
                    type = type ?: it.type,
                    selectedAccountId = accountId ?: it.selectedAccountId,
                    selectedCategoryId = categoryId ?: it.selectedCategoryId,
                    selectedToAccountId = toAccountId ?: it.selectedToAccountId
                )
            }
            recomputeCanSave()
        }
    }

    // Смена типа операции.
    // При смене между INCOME ↔ EXPENSE категория сбрасывается (она относится к старому типу).
    // При переходе в TRANSFER категория сбрасывается; поле toAccountId остаётся (если было).
    // При выходе из TRANSFER — toAccountId сбрасывается.
    fun onTypeChange(type: TransactionType) {
        _form.update { current ->
            val typeChanged = current.type != type
            current.copy(
                type = type,
                selectedCategoryId = if (type == TransactionType.TRANSFER || typeChanged) null
                else current.selectedCategoryId,
                selectedSubcategoryId = if (type == TransactionType.TRANSFER || typeChanged) null
                else current.selectedSubcategoryId,
                selectedToAccountId = if (type == TransactionType.TRANSFER) current.selectedToAccountId
                else null,
                saved = false
            )
        }
        recomputeCanSave()
    }

    fun onAmountChange(text: String) {
        val filtered = text.filter { it.isDigit() || it == '.' || it == ',' }
        _form.update { it.copy(amountText = filtered) }
        recomputeCanSave()
    }

    fun onCategorySelected(id: Long) {
        _form.update { it.copy(selectedCategoryId = id, selectedSubcategoryId = null) }
        recomputeCanSave()
    }

    fun onSubcategorySelected(id: Long?) {
        _form.update { it.copy(selectedSubcategoryId = id) }
        recomputeCanSave()
    }

    fun onAccountSelected(id: Long) {
        _form.update { it.copy(selectedAccountId = id) }
        recomputeCanSave()
    }

    fun onToAccountSelected(id: Long) {
        _form.update { it.copy(selectedToAccountId = id) }
        recomputeCanSave()
    }

    fun onDateSelected(epochDay: Long) {
        _form.update { it.copy(dateEpochDay = epochDay) }
    }

    fun onNoteChange(text: String) {
        _form.update { it.copy(note = text) }
    }

    private fun recomputeCanSave() {
        _form.update { it.copy(canSave = validate(it)) }
    }

    private fun validate(s: TransactionEditUiState): Boolean {
        val amount = parseAmountToMinor(s.amountText) ?: return false
        if (amount <= 0) return false
        return when (s.type) {
            TransactionType.INCOME, TransactionType.EXPENSE -> {
                s.selectedAccountId != null && s.selectedCategoryId != null
            }
            TransactionType.TRANSFER -> {
                s.selectedAccountId != null &&
                    s.selectedToAccountId != null &&
                    s.selectedAccountId != s.selectedToAccountId
            }
        }
    }

    fun save() {
        val state = _form.value
        val amount = parseAmountToMinor(state.amountText) ?: return
        if (amount <= 0) return
        val accountId = state.selectedAccountId ?: return

        val categoryId: Long? = when (state.type) {
            TransactionType.INCOME, TransactionType.EXPENSE ->
                state.selectedSubcategoryId ?: state.selectedCategoryId
            TransactionType.TRANSFER -> null
        }
        val toAccountId: Long? = if (state.type == TransactionType.TRANSFER) {
            state.selectedToAccountId
        } else null

        if (state.type == TransactionType.TRANSFER) {
            if (toAccountId == null || toAccountId == accountId) return
        }

        viewModelScope.launch {
            transactionRepository.add(
                TransactionEntity(
                    type = state.type,
                    amount = amount,
                    accountId = accountId,
                    categoryId = categoryId,
                    toAccountId = toAccountId,
                    date = state.dateEpochDay,
                    note = state.note.trim().ifEmpty { null }
                )
            )
            _form.update { it.copy(saved = true) }
        }
    }

    companion object {
        fun parseAmountToMinor(text: String): Long? {
            val clean = text.trim().replace(" ", "").replace(",", ".")
            if (clean.isEmpty()) return null
            val parts = clean.split(".")
            if (parts.size > 2) return null
            val major = if (parts[0].isEmpty()) 0L else parts[0].toLongOrNull() ?: return null
            val minor = if (parts.size == 2) {
                val frac = parts[1].padEnd(2, '0').take(2)
                if (frac.isEmpty()) 0L else frac.toLongOrNull() ?: return null
            } else 0L
            return major * 100 + minor
        }
    }
}