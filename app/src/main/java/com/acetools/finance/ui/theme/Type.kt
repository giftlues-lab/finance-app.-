// Type.kt — типографика приложения.
// Пока используется дефолтная Typography из Material 3 без кастомизации.
// Файл участвует в Theme.kt: MaterialTheme(typography = Typography, ...).

package com.acetools.finance.ui.theme

import androidx.compose.material3.Typography

// Typography() — конструктор по умолчанию возвращает стандартные стили Material 3.
// Имя значения совпадает с именем класса — в Kotlin это допустимо.
val Typography = Typography()