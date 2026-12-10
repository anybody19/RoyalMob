package com.royal.pokerclub.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class RoyalNavigationIconType { HOME, TOURNAMENTS, RESULTS, RATING, PROFILE, ADMIN, CLOCK, NEWS }

@Composable
fun RoyalNavigationIcon(type: RoyalNavigationIconType, tint: Color, modifier: Modifier = Modifier, size: Dp = 28.dp) {
    Canvas(modifier.size(size)) {
        val stroke = this.size.minDimension * 0.085f
        val style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height
        when (type) {
            RoyalNavigationIconType.HOME -> {
                val path = Path().apply {
                    moveTo(w * 0.12f, h * 0.46f)
                    lineTo(w * 0.5f, h * 0.14f)
                    lineTo(w * 0.88f, h * 0.46f)
                    lineTo(w * 0.88f, h * 0.88f)
                    lineTo(w * 0.60f, h * 0.88f)
                    lineTo(w * 0.60f, h * 0.64f)
                    lineTo(w * 0.40f, h * 0.64f)
                    lineTo(w * 0.40f, h * 0.88f)
                    lineTo(w * 0.12f, h * 0.88f)
                    close()
                }
                drawPath(path, tint, style = style)
            }
            RoyalNavigationIconType.TOURNAMENTS -> {
                val path = Path().apply {
                    moveTo(w * 0.20f, h * 0.30f)
                    lineTo(w * 0.80f, h * 0.30f)
                    lineTo(w * 0.80f, h * 0.86f)
                    lineTo(w * 0.20f, h * 0.86f)
                    close()
                    moveTo(w * 0.20f, h * 0.47f)
                    lineTo(w * 0.80f, h * 0.47f)
                    moveTo(w * 0.34f, h * 0.15f)
                    lineTo(w * 0.34f, h * 0.38f)
                    moveTo(w * 0.66f, h * 0.15f)
                    lineTo(w * 0.66f, h * 0.38f)
                }
                drawPath(path, tint, style = style)
            }
            RoyalNavigationIconType.RESULTS -> {
                val path = Path().apply {
                    moveTo(w * 0.25f, h * 0.18f)
                    lineTo(w * 0.75f, h * 0.18f)
                    lineTo(w * 0.70f, h * 0.56f)
                    quadraticTo(w * 0.50f, h * 0.76f, w * 0.30f, h * 0.56f)
                    close()
                    moveTo(w * 0.25f, h * 0.25f)
                    lineTo(w * 0.12f, h * 0.25f)
                    lineTo(w * 0.15f, h * 0.45f)
                    quadraticTo(w * 0.20f, h * 0.58f, w * 0.34f, h * 0.59f)
                    moveTo(w * 0.75f, h * 0.25f)
                    lineTo(w * 0.88f, h * 0.25f)
                    lineTo(w * 0.85f, h * 0.45f)
                    quadraticTo(w * 0.80f, h * 0.58f, w * 0.66f, h * 0.59f)
                    moveTo(w * 0.50f, h * 0.72f)
                    lineTo(w * 0.50f, h * 0.86f)
                    moveTo(w * 0.34f, h * 0.88f)
                    lineTo(w * 0.66f, h * 0.88f)
                }
                drawPath(path, tint, style = style)
            }
            RoyalNavigationIconType.RATING -> {
                val path = Path().apply {
                    moveTo(w * 0.15f, h * 0.87f)
                    lineTo(w * 0.15f, h * 0.62f)
                    lineTo(w * 0.34f, h * 0.62f)
                    lineTo(w * 0.34f, h * 0.87f)
                    moveTo(w * 0.42f, h * 0.87f)
                    lineTo(w * 0.42f, h * 0.40f)
                    lineTo(w * 0.60f, h * 0.40f)
                    lineTo(w * 0.60f, h * 0.87f)
                    moveTo(w * 0.68f, h * 0.87f)
                    lineTo(w * 0.68f, h * 0.17f)
                    lineTo(w * 0.86f, h * 0.17f)
                    lineTo(w * 0.86f, h * 0.87f)
                    moveTo(w * 0.10f, h * 0.88f)
                    lineTo(w * 0.91f, h * 0.88f)
                }
                drawPath(path, tint, style = style)
            }
            RoyalNavigationIconType.PROFILE -> {
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.5f, h * 0.30f), style = style)
                val path = Path().apply {
                    moveTo(w * 0.17f, h * 0.86f)
                    quadraticTo(w * 0.18f, h * 0.57f, w * 0.50f, h * 0.57f)
                    quadraticTo(w * 0.82f, h * 0.57f, w * 0.83f, h * 0.86f)
                    close()
                }
                drawPath(path, tint, style = style)
            }
            RoyalNavigationIconType.ADMIN -> {
                val path = Path().apply {
                    moveTo(w * 0.11f, h * 0.28f)
                    lineTo(w * 0.28f, h * 0.45f)
                    lineTo(w * 0.39f, h * 0.25f)
                    lineTo(w * 0.50f, h * 0.44f)
                    lineTo(w * 0.62f, h * 0.25f)
                    lineTo(w * 0.73f, h * 0.45f)
                    lineTo(w * 0.90f, h * 0.28f)
                    lineTo(w * 0.82f, h * 0.72f)
                    lineTo(w * 0.18f, h * 0.72f)
                    close()
                    moveTo(w * 0.20f, h * 0.83f)
                    lineTo(w * 0.80f, h * 0.83f)
                    moveTo(w * 0.17f, h * 0.92f)
                    lineTo(w * 0.83f, h * 0.92f)
                }
                drawPath(path, tint, style = style)
                listOf(Offset(w * 0.11f, h * 0.22f), Offset(w * 0.39f, h * 0.19f), Offset(w * 0.62f, h * 0.19f), Offset(w * 0.90f, h * 0.22f)).forEach {
                    drawCircle(tint, radius = stroke * 0.72f, center = it)
                }
            }
            RoyalNavigationIconType.NEWS -> {
                val path = Path().apply {
                    moveTo(w * 0.18f, h * 0.16f)
                    lineTo(w * 0.82f, h * 0.16f)
                    lineTo(w * 0.82f, h * 0.74f)
                    lineTo(w * 0.58f, h * 0.74f)
                    lineTo(w * 0.40f, h * 0.90f)
                    lineTo(w * 0.40f, h * 0.74f)
                    lineTo(w * 0.18f, h * 0.74f)
                    close()
                    moveTo(w * 0.30f, h * 0.36f)
                    lineTo(w * 0.70f, h * 0.36f)
                    moveTo(w * 0.30f, h * 0.52f)
                    lineTo(w * 0.61f, h * 0.52f)
                }
                drawPath(path, tint, style = style)
            }
            RoyalNavigationIconType.CLOCK -> {
                drawCircle(tint, radius = w * 0.37f, center = Offset(w * 0.5f, h * 0.5f), style = style)
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.29f)
                    lineTo(w * 0.5f, h * 0.52f)
                    lineTo(w * 0.68f, h * 0.62f)
                }
                drawPath(path, tint, style = style)
            }
        }
    }
}
