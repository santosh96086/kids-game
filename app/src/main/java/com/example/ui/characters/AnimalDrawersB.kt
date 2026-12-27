package com.example.ui.characters

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

internal fun DrawScope.drawTiger(cx: Float, cy: Float, u: Float, f: FaceState) {
    val orange = Color(0xFFFF7A1A)
    val stripe = Color(0xFF2B1C14)
    val cream = Color(0xFFFFF4E0)

    // Tail with stripes
    val tail = Path().apply {
        moveTo(cx + u * 0.22f, cy + u * 0.34f)
        quadraticTo(cx + u * 0.50f, cy + u * 0.22f, cx + u * (0.48f + f.tailWag * 0.12f), cy - u * 0.02f)
    }
    drawPath(tail, orange, style = Stroke(width = u * 0.085f, cap = StrokeCap.Round))

    // Body
    drawSphere3D(Offset(cx, cy + u * 0.25f), u * 0.30f, u * 0.27f, orange)
    drawSphere3D(Offset(cx, cy + u * 0.28f), u * 0.18f, u * 0.19f, cream)
    drawSimpleFoot(Offset(cx - u * 0.18f, cy + u * 0.48f), u * 0.11f, u * 0.08f, orange)
    drawSimpleFoot(Offset(cx + u * 0.18f, cy + u * 0.48f), u * 0.11f, u * 0.08f, orange)
    drawSimpleFoot(Offset(cx - u * 0.28f, cy + u * (0.14f - f.armWave * 0.07f)), u * 0.09f, u * 0.08f, orange)
    drawSimpleFoot(Offset(cx + u * 0.28f, cy + u * (0.14f + f.armWave * 0.07f)), u * 0.09f, u * 0.08f, orange)

    // Ears
    drawSphere3D(Offset(cx - u * 0.24f, cy - u * 0.33f), u * 0.095f, u * 0.095f, stripe)
    drawSphere3D(Offset(cx - u * 0.24f, cy - u * 0.33f), u * 0.055f, u * 0.055f, cream)
    drawSphere3D(Offset(cx + u * 0.24f, cy - u * 0.33f), u * 0.095f, u * 0.095f, stripe)
    drawSphere3D(Offset(cx + u * 0.24f, cy - u * 0.33f), u * 0.055f, u * 0.055f, cream)

    // Head + cheek fluff
    drawSphere3D(Offset(cx - u * 0.17f, cy - u * 0.05f), u * 0.13f, u * 0.10f, cream)
    drawSphere3D(Offset(cx + u * 0.17f, cy - u * 0.05f), u * 0.13f, u * 0.10f, cream)
    drawSphere3D(Offset(cx, cy - u * 0.12f), u * 0.27f, u * 0.24f, orange)

    // Bold tiger stripes
    drawLine(stripe, Offset(cx, cy - u * 0.34f), Offset(cx, cy - u * 0.24f), strokeWidth = u * 0.036f, cap = StrokeCap.Round)
    for (dir in listOf(-1f, 1f)) {
        drawLine(stripe, Offset(cx + dir * u * 0.25f, cy - u * 0.16f), Offset(cx + dir * u * 0.17f, cy - u * 0.16f), strokeWidth = u * 0.034f, cap = StrokeCap.Round)
        drawLine(stripe, Offset(cx + dir * u * 0.25f, cy - u * 0.08f), Offset(cx + dir * u * 0.18f, cy - u * 0.09f), strokeWidth = u * 0.032f, cap = StrokeCap.Round)
        drawLine(stripe, Offset(cx + dir * u * 0.09f, cy - u * 0.32f), Offset(cx + dir * u * 0.05f, cy - u * 0.24f), strokeWidth = u * 0.030f, cap = StrokeCap.Round)
    }

    drawSphere3D(Offset(cx, cy - u * 0.02f), u * 0.11f, u * 0.08f, cream)
    drawGlossyEye(Offset(cx - u * 0.11f, cy - u * 0.15f), u * 0.070f, f.blink || f.sleeping, f.happy, f.startled, Color(0xFFD9820B))
    drawGlossyEye(Offset(cx + u * 0.11f, cy - u * 0.15f), u * 0.070f, f.blink || f.sleeping, f.happy, f.startled, Color(0xFFD9820B))
    drawSphere3D(Offset(cx, cy - u * 0.06f), u * 0.048f, u * 0.035f, Color(0xFF422114))
    drawCuteMouth(Offset(cx, cy + u * 0.01f), u * 0.18f, f.mouthOpen, f.startled)
}

