package com.example.ui.characters

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin

internal data class FaceState(
    val blink: Boolean,
    val sleeping: Boolean,
    val happy: Boolean,
    val startled: Boolean,
    val mouthOpen: Float,
    val wingFlap: Float,
    val tailWag: Float,
    val armWave: Float,
)

internal fun DrawScope.drawLion(cx: Float, cy: Float, u: Float, f: FaceState) {
    val gold = Color(0xFFFFB238)
    val maneDark = Color(0xFFC86418)
    val cream = Color(0xFFFFF1D0)

    // Wagging tufted tail
    val tailEndX = cx + u * (0.48f + 0.14f * f.tailWag)
    val tailPath = Path().apply {
        moveTo(cx + u * 0.22f, cy + u * 0.34f)
        quadraticTo(cx + u * 0.48f, cy + u * 0.2f, tailEndX, cy + u * 0.0f)
    }
    drawPath(tailPath, gold, style = Stroke(width = u * 0.08f, cap = StrokeCap.Round))
    drawSphere3D(Offset(tailEndX, cy - u * 0.02f), u * 0.09f, u * 0.11f, maneDark)

    // Body
    drawSphere3D(Offset(cx, cy + u * 0.25f), u * 0.30f, u * 0.27f, gold)
    drawSphere3D(Offset(cx, cy + u * 0.28f), u * 0.19f, u * 0.18f, cream)

    // Paws
    drawSimpleFoot(Offset(cx - u * 0.18f, cy + u * 0.48f), u * 0.11f, u * 0.08f, gold)
    drawSimpleFoot(Offset(cx + u * 0.18f, cy + u * 0.48f), u * 0.11f, u * 0.08f, gold)
    drawSimpleFoot(Offset(cx - u * 0.29f, cy + u * (0.14f - f.armWave * 0.07f)), u * 0.09f, u * 0.08f, gold)
    drawSimpleFoot(Offset(cx + u * 0.29f, cy + u * (0.14f + f.armWave * 0.07f)), u * 0.09f, u * 0.08f, gold)

    // Fluffy scalloped mane
    val maneCenter = Offset(cx, cy - u * 0.12f)
    val petals = 12
    for (i in 0 until petals) {
        val ang = (i * 360f / petals) * Math.PI / 180.0
        val mx = maneCenter.x + (u * 0.30f * cos(ang)).toFloat()
        val my = maneCenter.y + (u * 0.30f * sin(ang)).toFloat()
        drawSphere3D(Offset(mx, my), u * 0.16f, u * 0.16f, if (i % 2 == 0) maneDark else Color(0xFFDD7720))
    }

    // Ears
    drawSphere3D(Offset(cx - u * 0.26f, cy - u * 0.34f), u * 0.10f, u * 0.10f, gold)
    drawSphere3D(Offset(cx - u * 0.26f, cy - u * 0.34f), u * 0.055f, u * 0.055f, cream)
    drawSphere3D(Offset(cx + u * 0.26f, cy - u * 0.34f), u * 0.10f, u * 0.10f, gold)
    drawSphere3D(Offset(cx + u * 0.26f, cy - u * 0.34f), u * 0.055f, u * 0.055f, cream)

    // Face
    drawSphere3D(maneCenter, u * 0.27f, u * 0.25f, gold)
    // Cream muzzle
    drawSphere3D(Offset(cx - u * 0.08f, cy - u * 0.03f), u * 0.095f, u * 0.075f, cream)
    drawSphere3D(Offset(cx + u * 0.08f, cy - u * 0.03f), u * 0.095f, u * 0.075f, cream)

    // Eyes
    drawGlossyEye(Offset(cx - u * 0.11f, cy - u * 0.16f), u * 0.072f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.11f, cy - u * 0.16f), u * 0.072f, f.blink || f.sleeping, f.happy, f.startled)
    drawRosyCheeks(cx, cy - u * 0.08f, u * 0.17f, u * 0.05f)

    // Nose & Mouth
    drawSphere3D(Offset(cx, cy - u * 0.075f), u * 0.052f, u * 0.038f, Color(0xFF4A2511))
    drawCuteMouth(Offset(cx, cy + u * 0.01f), u * 0.18f, f.mouthOpen, f.startled)

    // Whiskers
    for (dir in listOf(-1f, 1f)) {
        drawLine(Color(0xFF5A3318), Offset(cx + dir * u * 0.12f, cy - u * 0.03f), Offset(cx + dir * u * 0.30f, cy - u * 0.05f), strokeWidth = u * 0.015f, cap = StrokeCap.Round)
        drawLine(Color(0xFF5A3318), Offset(cx + dir * u * 0.12f, cy + u * 0.0f), Offset(cx + dir * u * 0.29f, cy + u * 0.03f), strokeWidth = u * 0.015f, cap = StrokeCap.Round)
    }
}

