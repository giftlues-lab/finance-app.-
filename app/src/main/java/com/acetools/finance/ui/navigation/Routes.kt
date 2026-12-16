// Routes — централизованные маршруты навигации.
// Добавлен маршрут account_edit/{id} (id = -1 → создание, id > 0 → редактирование).

package com.acetools.finance.ui.navigation

object Routes {
    const val HOME = "home"
    const val REPORTS = "reports"
    const val ACCOUNTS = "accounts"
    const val SETTINGS = "settings"
    const val TRANSACTION_NEW = "transaction_new"

    // Редактирование/создание счёта
    const val ACCOUNT_EDIT = "account_edit/{id}"

    // Построить маршрут редактирования счёта.
    // По умолчанию id = -1 → создание нового счёта.
    fun accountEditRoute(id: Long = -1L): String = "account_edit/$id"
}