internal fun DrawScope.drawZebra(cx: Float, cy: Float, u: Float, f: FaceState) {
    val white = Color(0xFFFDFCFB)
    val black = Color(0xFF262D38)

    // Mohawk mane
    for (i in -2..2) {
        drawSphere3D(Offset(cx + i * u * 0.05f, cy - u * (0.37f - kotlin.math.abs(i) * 0.02f)), u * 0.035f, u * 0.075f, if (i % 2 == 0) black else white)
    }

    // Body + stripes
    drawSphere3D(Offset(cx, cy + u * 0.25f), u * 0.28f, u * 0.27f, white)
    for (dy in listOf(0.16f, 0.27f, 0.37f)) {
        drawLine(black, Offset(cx - u * 0.24f, cy + u * dy), Offset(cx - u * 0.08f, cy + u * (dy + 0.03f)), strokeWidth = u * 0.045f, cap = StrokeCap.Round)
        drawLine(black, Offset(cx + u * 0.24f, cy + u * dy), Offset(cx + u * 0.08f, cy + u * (dy + 0.03f)), strokeWidth = u * 0.045f, cap = StrokeCap.Round)
    }

    // Hooves
    drawSimpleFoot(Offset(cx - u * 0.15f, cy + u * 0.49f), u * 0.095f, u * 0.07f, black)
    drawSimpleFoot(Offset(cx + u * 0.15f, cy + u * 0.49f), u * 0.095f, u * 0.07f, black)

    // Ears
    drawSphere3D(Offset(cx - u * 0.18f, cy - u * 0.36f), u * 0.065f, u * 0.12f, white)
    drawSphere3D(Offset(cx + u * 0.18f, cy - u * 0.36f), u * 0.065f, u * 0.12f, white)

    // Head + stripes
    drawSphere3D(Offset(cx, cy - u * 0.12f), u * 0.24f, u * 0.27f, white)
    for (dir in listOf(-1f, 1f)) {
        drawLine(black, Offset(cx + dir * u * 0.22f, cy - u * 0.22f), Offset(cx + dir * u * 0.08f, cy - u * 0.25f), strokeWidth = u * 0.04f, cap = StrokeCap.Round)
        drawLine(black, Offset(cx + dir * u * 0.22f, cy - u * 0.12f), Offset(cx + dir * u * 0.14f, cy - u * 0.13f), strokeWidth = u * 0.036f, cap = StrokeCap.Round)
    }

    drawGlossyEye(Offset(cx - u * 0.10f, cy - u * 0.15f), u * 0.066f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.10f, cy - u * 0.15f), u * 0.066f, f.blink || f.sleeping, f.happy, f.startled)
    drawSphere3D(Offset(cx, cy + u * 0.02f), u * 0.15f, u * 0.10f, black)
    drawCircle(Color(0xFF94A3B8), u * 0.022f, Offset(cx - u * 0.055f, cy + u * 0.0f))
    drawCircle(Color(0xFF94A3B8), u * 0.022f, Offset(cx + u * 0.055f, cy + u * 0.0f))
    drawCuteMouth(Offset(cx, cy + u * 0.06f), u * 0.14f, f.mouthOpen, f.startled)
}