internal fun DrawScope.drawCat(cx: Float, cy: Float, u: Float, f: FaceState) {
    val orange = Color(0xFFFF8F48)
    val stripe = Color(0xFFD65E1E)
    val cream = Color(0xFFFFF4E6)

    // Curled wagging tail
    val tail = Path().apply {
        moveTo(cx + u * 0.22f, cy + u * 0.34f)
        cubicTo(cx + u * 0.56f, cy + u * 0.30f, cx + u * (0.58f + f.tailWag * 0.1f), cy - u * 0.05f, cx + u * (0.42f + f.tailWag * 0.1f), cy - u * 0.08f)
    }
    drawPath(tail, orange, style = Stroke(width = u * 0.09f, cap = StrokeCap.Round))

    // Body
    drawSphere3D(Offset(cx, cy + u * 0.24f), u * 0.27f, u * 0.26f, orange)
    drawSphere3D(Offset(cx, cy + u * 0.28f), u * 0.16f, u * 0.17f, cream)
    drawSimpleFoot(Offset(cx - u * 0.15f, cy + u * 0.47f), u * 0.095f, u * 0.075f, cream)
    drawSimpleFoot(Offset(cx + u * 0.15f, cy + u * 0.47f), u * 0.095f, u * 0.075f, cream)
    drawSimpleFoot(Offset(cx - u * 0.25f, cy + u * (0.14f - f.armWave * 0.08f)), u * 0.08f, u * 0.07f, orange)
    drawSimpleFoot(Offset(cx + u * 0.25f, cy + u * (0.14f + f.armWave * 0.08f)), u * 0.08f, u * 0.07f, orange)

    // Pointed ears
    for (dir in listOf(-1f, 1f)) {
        val ear = Path().apply {
            moveTo(cx + dir * u * 0.08f, cy - u * 0.30f)
            lineTo(cx + dir * u * 0.27f, cy - u * 0.52f)
            lineTo(cx + dir * u * 0.28f, cy - u * 0.16f)
            close()
        }
        drawPath(ear, orange)
        val inner = Path().apply {
            moveTo(cx + dir * u * 0.13f, cy - u * 0.28f)
            lineTo(cx + dir * u * 0.23f, cy - u * 0.42f)
            lineTo(cx + dir * u * 0.24f, cy - u * 0.20f)
            close()
        }
        drawPath(inner, Color(0xFFFFA5B8))
    }

    // Head
    drawSphere3D(Offset(cx, cy - u * 0.12f), u * 0.28f, u * 0.24f, orange)
    // Forehead stripes
    drawLine(stripe, Offset(cx, cy - u * 0.34f), Offset(cx, cy - u * 0.26f), strokeWidth = u * 0.032f, cap = StrokeCap.Round)
    drawLine(stripe, Offset(cx - u * 0.08f, cy - u * 0.32f), Offset(cx - u * 0.05f, cy - u * 0.25f), strokeWidth = u * 0.028f, cap = StrokeCap.Round)
    drawLine(stripe, Offset(cx + u * 0.08f, cy - u * 0.32f), Offset(cx + u * 0.05f, cy - u * 0.25f), strokeWidth = u * 0.028f, cap = StrokeCap.Round)

    drawGlossyEye(Offset(cx - u * 0.11f, cy - u * 0.14f), u * 0.072f, f.blink || f.sleeping, f.happy, f.startled, Color(0xFF2FA84F))
    drawGlossyEye(Offset(cx + u * 0.11f, cy - u * 0.14f), u * 0.072f, f.blink || f.sleeping, f.happy, f.startled, Color(0xFF2FA84F))
    drawRosyCheeks(cx, cy - u * 0.06f, u * 0.18f, u * 0.05f)
    drawSphere3D(Offset(cx, cy - u * 0.06f), u * 0.038f, u * 0.028f, Color(0xFFFF6B8B))
    drawCuteMouth(Offset(cx, cy + u * 0.0f), u * 0.16f, f.mouthOpen, f.startled)

    for (dir in listOf(-1f, 1f)) {
        drawLine(Color(0xFF5A3318), Offset(cx + dir * u * 0.12f, cy - u * 0.04f), Offset(cx + dir * u * 0.33f, cy - u * 0.08f), strokeWidth = u * 0.015f, cap = StrokeCap.Round)
        drawLine(Color(0xFF5A3318), Offset(cx + dir * u * 0.12f, cy + u * 0.0f), Offset(cx + dir * u * 0.32f, cy + u * 0.02f), strokeWidth = u * 0.015f, cap = StrokeCap.Round)
    }
}

