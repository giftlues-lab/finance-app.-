// CoinOverlay — оверлей перетаскиваемой монетки с затухающим шлейфом.
// Рисуется поверх всей сетки главного экрана.
// Шлейф — цепочка полупрозрачных кругов, уменьшающихся и затухающих к «хвосту».
// После отпускания (isDragging = false) шлейф плавно рассеивается за 250 мс.

package com.acetools.finance.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.acetools.finance.ui.home.TrailPoint

@Composable
fun CoinOverlay(
    coinPosition: Offset,
    coinColor: Color,
    trail: List<TrailPoint>,
    isDragging: Boolean,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val trailAlpha = remember { Animatable(1f) }

    // Плавное затухание шлейфа и монетки после отпускания
    LaunchedEffect(isDragging) {
        if (!isDragging) {
            trailAlpha.animateTo(0f, animationSpec = tween(durationMillis = 250))
        } else {
            trailAlpha.snapTo(1f)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val coinRadius = 36.dp.toPx()
        val alphaMul = trailAlpha.value

        // --- Шлейф ---
        if (alphaMul > 0.01f) {
            trail.forEach { point ->
                val p = point.progress.coerceIn(0f, 1f)
                val radius = coinRadius * (0.45f + 0.45f * p)
                val alpha = (0.04f + 0.16f * p) * alphaMul
                drawCircle(
                    color = coinColor.copy(alpha = alpha),
                    radius = radius,
                    center = point.position
                )
            }
        }

        // --- Основная монетка ---
        if (isDragging || alphaMul > 0.01f) {
            val mainAlpha = if (isDragging) 1f else alphaMul

            // Круг цвета счёта
            drawCircle(
                color = coinColor.copy(alpha = mainAlpha),
                radius = coinRadius,
                center = coinPosition
            )
            // Тонкая светлая обводка
            drawCircle(
                color = Color.White.copy(alpha = 0.25f * mainAlpha),
                radius = coinRadius,
                center = coinPosition,
                style = Stroke(width = 1.5.dp.toPx())
            )
            // Символ валюты
            val layout = textMeasurer.measure(
                text = "₽",
                style = TextStyle(
                    color = Color.White.copy(alpha = mainAlpha),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(
                    coinPosition.x - layout.size.width / 2f,
                    coinPosition.y - layout.size.height / 2f
                )
            )
        }
    }
}