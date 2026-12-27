package com.example.ui.characters

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.model.AnimalCatalog
import com.example.model.AnimalId
import com.example.model.CharacterMood
import com.example.model.TouchZone
import kotlin.math.sin

/**
 * Interactive 60fps 3D-shaded animated cartoon animal character with zone-based touch reactions
 * (HEAD, BELLY, FEET, BODY), idle breathing, blinking, dancing, sleeping, eating, and voice sync.
 */
@Composable
fun AnimalCharacterView(
    animalId: AnimalId,
    modifier: Modifier = Modifier,
    mood: CharacterMood = CharacterMood.IDLE,
    isBaby: Boolean = false,
    voiceAmplitude: Float = 0f,
    interactive: Boolean = false,
    onZoneTap: ((TouchZone) -> Unit)? = null,
) {
    val info = AnimalCatalog.get(animalId)
    val transition = rememberInfiniteTransition(label = "animal_${animalId.name}")

    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )
    val fastPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "fastPhase",
    )
    val blinkTimer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "blink",
    )
    val floatY by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatY",
    )

    val isBlinking = blinkTimer > 0.93f
    val isInsectFlying = animalId == AnimalId.BUTTERFLY || animalId == AnimalId.BEE

    Box(
        modifier = modifier
            .semantics { contentDescription = "${info.nameEn} ${info.nameHi}" }
            .then(
                if (interactive && onZoneTap != null) {
                    Modifier
                        .testTag("animal_touch_stage")
                        .pointerInput(animalId, onZoneTap) {
                            detectTapGestures { offset ->
                                val nx = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                val ny = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                val zone = when {
                                    ny < 0.44f -> TouchZone.HEAD
                                    ny > 0.78f -> TouchZone.FEET
                                    ny in 0.44f..0.78f && nx in 0.24f..0.76f -> TouchZone.BELLY
                                    else -> TouchZone.BODY
                                }
                                onZoneTap(zone)
                            }
                        }
                } else {
                    Modifier
                }
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = minOf(size.width, size.height)
            val babyScale = if (isBaby) 0.80f else 1.0f
            val u = minDim * 0.78f * babyScale
            val cx = size.width * 0.5f
            val baseCy = size.height * 0.53f

            var dx = 0f
            var dy = 0f
            var rotDeg = 0f
            var scaleX = 1f
            var scaleY = 1f

            val breath = sin(phase) * 0.025f
            when (mood) {
                CharacterMood.IDLE -> {
                    dy = if (isInsectFlying) (floatY - 0.5f) * u * 0.14f else 0f
                    scaleX = 1f + breath
                    scaleY = 1f - breath
                }
                CharacterMood.SOUND_PLAYING -> {
                    dy = -kotlin.math.abs(sin(fastPhase)) * u * 0.12f
                    scaleX = 1.05f + sin(fastPhase * 2) * 0.04f
                    scaleY = 1.05f - sin(fastPhase * 2) * 0.04f
                }
                CharacterMood.DANCING -> {
                    dx = sin(fastPhase) * u * 0.10f
                    dy = -kotlin.math.abs(sin(fastPhase)) * u * 0.18f
                    rotDeg = sin(fastPhase) * 14f
                    scaleX = 1.02f + sin(fastPhase * 2) * 0.06f
                    scaleY = 0.98f - sin(fastPhase * 2) * 0.05f
                }
                CharacterMood.SLEEPING -> {
                    dy = u * 0.10f + sin(phase * 0.7f) * u * 0.015f
                    rotDeg = -10f
                    scaleX = 1.05f + sin(phase * 0.7f) * 0.03f
                    scaleY = 0.92f - sin(phase * 0.7f) * 0.03f
                }
                CharacterMood.EATING -> {
                    dy = kotlin.math.abs(sin(fastPhase)) * u * 0.05f
                    scaleX = 1.04f + sin(fastPhase * 2) * 0.03f
                    scaleY = 0.97f - sin(fastPhase * 2) * 0.03f
                }
                CharacterMood.LISTENING -> {
                    rotDeg = sin(phase) * 6f + 6f
                    scaleX = 1.04f
                    scaleY = 1.04f
                }
                CharacterMood.REPEATING -> {
                    dy = -voiceAmplitude * u * 0.10f
                    scaleX = 1f + voiceAmplitude * 0.08f
                    scaleY = 1f + voiceAmplitude * 0.08f
                }
                CharacterMood.HEAD_TAP -> {
                    dx = sin(fastPhase * 2.5f) * u * 0.08f
                    dy = u * 0.06f
                    rotDeg = sin(fastPhase * 2f) * 10f
                    scaleY = 0.88f
                    scaleX = 1.12f
                }
                CharacterMood.BELLY_FALL -> {
                    // Safe cute cartoon sit-down tumble!
                    dy = u * 0.20f
                    rotDeg = -22f + sin(fastPhase) * 6f
                    scaleX = 1.08f
                    scaleY = 0.92f
                }
                CharacterMood.FEET_HOP -> {
                    dy = -kotlin.math.abs(sin(fastPhase * 1.4f)) * u * 0.26f
                    rotDeg = sin(fastPhase) * 8f
                }
                CharacterMood.BODY_TICKLE -> {
                    dx = sin(fastPhase * 2.2f) * u * 0.09f
                    rotDeg = sin(fastPhase * 2.2f) * 12f
                    scaleX = 1.06f
                    scaleY = 0.96f
                }
                CharacterMood.HAPPY_JUMP -> {
                    dy = -kotlin.math.abs(sin(fastPhase)) * u * 0.28f
                    scaleX = 1.04f
                    scaleY = 1.04f
                }
            }

            // Ground soft shadow
            val shadowScale = (1f - (-dy / (u * 0.8f)).coerceIn(0f, 0.45f))
            if (!isInsectFlying || mood == CharacterMood.SLEEPING) {
                drawOval(
                    color = Color(0xFF1D3B16).copy(alpha = 0.22f),
                    topLeft = Offset(cx - u * 0.34f * shadowScale, baseCy + u * 0.48f),
                    size = Size(u * 0.68f * shadowScale, u * 0.14f * shadowScale),
                )
            }

            val face = FaceState(
                blink = isBlinking,
                sleeping = mood == CharacterMood.SLEEPING,
                happy = mood == CharacterMood.DANCING || mood == CharacterMood.BODY_TICKLE || mood == CharacterMood.BELLY_FALL || mood == CharacterMood.HAPPY_JUMP,
                startled = mood == CharacterMood.HEAD_TAP,
                mouthOpen = when (mood) {
                    CharacterMood.SOUND_PLAYING -> 0.65f + 0.35f * kotlin.math.abs(sin(fastPhase))
                    CharacterMood.EATING -> 0.4f + 0.5f * kotlin.math.abs(sin(fastPhase))
                    CharacterMood.REPEATING -> (0.25f + voiceAmplitude * 0.75f).coerceIn(0f, 1f)
                    CharacterMood.BELLY_FALL, CharacterMood.BODY_TICKLE -> 0.85f
                    else -> 0f
                },
                wingFlap = if (isInsectFlying || animalId == AnimalId.PARROT) sin(fastPhase * 1.8f) else sin(phase),
                tailWag = sin(fastPhase),
                armWave = if (mood == CharacterMood.DANCING || mood == CharacterMood.HAPPY_JUMP || mood == CharacterMood.FEET_HOP) sin(fastPhase) else sin(phase) * 0.35f,
            )

            withTransform({
                translate(left = dx, top = dy)
                rotate(degrees = rotDeg, pivot = Offset(cx, baseCy))
                scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset(cx, baseCy + u * 0.15f))
            }) {
                when (animalId) {
                    AnimalId.LION -> drawLion(cx, baseCy, u, face)
                    AnimalId.CAT -> drawCat(cx, baseCy, u, face)
                    AnimalId.DOG -> drawDog(cx, baseCy, u, face)
                    AnimalId.PARROT -> drawParrot(cx, baseCy, u, face)
                    AnimalId.ELEPHANT -> drawElephant(cx, baseCy, u, face)
                    AnimalId.MONKEY -> drawMonkey(cx, baseCy, u, face)
                    AnimalId.COW -> drawCow(cx, baseCy, u, face)
                    AnimalId.BUFFALO -> drawBuffalo(cx, baseCy, u, face)
                    AnimalId.TIGER -> drawTiger(cx, baseCy, u, face)
                    AnimalId.ZEBRA -> drawZebra(cx, baseCy, u, face)
                    AnimalId.CAMEL -> drawCamel(cx, baseCy, u, face)
                    AnimalId.RABBIT -> drawRabbit(cx, baseCy, u, face)
                    AnimalId.SNAKE -> drawSnake(cx, baseCy, u, face)
                    AnimalId.BUTTERFLY -> drawButterfly(cx, baseCy, u, face)
                    AnimalId.ANT -> drawAnt(cx, baseCy, u, face)
                    AnimalId.BEE -> drawBee(cx, baseCy, u, face)
                }
            }

            // Extra playful overlay effects!
            when (mood) {
                CharacterMood.DANCING -> {
                    drawMusicNote(Offset(cx - u * 0.44f, baseCy - u * (0.28f + floatY * 0.14f)), u * 0.085f, Color(0xFFFFD12E))
                    drawMusicNote(Offset(cx + u * 0.44f, baseCy - u * (0.36f - floatY * 0.14f)), u * 0.075f, Color(0xFFFF5C8D))
                }
                CharacterMood.HEAD_TAP -> {
                    drawStarShape(Offset(cx - u * 0.24f, baseCy - u * 0.44f + sin(fastPhase) * u * 0.03f), u * 0.075f, Color(0xFFFFD12E))
                    drawStarShape(Offset(cx + u * 0.24f, baseCy - u * 0.44f - sin(fastPhase) * u * 0.03f), u * 0.068f, Color(0xFFFF9F1C))
                }
                CharacterMood.HAPPY_JUMP, CharacterMood.SOUND_PLAYING -> {
                    drawStarShape(Offset(cx - u * 0.42f, baseCy - u * 0.24f), u * 0.065f, Color(0xFFFFD12E))
                    drawStarShape(Offset(cx + u * 0.42f, baseCy - u * 0.28f), u * 0.065f, Color(0xFF38BDF8))
                }
                CharacterMood.EATING, CharacterMood.BODY_TICKLE -> {
                    drawHeartShape(Offset(cx + u * 0.34f, baseCy - u * (0.26f + floatY * 0.12f)), u * 0.075f, Color(0xFFFF5C8D))
                    drawHeartShape(Offset(cx - u * 0.34f, baseCy - u * (0.20f + (1f - floatY) * 0.12f)), u * 0.060f, Color(0xFFFF85A8))
                }
                CharacterMood.SLEEPING -> {
                    // Cozy gentle floating star sparkles
                    drawStarShape(Offset(cx + u * 0.32f, baseCy - u * (0.28f + floatY * 0.1f)), u * 0.06f, Color(0xFFFFEAA0))
                    drawStarShape(Offset(cx + u * 0.42f, baseCy - u * (0.42f + floatY * 0.1f)), u * 0.045f, Color(0xFFFFEAA0).copy(alpha = 0.7f))
                }
                else -> Unit
            }
        }
    }
}