internal fun DrawScope.drawDog(cx: Float, cy: Float, u: Float, f: FaceState) {
    val brown = Color(0xFFC98A4B)
    val darkBrown = Color(0xFF7D4920)
    val cream = Color(0xFFFFF3DD)

    // Happy wagging tail
    val tail = Path().apply {
        moveTo(cx + u * 0.22f, cy + u * 0.30f)
        quadraticTo(cx + u * 0.44f, cy + u * 0.18f, cx + u * (0.46f + f.tailWag * 0.18f), cy + u * 0.02f)
    }
    drawPath(tail, brown, style = Stroke(width = u * 0.095f, cap = StrokeCap.Round))

    // Body + red collar
    drawSphere3D(Offset(cx, cy + u * 0.25f), u * 0.29f, u * 0.26f, brown)
    drawSphere3D(Offset(cx, cy + u * 0.27f), u * 0.17f, u * 0.19f, cream)
    drawLine(Color(0xFFE53935), Offset(cx - u * 0.18f, cy + u * 0.09f), Offset(cx + u * 0.18f, cy + u * 0.09f), strokeWidth = u * 0.055f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFFD54F), u * 0.045f, Offset(cx, cy + u * 0.12f))

    drawSimpleFoot(Offset(cx - u * 0.16f, cy + u * 0.48f), u * 0.105f, u * 0.075f, cream)
    drawSimpleFoot(Offset(cx + u * 0.16f, cy + u * 0.48f), u * 0.105f, u * 0.075f, cream)
    drawSimpleFoot(Offset(cx - u * 0.27f, cy + u * (0.16f - f.armWave * 0.08f)), u * 0.085f, u * 0.075f, brown)
    drawSimpleFoot(Offset(cx + u * 0.27f, cy + u * (0.16f + f.armWave * 0.08f)), u * 0.085f, u * 0.075f, brown)

    // Floppy ears
    rotate(degrees = -18f + f.wingFlap * 10f, pivot = Offset(cx - u * 0.22f, cy - u * 0.24f)) {
        drawSphere3D(Offset(cx - u * 0.30f, cy - u * 0.06f), u * 0.10f, u * 0.21f, darkBrown)
    }
    rotate(degrees = 18f - f.wingFlap * 10f, pivot = Offset(cx + u * 0.22f, cy - u * 0.24f)) {
        drawSphere3D(Offset(cx + u * 0.30f, cy - u * 0.06f), u * 0.10f, u * 0.21f, darkBrown)
    }

    // Head + eye patch
    drawSphere3D(Offset(cx, cy - u * 0.12f), u * 0.27f, u * 0.25f, brown)
    drawSphere3D(Offset(cx - u * 0.10f, cy - u * 0.15f), u * 0.10f, u * 0.09f, darkBrown)
    drawSphere3D(Offset(cx, cy - u * 0.01f), u * 0.14f, u * 0.10f, cream)

    drawGlossyEye(Offset(cx - u * 0.11f, cy - u * 0.15f), u * 0.072f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.11f, cy - u * 0.15f), u * 0.072f, f.blink || f.sleeping, f.happy, f.startled)
    drawSphere3D(Offset(cx, cy - u * 0.06f), u * 0.058f, u * 0.042f, Color(0xFF2B1B12))
    drawCuteMouth(Offset(cx, cy + u * 0.02f), u * 0.18f, maxOf(f.mouthOpen, 0.35f), f.startled)
}

