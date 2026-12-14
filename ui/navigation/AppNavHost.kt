// AppNavHost — корневой навигационный хост.
// Содержит 4 вкладки нижней навигации + общую BottomBar.

package com.acetools.finance.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.acetools.finance.ui.accounts.AccountsScreen
import com.acetools.finance.ui.home.HomeScreen
import com.acetools.finance.ui.reports.ReportsScreen
import com.acetools.finance.ui.settings.SettingsScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            // Текущий маршрут — для подсветки активной вкладки
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            BottomBar(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    // Правильная навигация по табам: сохраняем состояние, не плодим копии
                    navController.navigate(route) {
                        popUpTo(Routes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) { HomeScreen() }
            composable(Routes.REPORTS) { ReportsScreen() }
            composable(Routes.ACCOUNTS) { AccountsScreen() }
            composable(Routes.SETTINGS) { SettingsScreen() }
        }
    }
}