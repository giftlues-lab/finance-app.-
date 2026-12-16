// AppNavHost — корневой навигационный хост.
// Изменения (этап 6.5):
//   • убран FAB (перенесён в TopAppBar на HomeScreen);
//   • HomeScreen получает колбэк onAddClick → переход на TRANSACTION_NEW.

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
import com.acetools.finance.ui.transaction.TransactionEditScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    val mainRoutes = setOf(Routes.HOME, Routes.REPORTS, Routes.ACCOUNTS, Routes.SETTINGS)

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute == null || currentRoute in mainRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (currentRoute != route) {
                            navController.navigate(route) {
                                popUpTo(Routes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onAddClick = { navController.navigate(Routes.TRANSACTION_NEW) }
                )
            }
            composable(Routes.REPORTS) { ReportsScreen() }
            composable(Routes.ACCOUNTS) { AccountsScreen() }
            composable(Routes.SETTINGS) { SettingsScreen() }
            composable(Routes.TRANSACTION_NEW) {
                TransactionEditScreen(onDone = { navController.popBackStack() })
            }
        }
    }
}