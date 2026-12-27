package com.example.ui.characters

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawSphere3D(
    center: Offset,
    radiusX: Float,
    radiusY: Float = radiusX,
    baseColor: Color,
    highlightColor: Color = Color.White.copy(alpha = 0.55f),
    shadowColor: Color = baseColor.darken(0.28f),
) {
    val brush = Brush.radialGradient(
        colors = listOf(highlightColor.blendOver(baseColor, 0.45f), baseColor, shadowColor),
        center = Offset(center.x - radiusX * 0.3f, center.y - radiusY * 0.32f),
        radius = maxOf(radiusX, radiusY) * 1.35f,
    )
    drawOval(
        brush = brush,
        topLeft = Offset(center.x - radiusX, center.y - radiusY),
        size = Size(radiusX * 2f, radiusY * 2f),
    )
}

internal fun DrawScope.drawGlossyEye(
    center: Offset,
    radius: Float,
    isClosed: Boolean,
    isHappy: Boolean = false,
    isStartled: Boolean = false,
    irisColor: Color = Color(0xFF4B2E1A),
) {
    if (isClosed) {
        val path = Path().apply {
            moveTo(center.x - radius * 0.9f, center.y)
            quadraticTo(center.x, center.y + radius * 0.72f, center.x + radius * 0.9f, center.y)
        }
        drawPath(
            path = path,
            color = Color(0xFF332016),
            style = Stroke(width = radius * 0.28f, cap = StrokeCap.Round),
        )
        return
    }
    if (isHappy) {
        val path = Path().apply {
            moveTo(center.x - radius * 0.9f, center.y + radius * 0.2f)
            quadraticTo(center.x, center.y - radius * 0.85f, center.x + radius * 0.9f, center.y + radius * 0.2f)
        }
        drawPath(
            path = path,
            color = Color(0xFF332016),
            style = Stroke(width = radius * 0.32f, cap = StrokeCap.Round),
        )
        return
    }
    // Outer sclera
    drawCircle(color = Color.White, radius = radius * 1.08f, center = center)
    drawCircle(
        color = Color(0xFF2B1C12).copy(alpha = 0.22f),
        radius = radius * 1.08f,
        center = center,
        style = Stroke(width = radius * 0.09f),
    )
    val pupilScale = if (isStartled) 0.56f else 0.74f
    // Iris
    drawCircle(color = irisColor, radius = radius * pupilScale, center = Offset(center.x, center.y + radius * 0.04f))
    // Deep pupil
    drawCircle(color = Color(0xFF17110D), radius = radius * pupilScale * 0.62f, center = Offset(center.x, center.y + radius * 0.04f))
    // Big glossy catchlight
    drawCircle(
        color = Color.White,
        radius = radius * 0.30f,
        center = Offset(center.x - radius * 0.26f, center.y - radius * 0.26f),
    )
    // Tiny sparkle catchlight
    drawCircle(
        color = Color.White.copy(alpha = 0.9f),
        radius = radius * 0.14f,
        center = Offset(center.x + radius * 0.26f, center.y + radius * 0.26f),
    )
}

internal fun DrawScope.drawRosyCheeks(centerX: Float, y: Float, spread: Float, radius: Float) {
    drawOval(
        color = Color(0xFFFF6B9D).copy(alpha = 0.36f),
        topLeft = Offset(centerX - spread - radius, y - radius * 0.65f),
        size = Size(radius * 2f, radius * 1.3f),
    )
    drawOval(
        color = Color(0xFFFF6B9D).copy(alpha = 0.36f),
        topLeft = Offset(centerX + spread - radius, y - radius * 0.65f),
        size = Size(radius * 2f, radius * 1.3f),
    )
}