internal fun DrawScope.drawCamel(cx: Float, cy: Float, u: Float, f: FaceState) {
    val sand = Color(0xFFE5A44D)
    val cream = Color(0xFFFFECC8)
    val hump = Color(0xFFC9822D)

    // Back hump peeking behind neck
    drawSphere3D(Offset(cx + u * 0.14f, cy + u * 0.02f), u * 0.18f, u * 0.20f, hump)
    // Body
    drawSphere3D(Offset(cx, cy + u * 0.26f), u * 0.31f, u * 0.25f, sand)
    drawSphere3D(Offset(cx, cy + u * 0.30f), u * 0.18f, u * 0.15f, cream)
    // Legs
    drawSimpleFoot(Offset(cx - u * 0.18f, cy + u * 0.49f), u * 0.095f, u * 0.075f, hump)
    drawSimpleFoot(Offset(cx + u * 0.18f, cy + u * 0.49f), u * 0.095f, u * 0.075f, hump)
    // Friendly long neck
    drawSphere3D(Offset(cx - u * 0.06f, cy + u * 0.04f), u * 0.13f, u * 0.24f, sand)
    // Small rounded ears
    drawSphere3D(Offset(cx - u * 0.23f, cy - u * 0.30f), u * 0.065f, u * 0.065f, sand)
    drawSphere3D(Offset(cx + u * 0.13f, cy - u * 0.30f), u * 0.065f, u * 0.065f, sand)
    // Head
    drawSphere3D(Offset(cx - u * 0.05f, cy - u * 0.16f), u * 0.23f, u * 0.21f, sand)
    drawSphere3D(Offset(cx - u * 0.05f, cy - u * 0.04f), u * 0.16f, u * 0.10f, cream)

    drawGlossyEye(Offset(cx - u * 0.14f, cy - u * 0.18f), u * 0.066f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.04f, cy - u * 0.18f), u * 0.066f, f.blink || f.sleeping, f.happy, f.startled)
    drawRosyCheeks(cx - u * 0.05f, cy - u * 0.09f, u * 0.15f, u * 0.045f)
    drawCircle(Color(0xFF5D3A1A), u * 0.022f, Offset(cx - u * 0.10f, cy - u * 0.06f))
    drawCircle(Color(0xFF5D3A1A), u * 0.022f, Offset(cx + u * 0.0f, cy - u * 0.06f))
    drawCuteMouth(Offset(cx - u * 0.05f, cy + u * 0.0f), u * 0.15f, f.mouthOpen, f.startled)
}

internal fun DrawScope.drawRabbit(cx: Float, cy: Float, u: Float, f: FaceState) {
    val white = Color(0xFFFFFCFA)
    val pink = Color(0xFFFFA5BC)

    // Fluffy cotton tail peeking
    drawSphere3D(Offset(cx + u * 0.26f, cy + u * 0.34f), u * 0.095f, u * 0.095f, white)

    // Tall bouncy ears
    rotate(degrees = -12f + f.wingFlap * 8f, pivot = Offset(cx - u * 0.12f, cy - u * 0.28f)) {
        drawSphere3D(Offset(cx - u * 0.13f, cy - u * 0.44f), u * 0.088f, u * 0.24f, white)
        drawSphere3D(Offset(cx - u * 0.13f, cy - u * 0.43f), u * 0.048f, u * 0.17f, pink)
    }
    rotate(degrees = 12f - f.wingFlap * 8f, pivot = Offset(cx + u * 0.12f, cy - u * 0.28f)) {
        drawSphere3D(Offset(cx + u * 0.13f, cy - u * 0.44f), u * 0.088f, u * 0.24f, white)
        drawSphere3D(Offset(cx + u * 0.13f, cy - u * 0.43f), u * 0.048f, u * 0.17f, pink)
    }

    // Body
    drawSphere3D(Offset(cx, cy + u * 0.25f), u * 0.27f, u * 0.26f, white)
    drawSphere3D(Offset(cx, cy + u * 0.28f), u * 0.16f, u * 0.16f, Color(0xFFFFEEF3))
    drawSimpleFoot(Offset(cx - u * 0.16f, cy + u * 0.49f), u * 0.12f, u * 0.075f, white)
    drawSimpleFoot(Offset(cx + u * 0.16f, cy + u * 0.49f), u * 0.12f, u * 0.075f, white)

    // Head
    drawSphere3D(Offset(cx, cy - u * 0.11f), u * 0.26f, u * 0.23f, white)
    drawGlossyEye(Offset(cx - u * 0.11f, cy - u * 0.13f), u * 0.072f, f.blink || f.sleeping, f.happy, f.startled, Color(0xFF4C8EFF))
    drawGlossyEye(Offset(cx + u * 0.11f, cy - u * 0.13f), u * 0.072f, f.blink || f.sleeping, f.happy, f.startled, Color(0xFF4C8EFF))
    drawRosyCheeks(cx, cy - u * 0.04f, u * 0.17f, u * 0.055f)
    drawSphere3D(Offset(cx, cy - u * 0.04f), u * 0.040f, u * 0.030f, Color(0xFFFF5C8D))
    drawCuteMouth(Offset(cx, cy + u * 0.015f), u * 0.15f, f.mouthOpen, f.startled)
    // Cute buck tooth
    if (!f.startled) {
        drawRoundRect(Color.White, Offset(cx - u * 0.025f, cy + u * 0.02f), Size(u * 0.05f, u * 0.048f))
    }
}

