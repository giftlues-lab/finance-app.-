// MainActivity.kt — единственная Activity, хост всего Compose-UI.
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
// Генерирует Hilt_MainActivity (суперкласс), позволяет внедрять зависимости
// и использовать @HiltViewModel во вложенных composable.
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // onCreate — стандартный жизненный цикл.
    override fun onCreate(savedInstanceState: Bundle?) {
        // Обязательный вызов: восстанавливает состояние после пересоздания.
        super.onCreate(savedInstanceState)

        // Edge-to-edge: контент рисуется под системными барами,
        // отступы применяются внутри Compose (Scaffold и т.п.).
        enableEdgeToEdge()

        // Мост между Activity и Compose: всё внутри лямбды — корневой UI.
        setContent {
            // Тема приложения (светлая/тёмная, dynamic color на Android 12+).
            FinanceTheme {
                // Корневой навигационный хост.
                AppNavHost()
            }
        }
    }
}