// AppNavHost — корневой навигационный хост (Navigation Compose).
// Объявляет маршруты и связывает их с composable-экранами.

package com.acetools.finance.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.acetools.finance.ui.home.HomeScreen

// object Routes — централизованное хранилище строковых маршрутов.
object Routes {
    // HOME — стартовый экран
    const val HOME = "home"
}

@Composable
fun AppNavHost() {
    // rememberNavController — переживает рекомпозиции и пересоздание Activity
    val navController = rememberNavController()

    // NavHost — контейнер графа навигации
    NavHost(navController = navController, startDestination = Routes.HOME) {
        // Регистрируем маршрут HOME -> HomeScreen
        composable(Routes.HOME) {
            HomeScreen()
        }
    }
}