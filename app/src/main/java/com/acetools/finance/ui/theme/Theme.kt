// Theme.kt — тема приложения (Material 3).
// Определяет светлую и тёмную схемы и собирает их в FinanceTheme().
// Логика выбора:
//   1) Android 12+ (API 31) — dynamic color (палитра под обои пользователя);
//   2) ниже — собственные LightColors / DarkColors из Color.kt.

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

// Светлая цветовая схема. Заданы ключевые роли; остальные — дефолтные Material 3.
private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    background = Surface,
    surface = Surface
)

// Тёмная цветовая схема. primary/onPrimary те же — бренд-цвет одинаков в обеих темах.
private val DarkColors = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    background = SurfaceDark,
    surface = SurfaceDark
)

// @Composable — функция темы, вызывается из другого @Composable.
// Параметры:
//   darkTheme — флаг тёмной темы (по умолчанию следует системной настройке);
//   content   — дочерний контент, оборачиваемый темой.
@Composable
fun FinanceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Выбор схемы: dynamic color на Android 12+, иначе — собственные цвета.
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    // MaterialTheme раздаёт вниз по дереву colorScheme, typography и shapes
    // через CompositionLocal-механизм.
    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}