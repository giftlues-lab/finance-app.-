// MainActivity.kt — единственная Activity в проекте на текущем этапе.
// Она выступает «хостом» для всего Compose-UI: внутри setContent {}
// размещается корневой composable AppNavHost(), который управляет навигацией
// между экранами. Класс объявлен в AndroidManifest.xml как LAUNCHER-activity,
// поэтому запускается по тапу на иконку приложения.

package com.acetools.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.acetools.finance.ui.navigation.AppNavHost
import com.acetools.finance.ui.theme.FinanceTheme
import dagger.hilt.android.AndroidEntryPoint

// @AndroidEntryPoint — точка входа Hilt в Activity.
// Что она делает:
//   • генерирует Hilt_MainActivity (суперкласс), который подменяет реальный класс;
//   • позволяет внедрять зависимости через @Inject в полях/методах этой Activity,
//     а также в ViewModel через @HiltViewModel, получаемых во вложенных composable;
//   • требует, чтобы приложение было помечено @HiltAndroidApp (см. FinanceApp).
// Без этой аннотации Hilt не сможет предоставить зависимости экрану/VM.
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    // onCreate — стандартный жизненный цикл Activity, вызывается при создании.
    // super.onCreate(savedInstanceState) обязателен: восстанавливает состояние
    // Activity после пересоздания (поворот экрана, смена темы и т.п.).
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // enableEdgeToEdge() — включает режим «edge-to-edge»:
        // контент рисуется под системными барами (status bar, navigation bar),
        // а приложение само отвечает за отступы (insets) внутри Compose
        // (через Modifier.systemBarsPadding(), Scaffold и т.п.).
        // Актуально для Android 15+ и рекомендуется для современного UI.
        enableEdgeToEdge()

        // setContent { ... } — мост между Activity и Jetpack Compose.
        // Всё, что находится внутри лямбды, — это корневой composable-контент Activity.
        setContent {
            // FinanceTheme — обёртка MaterialTheme с цветовой схемой проекта
            // (поддержка светлой/тёмной темы, dynamic color на Android 12+).
            // Определена в ui/theme/Theme.kt.
            FinanceTheme {
                // AppNavHost — корневой навигационный хост.
                // Внутри NavHost стартует с Routes.HOME и отрисовывает HomeScreen.
                // Определён в ui/navigation/AppNavHost.kt.
                AppNavHost()
            }
        }
    }
}