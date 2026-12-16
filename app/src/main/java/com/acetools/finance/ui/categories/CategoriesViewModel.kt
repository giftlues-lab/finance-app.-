// CategoriesViewModel — ViewModel экрана управления категориями.
// Строит дерево «родитель → подкатегории» для обоих типов.

package com.acetools.finance.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class CategoryNode(
    val root: CategoryEntity,
    val children: List<CategoryEntity>
)

data class CategoriesUiState(
    val incomeTree: List<CategoryNode> = emptyList(),
    val expenseTree: List<CategoryNode> = emptyList()
)

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    categoryRepository: CategoryRepository
) : ViewModel() {

    val uiState: StateFlow<CategoriesUiState> = combine(
        categoryRepository.observeActiveRootsByType(CategoryType.INCOME),
        categoryRepository.observeActiveRootsByType(CategoryType.EXPENSE),
        categoryRepository.observeActiveCategories()
    ) { incomeRoots, expenseRoots, all ->
        CategoriesUiState(
            incomeTree = incomeRoots.map { root ->
                CategoryNode(root, all.filter { it.parentId == root.id })
            },
            expenseTree = expenseRoots.map { root ->
                CategoryNode(root, all.filter { it.parentId == root.id })
            }
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, CategoriesUiState())
}