internal fun DrawScope.drawSnake(cx: Float, cy: Float, u: Float, f: FaceState) {
    val green = Color(0xFF2CC95C)
    val lime = Color(0xFFA9F27C)

    // Friendly coiled body layers
    drawSphere3D(Offset(cx, cy + u * 0.40f), u * 0.36f, u * 0.14f, green.darken(0.12f))
    drawSphere3D(Offset(cx + u * (0.02f * f.tailWag), cy + u * 0.26f), u * 0.29f, u * 0.13f, green)
    drawSphere3D(Offset(cx - u * (0.02f * f.tailWag), cy + u * 0.14f), u * 0.22f, u * 0.11f, green.lighten(0.08f))
    // Golden-lime belly band
    drawOval(lime, Offset(cx - u * 0.22f, cy + u * 0.28f), Size(u * 0.44f, u * 0.08f))

    // Cute upright neck
    val neck = Path().apply {
        moveTo(cx - u * 0.06f, cy + u * 0.18f)
        quadraticTo(cx + u * (0.14f * f.tailWag), cy - u * 0.02f, cx, cy - u * 0.14f)
    }
    drawPath(neck, green, style = Stroke(width = u * 0.20f, cap = StrokeCap.Round))

    // Friendly rounded head
    drawSphere3D(Offset(cx, cy - u * 0.16f), u * 0.24f, u * 0.20f, green)
    drawGlossyEye(Offset(cx - u * 0.10f, cy - u * 0.19f), u * 0.072f, f.blink || f.sleeping, f.happy, f.startled, Color(0xFFF59E0B))
    drawGlossyEye(Offset(cx + u * 0.10f, cy - u * 0.19f), u * 0.072f, f.blink || f.sleeping, f.happy, f.startled, Color(0xFFF59E0B))
    drawRosyCheeks(cx, cy - u * 0.10f, u * 0.16f, u * 0.048f)
    drawCuteMouth(Offset(cx, cy - u * 0.05f), u * 0.16f, f.mouthOpen, f.startled)

    // Playful forked tongue flicking out on sound/happy
    if (f.mouthOpen > 0.2f || f.tailWag > 0.35f) {
        val ty = cy + u * 0.03f
        val tongue = Path().apply {
            moveTo(cx, cy - u * 0.03f)
            lineTo(cx, ty + u * 0.06f)
            lineTo(cx - u * 0.04f, ty + u * 0.11f)
            moveTo(cx, ty + u * 0.06f)
            lineTo(cx + u * 0.04f, ty + u * 0.11f)
        }
        drawPath(tongue, Color(0xFFFF4D6D), style = Stroke(width = u * 0.025f, cap = StrokeCap.Round))
    }
}

