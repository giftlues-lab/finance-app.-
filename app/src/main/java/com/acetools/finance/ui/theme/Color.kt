// Color.kt — палитра приложения (базовые цвета бренда).
// Используется в Theme.kt для построения светлой и тёмной схем Material 3.
// Формат Color(0xAARRGGBB): alpha + R + G + B в hex.

package com.acetools.finance.ui.theme

import androidx.compose.ui.graphics.Color

// Primary — основной цвет бренда (кнопки, акценты).
val Primary = Color(0xFF2E7D6B)

// OnPrimary — цвет текста/иконок поверх Primary (белый для контраста).
val OnPrimary = Color(0xFFFFFFFF)

// Surface — фон поверхностей в светлой теме (слегка сероватый, мягче белого).
val Surface = Color(0xFFF7F8F7)

// SurfaceDark — фон поверхностей в тёмной теме (почти чёрный с зеленоватым оттенком).
val SurfaceDark = Color(0xFF121413)