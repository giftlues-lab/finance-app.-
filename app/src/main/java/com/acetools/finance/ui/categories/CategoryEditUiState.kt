// CategoryEditUiState — состояние диалога создания/редактирования категории.

package com.acetools.finance.ui.categories

import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.entity.CategoryType

data class CategoryEditUiState(
    // Показывать ли диалог
    val visible: Boolean = false,

    // Редактирование или создание
    val isEdit: Boolean = false,

    // ID редактируемой категории (при isEdit = true)
    val editingId: Long? = null,

    // Тип категории (при создании фиксируется кнопкой «+» в секции)
    val type: CategoryType = CategoryType.EXPENSE,

    // Название
    val name: String = "",

    // Родитель (null = корневая)
    val parentId: Long? = null,

    // Иконка (ключ из IconMapper)
    val icon: String = "category",

    // Цвет ARGB
    val color: Long = 0xFF2E7D6B,

    // Доступные корневые категории того же типа (для выпадающего списка «Родитель»)
    // Исключается сама редактируемая категория
    val availableParents: List<CategoryEntity> = emptyList(),

    // Флаг «есть операции» — блокирует смену типа/удаление
    val hasTransactions: Boolean = false,

    // Флаг «есть подкатегории» — блокирует удаление
    val hasChildren: Boolean = false,

    // Можно ли сохранить
    val canSave: Boolean = false,

    // Флаг «сохранено» — UI закрывает диалог
    val saved: Boolean = false,

    // Флаг «удалено»
    val deleted: Boolean = false,

    // Флаг «ошибка удаления» (есть операции или подкатегории)
    val deleteBlocked: Boolean = false,

    // Показывать ли подтверждение удаления
    val showDeleteConfirm: Boolean = false
)