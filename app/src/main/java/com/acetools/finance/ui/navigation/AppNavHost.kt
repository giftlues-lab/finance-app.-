// AppNavHost — корневой навигационный хост.
// Изменения:
//   • FAB «+» на главной → переход на экран новой операции;
//   • BottomBar и FAB скрываются на маршруте TRANSACTION_NEW;
//   • добавлен маршрут TRANSACTION_NEW → TransactionEditScreen.

package com.acetools.finance.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.acetools.finance.R
import com.acetools.finance.ui.accounts.AccountsScreen
import com.acetools.finance.ui.home.HomeScreen
import com.acetools.finance.ui.reports.ReportsScreen
import com.acetools.finance.ui.settings.SettingsScreen
import com.acetools.finance.ui.transaction.TransactionEditScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    // Маршруты, на которых показывается нижняя навигация
    val mainRoutes = setOf(Routes.HOME, Routes.REPORTS, Routes.ACCOUNTS, Routes.SETTINGS)

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute == null || currentRoute in mainRoutes
    val showFab = currentRoute == Routes.HOME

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
        },
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick = { navController.navigate(Routes.TRANSACTION_NEW) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.home_fab_add)
                    )
                }
            }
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
            composable(Routes.TRANSACTION_NEW) {
                TransactionEditScreen(onDone = { navController.popBackStack() })
            }
        }
    }
}