// Routes — централизованные маршруты навигации.
// К 4 вкладкам нижней навигации добавлен маршрут новой операции.

package com.acetools.finance.ui.navigation

object Routes {
    const val HOME = "home"
    const val REPORTS = "reports"
    const val ACCOUNTS = "accounts"
    const val SETTINGS = "settings"

    // Новая операция (доход / расход / перевод) — полноэкранный маршрут без нижней навигации
    const val TRANSACTION_NEW = "transaction_new"
}