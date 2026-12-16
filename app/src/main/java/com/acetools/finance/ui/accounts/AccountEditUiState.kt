// AccountEditUiState — состояние формы создания/редактирования счёта.

package com.acetools.finance.ui.accounts

data class AccountEditUiState(
    // Редактирование существующего (true) или создание нового (false)
    val isEdit: Boolean = false,

    // Название счёта
    val name: String = "",

    // Начальный баланс как строка
    val initialBalanceText: String = "0",

    // Ключ иконки (см. IconMapper)
    val icon: String = "payments",

    // Цвет в ARGB
    val color: Long = 0xFFF2C94C,

    // Можно ли сохранить (название не пустое)
    val canSave: Boolean = false,

    // Флаг «сохранено» — UI закрывает экран
    val saved: Boolean = false,

    // Флаг «удалено» — UI закрывает экран
    val deleted: Boolean = false,

    // Флаг «ошибка удаления» (есть операции) — показываем Snackbar
    val deleteError: Boolean = false,

    // Показывать ли диалог подтверждения удаления
    val showDeleteConfirm: Boolean = false
)