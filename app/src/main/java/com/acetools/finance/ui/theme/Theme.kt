// Theme.kt — тема приложения (Material 3).
// Определяет две цветовые схемы (светлую и тёмную), собирает их в одном
// composable FinanceTheme(), который оборачивает весь UI в MainActivity.
//
// Логика выбора схемы внутри FinanceTheme:
//   1) Android 12+ (API 31, Build.VERSION_CODES.S) — используется dynamic color:
//      система сама подбирает палитру под обои пользователя (light/dark-вариант
//      выбирается по параметру darkTheme);
//   2) Android < 12 — используются собственные схемы LightColors / DarkColors
//      из Color.kt (Primary, OnPrimary, Surface, SurfaceDark).
//
// Типографика берётся из Type.kt (пока дефолтная Material 3).

package com.acetools.finance.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// LightColors — светлая цветовая схема Material 3.
// Заполняем только ключевые роли (primary, onPrimary, background, surface);
// остальные (secondary, tertiary, error, surfaceVariant и т.п.)
// берутся из дефолтов lightColorScheme().
// Значения цветов приходят из Color.kt.
private val LightColors = lightColorScheme(
    primary = Primary,      // основной цвет бренда
    onPrimary = OnPrimary,  // цвет текста/иконок поверх primary
    background = Surface,   // фон экрана
    surface = Surface       // фон карточек/диалогов
)

// DarkColors — тёмная цветовая схема Material 3.
// Аналогично LightColors, но фон/поверхности берутся из SurfaceDark.
// primary/onPrimary оставлены те же — брендовый цвет одинаков в обеих темах.
private val DarkColors = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    background = SurfaceDark,
    surface = SurfaceDark
)

// @Composable — FinanceTheme является composable-функцией, её можно вызывать
// только из другой @Composable-функции (в MainActivity — внутри setContent {}).
//
// Параметры:
//   darkTheme — флаг тёмной темы. По умолчанию берётся из системной настройки
//               через isSystemInDarkTheme() (следует за системной темой устройства).
//               Можно переопределить, например для превью или принудительной темы.
//   content   — дочерний контент (@Composable () -> Unit), оборачиваемый темой.
//               Обычно передаётся в конце: FinanceTheme { AppNavHost() }.
@Composable
fun FinanceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Выбор цветовой схемы:
    //   • на Android 12+ (SDK >= S) — dynamic color: система строит палитру
    //     из обоев пользователя; вариант (light/dark) зависит от darkTheme;
    //   • на более старых версиях — собственные LightColors/DarkColors.
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            // LocalContext.current — доступ к Context внутри @Composable.
            // Нужен dynamic-функциям, чтобы прочитать системную палитру.
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    // MaterialTheme — корневой провайдер темы Material 3.
    // Через CompositionLocal-механизм раздаёт вниз по дереву:
    //   • colorScheme — выбранную палитру (`colors`);
    //   • typography  — типографику (`Typography` из Type.kt);
    //   • shapes      — скругления (здесь — дефолтные Material 3).
    // Все вложенные composable читают тему через MaterialTheme.colorScheme и т.п.
    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}