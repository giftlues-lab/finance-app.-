// Color.kt — палитра приложения (базовые цвета бренда).
// Здесь объявлены только те цвета, которые используются в Theme.kt
// для построения светлой и тёмной цветовых схем Material 3.
// Остальные роли (secondary, tertiary, error, surfaceVariant и т.д.)
// берутся из дефолтных значений lightColorScheme()/darkColorScheme().
//
// Формат Color(0xAARRGGBB):
//   • 0xFF...... — непрозрачный цвет (alpha = FF);
//   • далее RR GG BB — красный, зелёный, синий компоненты в hex.
// Например, 0xFF2E7D6B = alpha FF, R=2E, G=7D, B=6B — тёмно-бирюзовый.

package com.acetools.finance.ui.theme

import androidx.compose.ui.graphics.Color

// Primary — основной цвет бренда (кнопки, активные элементы, акценты).
// Используется как primary в lightColorScheme и darkColorScheme (см. Theme.kt).
val Primary = Color(0xFF2E7D6B)

// OnPrimary — цвет контента (текста/иконок) поверх Primary.
// Белый — стандартный выбор для тёмного насыщенного primary,
// обеспечивает достаточный контраст.
val OnPrimary = Color(0xFFFFFFFF)

// Surface — фон «поверхностей» в светлой теме (экраны, карточки, диалоги).
// Слегка сероватый оттенок (F7F8F7) вместо чистого белого — мягче для глаз
// и позволяет белому контенту выделяться.
val Surface = Color(0xFFF7F8F7)

// SurfaceDark — фон «поверхностей» в тёмной теме (почти чёрный с лёгким
// зеленоватым оттенком 121413 — в тон брендовому Primary).
val SurfaceDark = Color(0xFF121413)