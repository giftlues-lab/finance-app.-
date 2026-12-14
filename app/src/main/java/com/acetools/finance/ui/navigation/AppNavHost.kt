// AppNavHost.kt — корневой навигационный хост приложения (Navigation Compose).
// Сейчас один маршрут HOME. Новые экраны добавляются в DSL-блок NavHost { ... }.

package com.acetools.finance.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.acetools.finance.ui.home.HomeScreen

// Routes — централизованное хранилище строковых маршрутов.
// Защищает от опечаток и упрощает навигацию из разных экранов.
object Routes {
    // HOME — стартовый экран.
    const val HOME = "home"
}

// @Composable — вызывается из MainActivity внутри setContent { FinanceTheme { ... } }.
@Composable
fun AppNavHost() {
    // rememberNavController — создаёт и запоминает контроллер навигации.
    // «Запоминает» => переживает рекомпозиции; состояние восстанавливается системой.
    val navController = rememberNavController()

    // NavHost — контейнер графа навигации.
    // startDestination — маршрут, открываемый при старте графа.
    NavHost(navController = navController, startDestination = Routes.HOME) {
        // Регистрация экрана для маршрута HOME.
        // Когда текущий маршрут == Routes.HOME, отрисуется HomeScreen().
        composable(Routes.HOME) {
            HomeScreen()
        }
    }
}