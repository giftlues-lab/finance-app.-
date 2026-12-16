// CategoryEditViewModel — ViewModel диалога категории.
// Управляет состоянием одного диалога: openForCreate / openForEdit / закрытие.

package com.acetools.finance.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryEditViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CategoryEditUiState())
    val state: StateFlow<CategoryEditUiState> = _state.asStateFlow()

    // Открыть диалог создания категории заданного типа
    fun openForCreate(type: CategoryType) {
        viewModelScope.launch {
            val parents = categoryRepository.getActiveRootsByType(type)
            _state.value = CategoryEditUiState(
                visible = true,
                isEdit = false,
                type = type,
                availableParents = parents,
                canSave = false
            )
        }
    }

    // Открыть диалог редактирования существующей категории
    fun openForEdit(categoryId: Long) {
        viewModelScope.launch {
            val cat = categoryRepository.getById(categoryId) ?: return@launch
            val parents = categoryRepository.getActiveRootsByType(cat.type)
                .filter { it.id != cat.id } // саму себя родителем не назначить
            val hasTx = categoryRepository.countTransactionsForCategory(cat.id) > 0
            val hasChildren = categoryRepository.countSubcategories(cat.id) > 0
            _state.value = CategoryEditUiState(
                visible = true,
                isEdit = true,
                editingId = cat.id,
                type = cat.type,
                name = cat.name,
                parentId = cat.parentId,
                icon = cat.icon,
                color = cat.color,
                availableParents = parents,
                hasTransactions = hasTx,
                hasChildren = hasChildren,
                canSave = cat.name.isNotBlank()
            )
        }
    }

    fun onNameChange(text: String) {
        _state.update { it.copy(name = text, canSave = text.isNotBlank()) }
    }

    fun onParentChange(parentId: Long?) {
        _state.update { it.copy(parentId = parentId) }
    }

    fun onIconChange(icon: String) {
        _state.update { it.copy(icon = icon) }
    }

    fun onColorChange(color: Long) {
        _state.update { it.copy(color = color) }
    }

    // Закрыть диалог без сохранения
    fun dismiss() {
        _state.value = CategoryEditUiState()
    }

    fun save() {
        val s = _state.value
        val name = s.name.trim()
        if (name.isEmpty()) return
        viewModelScope.launch {
            if (s.isEdit && s.editingId != null) {
                val existing = categoryRepository.getById(s.editingId) ?: return@launch
                categoryRepository.update(
                    existing.copy(
                        name = name,
                        parentId = s.parentId,
                        icon = s.icon,
                        color = s.color
                    )
                )
            } else {
                categoryRepository.add(
                    CategoryEntity(
                        name = name,
                        type = s.type,
                        parentId = s.parentId,
                        icon = s.icon,
                        color = s.color
                    )
                )
            }
            _state.update { it.copy(saved = true) }
        }
    }

    fun requestDelete() {
        _state.update { it.copy(showDeleteConfirm = true) }
    }

    fun cancelDelete() {
        _state.update { it.copy(showDeleteConfirm = false) }
    }

    fun confirmDelete() {
        val s = _state.value
        val id = s.editingId ?: return
        viewModelScope.launch {
            // Проверяем: есть ли операции или подкатегории
            val hasTx = categoryRepository.countTransactionsForCategory(id) > 0
            val hasChildren = categoryRepository.countSubcategories(id) > 0
            if (hasTx || hasChildren) {
                _state.update {
                    it.copy(showDeleteConfirm = false, deleteBlocked = true, hasTransactions = hasTx, hasChildren = hasChildren)
                }
            } else {
                categoryRepository.deleteById(id)
                _state.update { it.copy(showDeleteConfirm = false, deleted = true) }
            }
        }
    }

    fun dismissDeleteBlocked() {
        _state.update { it.copy(deleteBlocked = false) }
    }
}