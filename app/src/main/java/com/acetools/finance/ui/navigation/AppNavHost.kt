// AppNavHost — корневой навигационный хост.
// Этап 10: HomeScreen получает onCoinDrop — обработка drop монетки.
//   • drop на категорию → transactionNewRoute(accountId, categoryId, type);
//   • drop на счёт → transactionNewRoute(accountId, toAccountId, type = TRANSFER).

package com.acetools.finance.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.acetools.finance.R
import com.acetools.finance.data.local.entity.TransactionType
import com.acetools.finance.ui.accounts.AccountEditScreen
import com.acetools.finance.ui.accounts.AccountsScreen
import com.acetools.finance.ui.categories.CategoriesScreen
import com.acetools.finance.ui.debts.DebtsScreen
import com.acetools.finance.ui.home.DropTarget
import com.acetools.finance.ui.home.HomeScreen
import com.acetools.finance.ui.reports.ReportsScreen
import com.acetools.finance.ui.settings.SettingsScreen
import com.acetools.finance.ui.transaction.TransactionEditScreen
import kotlinx.coroutines.launch

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val mainRoutes = setOf(Routes.HOME, Routes.REPORTS, Routes.ACCOUNTS, Routes.SETTINGS)

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute == null || currentRoute in mainRoutes

    data class DrawerItem(val route: String, val icon: ImageVector, val labelRes: Int)
    val drawerItems = listOf(
        DrawerItem(Routes.HOME, Icons.Rounded.Home, R.string.tab_home),
        DrawerItem(Routes.REPORTS, Icons.Rounded.PieChart, R.string.tab_reports),
        DrawerItem(Routes.ACCOUNTS, Icons.Rounded.AccountBalanceWallet, R.string.tab_accounts),
        DrawerItem(Routes.CATEGORIES, Icons.Rounded.Category, R.string.categories_screen_title),
        DrawerItem(Routes.DEBTS, Icons.Rounded.Handshake, R.string.debts_screen_title),
        DrawerItem(Routes.SETTINGS, Icons.Rounded.Settings, R.string.tab_settings)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                drawerItems.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(stringResource(item.labelRes)) },
                        selected = currentRoute == item.route,
                        icon = { Icon(item.icon, contentDescription = null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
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
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onAddClick = { navController.navigate(Routes.transactionNewRoute()) },
                        onAddAccountClick = { navController.navigate(Routes.accountEditRoute()) },
                        onAccountClick = { id -> navController.navigate(Routes.accountEditRoute(id)) },
                        onDebtsClick = { navController.navigate(Routes.DEBTS) },
                        onCoinDrop = { sourceAccountId, target ->
                            val route = when (target) {
                                is DropTarget.Category -> Routes.transactionNewRoute(
                                    accountId = sourceAccountId,
                                    categoryId = target.category.id,
                                    type = target.type
                                )
                                is DropTarget.Account -> Routes.transactionNewRoute(
                                    accountId = sourceAccountId,
                                    toAccountId = target.account.account.id,
                                    type = TransactionType.TRANSFER
                                )
                            }
                            navController.navigate(route)
                        }
                    )
                }
                composable(Routes.REPORTS) { ReportsScreen() }
                composable(Routes.ACCOUNTS) {
                    AccountsScreen(
                        onAccountClick = { id -> navController.navigate(Routes.accountEditRoute(id)) },
                        onAddClick = { navController.navigate(Routes.accountEditRoute()) }
                    )
                }
                composable(Routes.SETTINGS) { SettingsScreen() }
                composable(
                    route = Routes.TRANSACTION_NEW,
                    arguments = listOf(
                        navArgument("accountId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("categoryId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("toAccountId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("type") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) {
                    TransactionEditScreen(onDone = { navController.popBackStack() })
                }
                composable(
                    route = Routes.ACCOUNT_EDIT,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) {
                    AccountEditScreen(onDone = { navController.popBackStack() })
                }
                composable(Routes.CATEGORIES) {
                    CategoriesScreen(onBack = { navController.popBackStack() })
                }
                composable(Routes.DEBTS) {
                    DebtsScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}