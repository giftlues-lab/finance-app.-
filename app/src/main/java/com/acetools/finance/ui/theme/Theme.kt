// Theme.kt — тема приложения (Material 3).
// Собирает цветовую схему (light / dark / dynamic) + типографику.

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

// Светлая цветовая схема (свои цвета из Color.kt)
private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    background = Surface,
    surface = Surface
)

// Тёмная цветовая схема
private val DarkColors = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    background = SurfaceDark,
    surface = SurfaceDark
)

// @Composable-функция темы.
//   darkTheme — флаг тёмной темы (по умолчанию следует за системой)
//   content   — содержимое, оборачиваемое темой
@Composable
fun FinanceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // На Android 12+ (API 31) — dynamic color (палитра из обоев);
    // на более старых — собственные LightColors / DarkColors.
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}