internal fun DrawScope.drawParrot(cx: Float, cy: Float, u: Float, f: FaceState) {
    val green = Color(0xFF25C25F)
    val lime = Color(0xFF7BE869)
    val red = Color(0xFFFF4652)
    val blue = Color(0xFF2F8BFF)
    val yellow = Color(0xFFFFD93B)

    // Colorful tail feathers
    drawSphere3D(Offset(cx - u * 0.08f, cy + u * 0.44f), u * 0.065f, u * 0.19f, red)
    drawSphere3D(Offset(cx, cy + u * 0.48f), u * 0.068f, u * 0.21f, blue)
    drawSphere3D(Offset(cx + u * 0.08f, cy + u * 0.44f), u * 0.065f, u * 0.19f, yellow)

    // Flapping layered wings
    rotate(degrees = -22f - f.wingFlap * 24f, pivot = Offset(cx - u * 0.20f, cy + u * 0.08f)) {
        drawSphere3D(Offset(cx - u * 0.32f, cy + u * 0.18f), u * 0.14f, u * 0.24f, blue)
        drawSphere3D(Offset(cx - u * 0.30f, cy + u * 0.12f), u * 0.11f, u * 0.18f, yellow)
        drawSphere3D(Offset(cx - u * 0.28f, cy + u * 0.08f), u * 0.09f, u * 0.14f, red)
    }
    rotate(degrees = 22f + f.wingFlap * 24f, pivot = Offset(cx + u * 0.20f, cy + u * 0.08f)) {
        drawSphere3D(Offset(cx + u * 0.32f, cy + u * 0.18f), u * 0.14f, u * 0.24f, blue)
        drawSphere3D(Offset(cx + u * 0.30f, cy + u * 0.12f), u * 0.11f, u * 0.18f, yellow)
        drawSphere3D(Offset(cx + u * 0.28f, cy + u * 0.08f), u * 0.09f, u * 0.14f, red)
    }

    // Plump body
    drawSphere3D(Offset(cx, cy + u * 0.16f), u * 0.25f, u * 0.30f, green)
    drawSphere3D(Offset(cx, cy + u * 0.22f), u * 0.16f, u * 0.19f, lime)

    // Feet
    drawSimpleFoot(Offset(cx - u * 0.10f, cy + u * 0.44f), u * 0.07f, u * 0.05f, Color(0xFFFFA024))
    drawSimpleFoot(Offset(cx + u * 0.10f, cy + u * 0.44f), u * 0.07f, u * 0.05f, Color(0xFFFFA024))

    // Crest feathers
    drawSphere3D(Offset(cx - u * 0.06f, cy - u * 0.40f), u * 0.05f, u * 0.11f, red)
    drawSphere3D(Offset(cx + u * 0.02f, cy - u * 0.42f), u * 0.055f, u * 0.13f, yellow)
    drawSphere3D(Offset(cx + u * 0.09f, cy - u * 0.38f), u * 0.045f, u * 0.10f, blue)

    // Head
    drawSphere3D(Offset(cx, cy - u * 0.14f), u * 0.24f, u * 0.23f, green)
    // White eye rings
    drawCircle(Color.White, u * 0.105f, Offset(cx - u * 0.10f, cy - u * 0.16f))
    drawCircle(Color.White, u * 0.105f, Offset(cx + u * 0.10f, cy - u * 0.16f))
    drawGlossyEye(Offset(cx - u * 0.10f, cy - u * 0.16f), u * 0.065f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.10f, cy - u * 0.16f), u * 0.065f, f.blink || f.sleeping, f.happy, f.startled)

    // Animated curved beak (opens when talking/repeating!)
    val beakGap = u * (0.01f + f.mouthOpen * 0.08f)
    val upperBeak = Path().apply {
        moveTo(cx - u * 0.09f, cy - u * 0.08f)
        quadraticTo(cx, cy - u * 0.13f, cx + u * 0.09f, cy - u * 0.08f)
        quadraticTo(cx, cy + u * 0.07f, cx - u * 0.09f, cy - u * 0.08f)
        close()
    }
    drawPath(upperBeak, Color(0xFFFF8818))
    val lowerBeak = Path().apply {
        moveTo(cx - u * 0.06f, cy - u * 0.02f + beakGap)
        quadraticTo(cx, cy + u * 0.09f + beakGap, cx + u * 0.06f, cy - u * 0.02f + beakGap)
        close()
    }
    drawPath(lowerBeak, Color(0xFFC85200))
}

