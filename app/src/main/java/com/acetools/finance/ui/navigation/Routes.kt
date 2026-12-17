// Routes — централизованные маршруты навигации.
// Этап 10: TRANSACTION_NEW стал параметризованным (query-аргументы для предзаполнения).
// transactionNewRoute() — хелпер для построения URL с нужными параметрами.

package com.acetools.finance.ui.navigation

import com.acetools.finance.data.local.entity.TransactionType

object Routes {
    const val HOME = "home"
    const val REPORTS = "reports"
    const val ACCOUNTS = "accounts"
    const val SETTINGS = "settings"

    // Маршрут новой операции с опциональными query-аргументами.
    // Все аргументы nullable + defaultValue = null — можно вызывать без параметров.
    const val TRANSACTION_NEW =
        "transaction_new?accountId={accountId}&categoryId={categoryId}&toAccountId={toAccountId}&type={type}"

    const val ACCOUNT_EDIT = "account_edit/{id}"
    const val CATEGORIES = "categories"
    const val DEBTS = "debts"

    fun accountEditRoute(id: Long = -1L): String = "account_edit/$id"

    // Построить маршрут новой операции с предзаполнением.
    // Пример: transactionNewRoute(accountId = 1, categoryId = 5, type = EXPENSE)
    // → "transaction_new?accountId=1&categoryId=5&type=EXPENSE"
    fun transactionNewRoute(
        accountId: Long? = null,
        categoryId: Long? = null,
        toAccountId: Long? = null,
        type: TransactionType? = null
    ): String {
        val params = buildList {
            if (accountId != null) add("accountId=$accountId")
            if (categoryId != null) add("categoryId=$categoryId")
            if (toAccountId != null) add("toAccountId=$toAccountId")
            if (type != null) add("type=${type.name}")
        }
        return if (params.isEmpty()) "transaction_new"
        else "transaction_new?${params.joinToString("&")}"
    }
}