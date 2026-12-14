// Type.kt — типографика приложения (шрифты, размеры, начертания).
// Файл — заготовка: используется дефолтная Typography из Material 3
// без кастомизации. По мере роста проекта сюда можно добавить
// собственные TextStyle для заголовков, body, label и т.д.
// (например, подключив кастомный шрифт через FontFamily).
//
// Файл участвует в Theme.kt: MaterialTheme(typography = Typography, ...).

package com.acetools.finance.ui.theme

import androidx.compose.material3.Typography

// Typography — набор текстовых стилей Material 3
// (displayLarge, headlineMedium, bodyLarge, labelSmall и т.д.).
// Конструктор по умолчанию Typography() возвращает стандартные
// Material 3-стили (Roboto на Android) — этого достаточно на старте.
// Имя `val Typography` совпадает с именем класса Typography;
// в Kotlin это допустимо: здесь создаётся значение, а в Theme.kt
// оно передаётся в параметр typography = Typography.
val Typography = Typography()