internal fun DrawScope.drawElephant(cx: Float, cy: Float, u: Float, f: FaceState) {
    val blueGrey = Color(0xFF7FA9C9)
    val lightBelly = Color(0xFFCFE2F0)
    val earPink = Color(0xFFFFB0C2)

    // Giant flapping ears
    rotate(degrees = f.wingFlap * 12f, pivot = Offset(cx - u * 0.22f, cy - u * 0.16f)) {
        drawSphere3D(Offset(cx - u * 0.36f, cy - u * 0.12f), u * 0.20f, u * 0.25f, blueGrey)
        drawSphere3D(Offset(cx - u * 0.35f, cy - u * 0.12f), u * 0.13f, u * 0.18f, earPink)
    }
    rotate(degrees = -f.wingFlap * 12f, pivot = Offset(cx + u * 0.22f, cy - u * 0.16f)) {
        drawSphere3D(Offset(cx + u * 0.36f, cy - u * 0.12f), u * 0.20f, u * 0.25f, blueGrey)
        drawSphere3D(Offset(cx + u * 0.35f, cy - u * 0.12f), u * 0.13f, u * 0.18f, earPink)
    }

    // Body
    drawSphere3D(Offset(cx, cy + u * 0.25f), u * 0.33f, u * 0.29f, blueGrey)
    drawSphere3D(Offset(cx, cy + u * 0.28f), u * 0.20f, u * 0.20f, lightBelly)

    // Sturdy cute feet
    drawSimpleFoot(Offset(cx - u * 0.18f, cy + u * 0.49f), u * 0.12f, u * 0.085f, blueGrey)
    drawSimpleFoot(Offset(cx + u * 0.18f, cy + u * 0.49f), u * 0.12f, u * 0.085f, blueGrey)
    drawSimpleFoot(Offset(cx - u * 0.31f, cy + u * (0.16f - f.armWave * 0.06f)), u * 0.09f, u * 0.08f, blueGrey)
    drawSimpleFoot(Offset(cx + u * 0.31f, cy + u * (0.16f + f.armWave * 0.06f)), u * 0.09f, u * 0.08f, blueGrey)

    // Head
    drawSphere3D(Offset(cx, cy - u * 0.14f), u * 0.28f, u * 0.26f, blueGrey)
    drawGlossyEye(Offset(cx - u * 0.12f, cy - u * 0.18f), u * 0.068f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.12f, cy - u * 0.18f), u * 0.068f, f.blink || f.sleeping, f.happy, f.startled)
    drawRosyCheeks(cx, cy - u * 0.08f, u * 0.19f, u * 0.052f)

    // Tiny cute ivory tusks
    drawSphere3D(Offset(cx - u * 0.10f, cy - u * 0.02f), u * 0.032f, u * 0.075f, Color(0xFFFFFDF0))
    drawSphere3D(Offset(cx + u * 0.10f, cy - u * 0.02f), u * 0.032f, u * 0.075f, Color(0xFFFFFDF0))

    // Animated swinging trunk
    val trunkLift = f.mouthOpen * u * 0.22f + f.tailWag * u * 0.06f
    val trunkPath = Path().apply {
        moveTo(cx, cy - u * 0.10f)
        cubicTo(
            cx, cy + u * 0.10f,
            cx + u * (0.16f * f.tailWag), cy + u * 0.22f - trunkLift,
            cx + u * (0.20f + 0.12f * f.tailWag), cy + u * 0.10f - trunkLift,
        )
    }
    drawPath(trunkPath, blueGrey.darken(0.08f), style = Stroke(width = u * 0.14f, cap = StrokeCap.Round))
    drawPath(trunkPath, blueGrey.lighten(0.15f), style = Stroke(width = u * 0.09f, cap = StrokeCap.Round))
}