internal fun DrawScope.drawButterfly(cx: Float, cy: Float, u: Float, f: FaceState) {
    val purple = Color(0xFFA855F7)
    val pink = Color(0xFFFF5C8D)
    val gold = Color(0xFFFFD12E)
    val flapScale = 0.72f + 0.28f * kotlin.math.abs(f.wingFlap)

    // Flapping colorful wings
    for (dir in listOf(-1f, 1f)) {
        val wTopX = cx + dir * u * 0.28f * flapScale
        drawSphere3D(Offset(wTopX, cy - u * 0.12f), u * 0.24f * flapScale, u * 0.22f, purple)
        drawCircle(gold, u * 0.08f * flapScale, Offset(wTopX + dir * u * 0.03f * flapScale, cy - u * 0.14f))
        val wBotX = cx + dir * u * 0.23f * flapScale
        drawSphere3D(Offset(wBotX, cy + u * 0.16f), u * 0.18f * flapScale, u * 0.16f, pink)
        drawCircle(Color(0xFF38BDF8), u * 0.058f * flapScale, Offset(wBotX, cy + u * 0.18f))
    }

    // Curly antennae
    for (dir in listOf(-1f, 1f)) {
        val ant = Path().apply {
            moveTo(cx + dir * u * 0.04f, cy - u * 0.24f)
            quadraticTo(cx + dir * u * 0.16f, cy - u * 0.44f, cx + dir * u * 0.22f, cy - u * 0.36f)
        }
        drawPath(ant, Color(0xFF4C1D95), style = Stroke(width = u * 0.028f, cap = StrokeCap.Round))
        drawCircle(gold, u * 0.038f, Offset(cx + dir * u * 0.22f, cy - u * 0.36f))
    }

    // Cute body & head
    drawSphere3D(Offset(cx, cy + u * 0.14f), u * 0.095f, u * 0.26f, Color(0xFF6D28D9))
    drawSphere3D(Offset(cx, cy - u * 0.16f), u * 0.14f, u * 0.14f, Color(0xFF8B5CF6))
    drawGlossyEye(Offset(cx - u * 0.06f, cy - u * 0.18f), u * 0.050f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.06f, cy - u * 0.18f), u * 0.050f, f.blink || f.sleeping, f.happy, f.startled)
    drawCuteMouth(Offset(cx, cy - u * 0.10f), u * 0.10f, f.mouthOpen, f.startled)
}

internal fun DrawScope.drawAnt(cx: Float, cy: Float, u: Float, f: FaceState) {
    val red = Color(0xFFEF4444)
    val darkRed = Color(0xFF991B1B)

    // Waving tiny cartoon legs
    for (i in -1..1) {
        val ly = cy + u * (0.14f + i * 0.10f)
        val swing = f.armWave * u * 0.04f * (if (i % 2 == 0) 1f else -1f)
        drawLine(darkRed, Offset(cx - u * 0.10f, ly), Offset(cx - u * 0.32f, ly + u * 0.08f + swing), strokeWidth = u * 0.032f, cap = StrokeCap.Round)
        drawLine(darkRed, Offset(cx + u * 0.10f, ly), Offset(cx + u * 0.32f, ly + u * 0.08f - swing), strokeWidth = u * 0.032f, cap = StrokeCap.Round)
    }

    // 3 shiny glossy segments
    drawSphere3D(Offset(cx, cy + u * 0.34f), u * 0.19f, u * 0.17f, darkRed)
    drawSphere3D(Offset(cx, cy + u * 0.12f), u * 0.14f, u * 0.13f, red)

    // Antennae
    for (dir in listOf(-1f, 1f)) {
        val ant = Path().apply {
            moveTo(cx + dir * u * 0.07f, cy - u * 0.24f)
            quadraticTo(cx + dir * u * 0.18f, cy - u * 0.44f, cx + dir * u * 0.26f, cy - u * 0.36f)
        }
        drawPath(ant, darkRed, style = Stroke(width = u * 0.03f, cap = StrokeCap.Round))
        drawCircle(red, u * 0.032f, Offset(cx + dir * u * 0.26f, cy - u * 0.36f))
    }

    drawSphere3D(Offset(cx, cy - u * 0.12f), u * 0.20f, u * 0.18f, red)
    drawGlossyEye(Offset(cx - u * 0.085f, cy - u * 0.15f), u * 0.062f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.085f, cy - u * 0.15f), u * 0.062f, f.blink || f.sleeping, f.happy, f.startled)
    drawRosyCheeks(cx, cy - u * 0.06f, u * 0.13f, u * 0.04f)
    drawCuteMouth(Offset(cx, cy - u * 0.03f), u * 0.14f, f.mouthOpen, f.startled)
}