internal fun DrawScope.drawCuteMouth(
    center: Offset,
    width: Float,
    openAmount: Float,
    isStartled: Boolean = false,
) {
    if (isStartled) {
        drawOval(
            color = Color(0xFF5D1D24),
            topLeft = Offset(center.x - width * 0.35f, center.y - width * 0.28f),
            size = Size(width * 0.7f, width * 0.68f),
        )
        drawOval(
            color = Color(0xFFFF7A8F),
            topLeft = Offset(center.x - width * 0.22f, center.y + width * 0.08f),
            size = Size(width * 0.44f, width * 0.26f),
        )
        return
    }
    if (openAmount > 0.15f) {
        val h = width * (0.28f + 0.55f * openAmount.coerceIn(0f, 1f))
        drawOval(
            color = Color(0xFF5A1A22),
            topLeft = Offset(center.x - width * 0.48f, center.y - h * 0.25f),
            size = Size(width * 0.96f, h),
        )
        // Tongue
        drawOval(
            color = Color(0xFFFF6E87),
            topLeft = Offset(center.x - width * 0.3f, center.y + h * 0.28f),
            size = Size(width * 0.6f, h * 0.42f),
        )
    } else {
        val left = Path().apply {
            moveTo(center.x - width * 0.48f, center.y)
            quadraticTo(center.x - width * 0.24f, center.y + width * 0.36f, center.x, center.y + width * 0.05f)
            quadraticTo(center.x + width * 0.24f, center.y + width * 0.36f, center.x + width * 0.48f, center.y)
        }
        drawPath(
            path = left,
            color = Color(0xFF3E2618),
            style = Stroke(width = width * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

internal fun DrawScope.drawStarShape(center: Offset, radius: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val angle = (-90 + i * 36) * Math.PI / 180.0
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

internal fun DrawScope.drawHeartShape(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + size * 0.6f)
        cubicTo(
            center.x - size * 1.1f, center.y - size * 0.05f,
            center.x - size * 0.6f, center.y - size * 0.9f,
            center.x, center.y - size * 0.25f,
        )
        cubicTo(
            center.x + size * 0.6f, center.y - size * 0.9f,
            center.x + size * 1.1f, center.y - size * 0.05f,
            center.x, center.y + size * 0.6f,
        )
        close()
    }
    drawPath(path, color = color)
}

internal fun DrawScope.drawSimpleFoot(center: Offset, rx: Float, ry: Float, color: Color) {
    drawSphere3D(center, rx, ry, color)
    drawOval(
        color = Color.White.copy(alpha = 0.25f),
        topLeft = Offset(center.x - rx * 0.5f, center.y - ry * 0.65f),
        size = Size(rx * 0.7f, ry * 0.42f),
    )
}

internal fun DrawScope.drawMusicNote(center: Offset, size: Float, color: Color) {
    drawOval(
        color = color,
        topLeft = Offset(center.x - size * 0.45f, center.y),
        size = Size(size * 0.8f, size * 0.58f),
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x + size * 0.18f, center.y - size * 1.2f),
        size = Size(size * 0.22f, size * 1.45f),
        cornerRadius = CornerRadius(size * 0.1f, size * 0.1f),
    )
    val flag = Path().apply {
        moveTo(center.x + size * 0.35f, center.y - size * 1.18f)
        quadraticTo(center.x + size * 1.05f, center.y - size * 0.85f, center.x + size * 0.75f, center.y - size * 0.35f)
    }
    drawPath(flag, color = color, style = Stroke(width = size * 0.22f, cap = StrokeCap.Round))
}

internal fun Color.darken(factor: Float): Color {
    val f = (1f - factor).coerceIn(0f, 1f)
    return Color(red * f, green * f, blue * f, alpha)
}

internal fun Color.lighten(factor: Float): Color {
    val f = factor.coerceIn(0f, 1f)
    return Color(
        red + (1f - red) * f,
        green + (1f - green) * f,
        blue + (1f - blue) * f,
        alpha,
    )
}

private fun Color.blendOver(base: Color, amount: Float): Color {
    val a = amount.coerceIn(0f, 1f)
    return Color(
        red = base.red * (1f - a) + red * a,
        green = base.green * (1f - a) + green * a,
        blue = base.blue * (1f - a) + blue * a,
        alpha = 1f,
    )
}
