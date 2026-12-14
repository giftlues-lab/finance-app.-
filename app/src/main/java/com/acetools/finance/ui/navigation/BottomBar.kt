// BottomBar — нижняя навигационная панель с 4 вкладками.
// Главная · Отчёты · Счета · Настройки.

package com.acetools.finance.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.acetools.finance.R

@Composable
fun BottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    // Описание одной вкладки
    data class Tab(
        val route: String,
        val icon: ImageVector,
        val labelRes: Int
    )

    val tabs = listOf(
        Tab(Routes.HOME, Icons.Rounded.Home, R.string.tab_home),
        Tab(Routes.REPORTS, Icons.Rounded.PieChart, R.string.tab_reports),
        Tab(Routes.ACCOUNTS, Icons.Rounded.AccountBalanceWallet, R.string.tab_accounts),
        Tab(Routes.SETTINGS, Icons.Rounded.Settings, R.string.tab_settings)
    )

    NavigationBar {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { onNavigate(tab.route) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = stringResource(tab.labelRes)
                    )
                },
                label = { Text(stringResource(tab.labelRes)) }
            )
        }
    }
}