internal fun DrawScope.drawBee(cx: Float, cy: Float, u: Float, f: FaceState) {
    val gold = Color(0xFFFFD426)
    val dark = Color(0xFF2B2118)
    val wingColor = Color(0xFFDDF6FF).copy(alpha = 0.85f)

    // Translucent flapping wings
    rotate(degrees = -26f - f.wingFlap * 24f, pivot = Offset(cx - u * 0.12f, cy + u * 0.02f)) {
        drawOval(wingColor, Offset(cx - u * 0.40f, cy - u * 0.26f), Size(u * 0.30f, u * 0.20f))
        drawOval(Color(0xFF7DD3FC).copy(alpha = 0.6f), Offset(cx - u * 0.40f, cy - u * 0.26f), Size(u * 0.30f, u * 0.20f), style = Stroke(width = u * 0.02f))
    }
    rotate(degrees = 26f + f.wingFlap * 24f, pivot = Offset(cx + u * 0.12f, cy + u * 0.02f)) {
        drawOval(wingColor, Offset(cx + u * 0.10f, cy - u * 0.26f), Size(u * 0.30f, u * 0.20f))
        drawOval(Color(0xFF7DD3FC).copy(alpha = 0.6f), Offset(cx + u * 0.10f, cy - u * 0.26f), Size(u * 0.30f, u * 0.20f), style = Stroke(width = u * 0.02f))
    }

    // Antennae
    for (dir in listOf(-1f, 1f)) {
        val ant = Path().apply {
            moveTo(cx + dir * u * 0.07f, cy - u * 0.26f)
            quadraticTo(cx + dir * u * 0.16f, cy - u * 0.44f, cx + dir * u * 0.22f, cy - u * 0.38f)
        }
        drawPath(ant, dark, style = Stroke(width = u * 0.03f, cap = StrokeCap.Round))
        drawCircle(gold, u * 0.038f, Offset(cx + dir * u * 0.22f, cy - u * 0.38f))
    }

    // Plump striped body
    drawSphere3D(Offset(cx, cy + u * 0.18f), u * 0.27f, u * 0.28f, gold)
    drawLine(dark, Offset(cx - u * 0.24f, cy + u * 0.16f), Offset(cx + u * 0.24f, cy + u * 0.16f), strokeWidth = u * 0.075f, cap = StrokeCap.Round)
    drawLine(dark, Offset(cx - u * 0.20f, cy + u * 0.30f), Offset(cx + u * 0.20f, cy + u * 0.30f), strokeWidth = u * 0.070f, cap = StrokeCap.Round)

    // Friendly head
    drawSphere3D(Offset(cx, cy - u * 0.12f), u * 0.22f, u * 0.20f, gold)
    drawGlossyEye(Offset(cx - u * 0.095f, cy - u * 0.15f), u * 0.068f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.095f, cy - u * 0.15f), u * 0.068f, f.blink || f.sleeping, f.happy, f.startled)
    drawRosyCheeks(cx, cy - u * 0.06f, u * 0.15f, u * 0.050f)
    drawCuteMouth(Offset(cx, cy - u * 0.03f), u * 0.15f, f.mouthOpen, f.startled)
}