internal fun DrawScope.drawMonkey(cx: Float, cy: Float, u: Float, f: FaceState) {
    val brown = Color(0xFF9C5E31)
    val peach = Color(0xFFFFDCBA)

    // Curly tail
    val tail = Path().apply {
        moveTo(cx + u * 0.22f, cy + u * 0.30f)
        cubicTo(cx + u * 0.62f, cy + u * 0.34f, cx + u * 0.60f, cy - u * 0.12f, cx + u * (0.44f + f.tailWag * 0.08f), cy - u * 0.10f)
    }
    drawPath(tail, brown, style = Stroke(width = u * 0.075f, cap = StrokeCap.Round))

    // Ears
    drawSphere3D(Offset(cx - u * 0.30f, cy - u * 0.16f), u * 0.11f, u * 0.11f, brown)
    drawSphere3D(Offset(cx - u * 0.30f, cy - u * 0.16f), u * 0.068f, u * 0.068f, peach)
    drawSphere3D(Offset(cx + u * 0.30f, cy - u * 0.16f), u * 0.11f, u * 0.11f, brown)
    drawSphere3D(Offset(cx + u * 0.30f, cy - u * 0.16f), u * 0.068f, u * 0.068f, peach)

    // Body
    drawSphere3D(Offset(cx, cy + u * 0.25f), u * 0.27f, u * 0.26f, brown)
    drawSphere3D(Offset(cx, cy + u * 0.27f), u * 0.17f, u * 0.18f, peach)

    // Limbs
    drawSimpleFoot(Offset(cx - u * 0.16f, cy + u * 0.48f), u * 0.10f, u * 0.07f, peach)
    drawSimpleFoot(Offset(cx + u * 0.16f, cy + u * 0.48f), u * 0.10f, u * 0.07f, peach)
    drawSimpleFoot(Offset(cx - u * 0.29f, cy + u * (0.12f - f.armWave * 0.12f)), u * 0.085f, u * 0.08f, brown)
    drawSimpleFoot(Offset(cx + u * 0.29f, cy + u * (0.12f + f.armWave * 0.12f)), u * 0.085f, u * 0.08f, brown)

    // Head + hair tuft
    drawSphere3D(Offset(cx, cy - u * 0.40f), u * 0.06f, u * 0.09f, brown)
    drawSphere3D(Offset(cx, cy - u * 0.14f), u * 0.26f, u * 0.24f, brown)
    // Heart-shaped peach face mask
    drawSphere3D(Offset(cx - u * 0.085f, cy - u * 0.16f), u * 0.12f, u * 0.12f, peach)
    drawSphere3D(Offset(cx + u * 0.085f, cy - u * 0.16f), u * 0.12f, u * 0.12f, peach)
    drawSphere3D(Offset(cx, cy - u * 0.04f), u * 0.19f, u * 0.13f, peach)

    drawGlossyEye(Offset(cx - u * 0.10f, cy - u * 0.16f), u * 0.068f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.10f, cy - u * 0.16f), u * 0.068f, f.blink || f.sleeping, f.happy, f.startled)
    drawRosyCheeks(cx, cy - u * 0.06f, u * 0.16f, u * 0.048f)
    drawCircle(Color(0xFF4A2511), u * 0.018f, Offset(cx - u * 0.028f, cy - u * 0.065f))
    drawCircle(Color(0xFF4A2511), u * 0.018f, Offset(cx + u * 0.028f, cy - u * 0.065f))
    drawCuteMouth(Offset(cx, cy + u * 0.01f), u * 0.20f, f.mouthOpen, f.startled)
}

