// Routes — централизованные маршруты.
// Этап 8: добавлен маршрут CATEGORIES (через гамбургер-меню).

package com.acetools.finance.ui.navigation

object Routes {
    const val HOME = "home"
    const val REPORTS = "reports"
    const val ACCOUNTS = "accounts"
    const val SETTINGS = "settings"
    const val TRANSACTION_NEW = "transaction_new"
    const val ACCOUNT_EDIT = "account_edit/{id}"

    // Управление категориями (доступно из гамбургер-меню на главной)
    const val CATEGORIES = "categories"

    fun accountEditRoute(id: Long = -1L): String = "account_edit/$id"
}