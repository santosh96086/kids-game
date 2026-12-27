package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ParentSettings
import com.example.model.AnimalCatalog
import com.example.model.AnimalId
import com.example.model.CharacterMood
import com.example.model.LanguageMode
import com.example.ui.QuizFeedback
import com.example.ui.QuizQuestion
import com.example.ui.characters.AnimalCharacterView
import com.example.ui.components.BigPillButton
import com.example.ui.components.BundledBackdropImage
import com.example.ui.components.RoundNavButton
import com.example.ui.theme.KidPalette
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SunnyOrange
import com.example.ui.theme.SunnyOrangeDark
import com.example.ui.theme.WarmCocoa

@Composable
fun AnimalQuizScreen(
    isGuessSoundMode: Boolean,
    question: QuizQuestion?,
    feedback: QuizFeedback,
    settings: ParentSettings,
    onReplayPrompt: () -> Unit,
    onAnswer: (AnimalId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    if (question == null) return

    val targetInfo = AnimalCatalog.get(question.target)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    if (isGuessSoundMode) listOf(Color(0xFFFFF3C7), Color(0xFFFFE5B8), Color(0xFFE7F9EE))
                    else listOf(Color(0xFFFFE5EE), Color(0xFFFFF6DE), Color(0xFFE3F2FF))
                )
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                RoundNavButton(onClick = onBack, testTag = "quiz_back_button")
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (isGuessSoundMode) "Guess the Sound" else "Animal Quiz",
                    style = MaterialTheme.typography.headlineLarge.copy(color = WarmCocoa),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = KidPalette.SunshineGold,
                    modifier = Modifier.border(2.dp, Color.White, RoundedCornerShape(18.dp)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFF7C4A00), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("${settings.starsEarned}", style = MaterialTheme.typography.titleMedium, color = WarmCocoa)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Prompt Card
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        3.dp,
                        if (isGuessSoundMode) SunnyOrange else KidPalette.BerryPink,
                        RoundedCornerShape(28.dp),
                    ),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(18.dp),
                ) {
                    if (isGuessSoundMode) {
                        Text(
                            text = if (settings.languageMode == LanguageMode.ENGLISH) "Listen & pick the animal!" else "आवाज सुनकर जानवर पहचानो!",
                            style = MaterialTheme.typography.titleLarge.copy(color = WarmCocoa),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(10.dp))
                        BigPillButton(
                            text = if (settings.languageMode == LanguageMode.HINDI) "आवाज फिर सुनो" else "Play Sound Again",
                            icon = Icons.Rounded.VolumeUp,
                            topColor = SunnyOrange,
                            bottomColor = SunnyOrangeDark,
                            onClick = onReplayPrompt,
                            testTag = "quiz_replay_sound",
                        )
                    } else {
                        Text(
                            text = if (settings.languageMode == LanguageMode.ENGLISH) "Where is the..." else "पहचानो, कहां है...",
                            style = MaterialTheme.typography.titleMedium.copy(color = WarmCocoa.copy(alpha = 0.7f)),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = targetInfo.displayName(settings.languageMode),
                            style = MaterialTheme.typography.displayMedium.copy(color = KidPalette.BerryPink),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        BigPillButton(
                            text = if (settings.languageMode == LanguageMode.HINDI) "नाम फिर सुनो" else "Hear Name",
                            icon = Icons.Rounded.VolumeUp,
                            topColor = KidPalette.BerryPink,
                            bottomColor = KidPalette.BerryShadow,
                            onClick = onReplayPrompt,
                            testTag = "quiz_replay_name",
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Feedback Banner
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.height(40.dp),
            ) {
                when (feedback) {
                    QuizFeedback.CORRECT -> Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MeadowGreen,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("शाबाश! Great Job! +1 ★", style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
                        }
                    }
                    QuizFeedback.TRY_AGAIN -> Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SunnyOrange,
                    ) {
                        Text(
                            text = "फिर से कोशिश करो! Try again!",
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                    QuizFeedback.NONE -> Unit
                }
            }

            Spacer(Modifier.height(8.dp))

            // 2x2 Big Animated Options Grid
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                for (rowIdx in 0..1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    ) {
                        for (colIdx in 0..1) {
                            val optId = question.options[rowIdx * 2 + colIdx]
                            val info = AnimalCatalog.get(optId)
                            val isRight = feedback == QuizFeedback.CORRECT && optId == question.target
                            val borderColor = if (isRight) MeadowGreen else Color.White
                            Surface(
                                onClick = { onAnswer(optId) },
                                shape = RoundedCornerShape(26.dp),
                                color = if (isRight) Color(0xFFD6F9E2) else info.cardBg,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .testTag("quiz_option_${optId.name.lowercase()}")
                                    .border(if (isRight) 4.dp else 3.dp, borderColor, RoundedCornerShape(26.dp)),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxSize().padding(8.dp),
                                ) {
                                    AnimalCharacterView(
                                        animalId = optId,
                                        mood = if (isRight) CharacterMood.HAPPY_JUMP else CharacterMood.IDLE,
                                        modifier = Modifier.weight(1f).fillMaxWidth(),
                                    )
                                    Text(
                                        text = when (settings.languageMode) {
                                            LanguageMode.HINDI -> info.nameHi
                                            LanguageMode.ENGLISH -> info.nameEn
                                            LanguageMode.BOTH -> "${info.nameEn} • ${info.nameHi}"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(color = WarmCocoa, fontSize = 14.sp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TalkingParrotScreen(
    settings: ParentSettings,
    isRecording: Boolean,
    isRepeating: Boolean,
    amplitude: Float,
    currentRepeatIndex: Int,
    onStartRecording: () -> Unit,
    onStopAndRepeat: () -> Unit,
    onOpenParentControl: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var showConsent by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartRecording()
    }

    val pulseScale by animateFloatAsState(
        targetValue = if (isRecording || isRepeating) 1f + amplitude * 0.25f else 1f,
        animationSpec = spring(dampingRatio = 0.5f),
        label = "parrot_pulse",
    )

    fun handleMicPress() {
        if (isRecording) {
            onStopAndRepeat()
            return
        }
        if (!settings.voiceRepeatEnabled || !settings.micAllowedByParent) {
            showConsent = true
            return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) onStartRecording() else showConsent = true
    }

    Box(modifier = modifier.fillMaxSize()) {
        BundledBackdropImage(
            resId = R.drawable.img_bg_meadow_1798353148224,
            contentDescription = "Sunny jungle meadow for Talking Parrot",
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                RoundNavButton(onClick = onBack, testTag = "parrot_back_button")
                Spacer(Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    modifier = Modifier.weight(1f).border(2.5.dp, MeadowGreen, RoundedCornerShape(22.dp)),
                ) {
                    Text(
                        text = if (settings.languageMode == LanguageMode.ENGLISH) "Talking Parrot" else "बोलने वाला तोता",
                        style = MaterialTheme.typography.headlineMedium.copy(color = WarmCocoa),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Repeat Count & Privacy Pill
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 4.dp,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = MeadowGreenDark, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Private • Repeats ${settings.repeatCount}× on phone",
                        style = MaterialTheme.typography.labelMedium.copy(color = WarmCocoa),
                    )
                }
            }

            // Big Animated Talking Parrot
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                if (isRecording || isRepeating) {
                    Box(
                        modifier = Modifier
                            .size(250.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background((if (isRecording) KidPalette.CoralRed else KidPalette.SunshineGold).copy(alpha = 0.25f))
                            .border(4.dp, if (isRecording) KidPalette.CoralRed else KidPalette.SunshineGold, CircleShape),
                    )
                }
                AnimalCharacterView(
                    animalId = AnimalId.PARROT,
                    mood = when {
                        isRecording -> CharacterMood.LISTENING
                        isRepeating -> CharacterMood.REPEATING
                        else -> CharacterMood.IDLE
                    },
                    voiceAmplitude = amplitude,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(12.dp),
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.42f),
                modifier = Modifier.padding(bottom = 12.dp),
            ) {
                Text(
                    text = when {
                        isRecording -> "बोलो! Tap button when done!"
                        isRepeating -> "Repeat $currentRepeatIndex / ${settings.repeatCount}!"
                        else -> "माइक दबाएं और कुछ बोलें! (Tap Mic & Talk)"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    textAlign = TextAlign.Center,
                )
            }

            // Giant Glowing Microphone Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(92.dp)
                    .scale(if (isRecording) pulseScale else 1f)
                    .shadow(12.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            if (isRecording) listOf(KidPalette.CoralRed, KidPalette.CoralShadow)
                            else listOf(KidPalette.BerryPink, KidPalette.BerryShadow)
                        )
                    )
                    .border(4.dp, Color.White, CircleShape)
                    .testTag("parrot_mic_button")
                    .clickable(onClick = ::handleMicPress),
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = if (isRecording) "Stop recording" else "Start talking",
                    tint = Color.White,
                    modifier = Modifier.size(44.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
        }
    }

    if (showConsent) {
        val allowed = settings.voiceRepeatEnabled && settings.micAllowedByParent
        AlertDialog(
            onDismissRequest = { showConsent = false },
            title = { Text(if (allowed) "Parent Consent • Microphone" else "Mic Disabled in Settings") },
            text = {
                Text(
                    if (allowed) {
                        "Talking Parrot listens only in temporary device memory and repeats in a funny cartoon voice ${settings.repeatCount} times. Zero cloud uploads."
                    } else {
                        "Enable Voice Repeat and Microphone permission in Parent Control to play Talking Parrot."
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    showConsent = false
                    if (allowed) launcher.launch(Manifest.permission.RECORD_AUDIO) else onOpenParentControl()
                }) {
                    Text(if (allowed) "Allow & Talk" else "Parent Control")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConsent = false }) { Text("Cancel") }
            },
        )
    }
}