internal fun DrawScope.drawCow(cx: Float, cy: Float, u: Float, f: FaceState) {
    val white = Color(0xFFFAF7F2)
    val spot = Color(0xFF4B372B)
    val snoutPink = Color(0xFFFFB5C0)
    val hornGold = Color(0xFFEBD08A)

    // Ears
    drawSphere3D(Offset(cx - u * 0.30f, cy - u * 0.22f), u * 0.11f, u * 0.065f, white)
    drawSphere3D(Offset(cx + u * 0.30f, cy - u * 0.22f), u * 0.11f, u * 0.065f, white)
    // Tiny horns
    drawSphere3D(Offset(cx - u * 0.15f, cy - u * 0.36f), u * 0.042f, u * 0.09f, hornGold)
    drawSphere3D(Offset(cx + u * 0.15f, cy - u * 0.36f), u * 0.042f, u * 0.09f, hornGold)

    // Body + spots + cowbell
    drawSphere3D(Offset(cx, cy + u * 0.25f), u * 0.33f, u * 0.28f, white)
    drawOval(spot, Offset(cx - u * 0.22f, cy + u * 0.16f), Size(u * 0.18f, u * 0.15f))
    drawOval(spot, Offset(cx + u * 0.08f, cy + u * 0.26f), Size(u * 0.18f, u * 0.14f))
    drawCircle(Color(0xFFFFC107), u * 0.055f, Offset(cx, cy + u * 0.12f))

    drawSimpleFoot(Offset(cx - u * 0.18f, cy + u * 0.49f), u * 0.105f, u * 0.075f, spot)
    drawSimpleFoot(Offset(cx + u * 0.18f, cy + u * 0.49f), u * 0.105f, u * 0.075f, spot)

    // Head + spot
    drawSphere3D(Offset(cx, cy - u * 0.14f), u * 0.26f, u * 0.24f, white)
    drawOval(spot, Offset(cx - u * 0.20f, cy - u * 0.32f), Size(u * 0.18f, u * 0.14f))

    drawGlossyEye(Offset(cx - u * 0.11f, cy - u * 0.17f), u * 0.068f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.11f, cy - u * 0.17f), u * 0.068f, f.blink || f.sleeping, f.happy, f.startled)

    // Cute wide pink snout
    drawSphere3D(Offset(cx, cy - u * 0.01f), u * 0.18f, u * 0.11f, snoutPink)
    drawCircle(Color(0xFF8E4352), u * 0.028f, Offset(cx - u * 0.07f, cy - u * 0.025f))
    drawCircle(Color(0xFF8E4352), u * 0.028f, Offset(cx + u * 0.07f, cy - u * 0.025f))
    drawCuteMouth(Offset(cx, cy + u * 0.045f), u * 0.16f, f.mouthOpen, f.startled)
}

internal fun DrawScope.drawBuffalo(cx: Float, cy: Float, u: Float, f: FaceState) {
    val slate = Color(0xFF475569)
    val darkSlate = Color(0xFF283241)
    val hornColor = Color(0xFFD7CCC8)

    // Wide curving horns
    for (dir in listOf(-1f, 1f)) {
        val horn = Path().apply {
            moveTo(cx + dir * u * 0.16f, cy - u * 0.30f)
            quadraticTo(cx + dir * u * 0.42f, cy - u * 0.36f, cx + dir * u * 0.36f, cy - u * 0.10f)
        }
        drawPath(horn, hornColor, style = Stroke(width = u * 0.085f, cap = StrokeCap.Round))
    }

    // Ears
    drawSphere3D(Offset(cx - u * 0.30f, cy - u * 0.18f), u * 0.10f, u * 0.065f, darkSlate)
    drawSphere3D(Offset(cx + u * 0.30f, cy - u * 0.18f), u * 0.10f, u * 0.065f, darkSlate)

    // Sturdy Body
    drawSphere3D(Offset(cx, cy + u * 0.25f), u * 0.35f, u * 0.29f, slate)
    drawSimpleFoot(Offset(cx - u * 0.19f, cy + u * 0.49f), u * 0.115f, u * 0.08f, darkSlate)
    drawSimpleFoot(Offset(cx + u * 0.19f, cy + u * 0.49f), u * 0.115f, u * 0.08f, darkSlate)

    // Head
    drawSphere3D(Offset(cx, cy - u * 0.13f), u * 0.27f, u * 0.25f, slate)
    drawGlossyEye(Offset(cx - u * 0.11f, cy - u * 0.17f), u * 0.068f, f.blink || f.sleeping, f.happy, f.startled)
    drawGlossyEye(Offset(cx + u * 0.11f, cy - u * 0.17f), u * 0.068f, f.blink || f.sleeping, f.happy, f.startled)

    // Wide friendly muzzle
    drawSphere3D(Offset(cx, cy - u * 0.01f), u * 0.19f, u * 0.11f, darkSlate.lighten(0.18f))
    drawCircle(Color(0xFF14181F), u * 0.030f, Offset(cx - u * 0.075f, cy - u * 0.025f))
    drawCircle(Color(0xFF14181F), u * 0.030f, Offset(cx + u * 0.075f, cy - u * 0.025f))
    drawCuteMouth(Offset(cx, cy + u * 0.045f), u * 0.16f, f.mouthOpen, f.startled)
}
