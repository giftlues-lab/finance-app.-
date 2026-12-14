// MainActivity — единственная Activity, хост для всего Compose-UI.
// Объявлена в манифесте как LAUNCHER-activity.

package com.acetools.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.acetools.finance.ui.navigation.AppNavHost
import com.acetools.finance.ui.theme.FinanceTheme
import dagger.hilt.android.AndroidEntryPoint

// @AndroidEntryPoint — точка входа Hilt в Activity.
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Режим edge-to-edge: контент под системными барами,
        // отступы применяются через padding в Compose (Scaffold).
        enableEdgeToEdge()

        // Мост Activity -> Compose
        setContent {
            // Обёртка MaterialTheme (цвета + типографика)
            FinanceTheme {
                // Корневой навигационный хост
                AppNavHost()
            }
        }
    }
}