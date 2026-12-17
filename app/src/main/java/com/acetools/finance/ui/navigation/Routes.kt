// Routes — централизованные маршруты.
// Этап 9: добавлен маршрут DEBTS.

package com.acetools.finance.ui.navigation

object Routes {
    const val HOME = "home"
    const val REPORTS = "reports"
    const val ACCOUNTS = "accounts"
    const val SETTINGS = "settings"
    const val TRANSACTION_NEW = "transaction_new"
    const val ACCOUNT_EDIT = "account_edit/{id}"
    const val CATEGORIES = "categories"
    const val DEBTS = "debts"

    fun accountEditRoute(id: Long = -1L): String = "account_edit/$id"
}