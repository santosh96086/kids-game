package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.example.model.TouchZone
import com.example.ui.GameUiState
import com.example.ui.characters.AnimalCharacterView
import com.example.ui.components.BundledBackdropImage
import com.example.ui.components.FloatingSpeechBubble
import com.example.ui.components.RoundNavButton
import com.example.ui.components.ToyActionButton
import com.example.ui.theme.KidPalette
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunnyOrange
import com.example.ui.theme.SunnyOrangeDark
import com.example.ui.theme.WarmCocoa
import kotlinx.coroutines.launch

@Composable
fun AnimalStageScreen(
    uiState: GameUiState,
    settings: ParentSettings,
    isRecording: Boolean,
    isRepeating: Boolean,
    voiceAmplitude: Float,
    currentRepeatIndex: Int,
    onBack: () -> Unit,
    onSelectAnimal: (AnimalId) -> Unit,
    onPlaySound: () -> Unit,
    onSpeakName: () -> Unit,
    onZoneTap: (TouchZone) -> Unit,
    onToggleBaby: () -> Unit,
    onToggleDance: () -> Unit,
    onToggleSleep: () -> Unit,
    onFeed: () -> Unit,
    onStartVoiceRepeat: () -> Unit,
    onStopVoiceRepeat: () -> Unit,
    onOpenParentControl: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val animals = AnimalCatalog.all
    val initialIndex = remember { animals.indexOfFirst { it.id == uiState.selectedAnimalId }.coerceAtLeast(0) }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { animals.size })
    val scope = rememberCoroutineScope()

    var showMicConsentDialog by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onStartVoiceRepeat()
    }

    LaunchedEffect(pagerState.currentPage) {
        val currentId = animals[pagerState.currentPage].id
        if (currentId != uiState.selectedAnimalId) {
            onSelectAnimal(currentId)
        }
    }

    val currentAnimal = AnimalCatalog.get(animals[pagerState.currentPage].id)
    val isInsect = currentAnimal.id == AnimalId.BUTTERFLY || currentAnimal.id == AnimalId.ANT || currentAnimal.id == AnimalId.BEE
    val backdropRes = when {
        uiState.isSleeping -> R.drawable.img_bg_night_1798353151587
        isInsect -> R.drawable.img_bg_insects_1798353150445
        else -> R.drawable.img_bg_meadow_1798353148224
    }

    val effectiveMood = when {
        isRecording -> CharacterMood.LISTENING
        isRepeating -> CharacterMood.REPEATING
        else -> uiState.mood
    }

    fun handleMicTap() {
        if (isRecording) {
            onStopVoiceRepeat()
            return
        }
        if (!settings.voiceRepeatEnabled || !settings.micAllowedByParent) {
            showMicConsentDialog = true
            return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            onStartVoiceRepeat()
        } else {
            showMicConsentDialog = true
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Dynamic 3D Storybook Backdrop
        BundledBackdropImage(
            resId = backdropRes,
            contentDescription = "Animated animal habitat scene",
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle bottom scrim for crisp action dock readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top Header: Back + Bilingual Name Pill + Parent Control Lock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                RoundNavButton(onClick = onBack, contentDescription = "Back to Home", testTag = "stage_back_button")
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = onSpeakName,
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .border(2.5.dp, currentAnimal.accentColor, RoundedCornerShape(24.dp)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    ) {
                        Text(
                            text = currentAnimal.displayName(settings.languageMode, uiState.isBabyMode && settings.babyModeEnabled),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = WarmCocoa,
                                fontSize = 18.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.VolumeUp,
                            contentDescription = "Speak name",
                            tint = currentAnimal.accentColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                RoundNavButton(
                    onClick = onOpenParentControl,
                    icon = Icons.Rounded.Lock,
                    contentDescription = "Parent Control",
                    testTag = "stage_parent_button",
                )
            }

            // Touch zone hint pills (friendly visual cue for kids!)
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.34f),
                ) {
                    Text(
                        text = if (settings.languageMode == LanguageMode.ENGLISH) {
                            "Tap Head • Belly • Feet • Swipe ↔"
                        } else {
                            "सिर • पेट • पैर छुएं • स्वाइप ↔"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White,
                            fontSize = 12.sp,
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }

            // Floating Speech Bubble Area
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .padding(horizontal = 20.dp, vertical = 4.dp),
            ) {
                val activeBubble = when {
                    isRecording -> com.example.ui.BubbleMessage(
                        textPrimary = "बोलो, मैं सुन रहा हूं!",
                        textSecondary = "Tap Stop to hear ${settings.repeatCount}× repeat!",
                        isReaction = true,
                    )
                    isRepeating -> com.example.ui.BubbleMessage(
                        textPrimary = "हा हा! सुनो ($currentRepeatIndex/${settings.repeatCount})!",
                        textSecondary = "Cute Cartoon Repeat",
                        isReaction = true,
                    )
                    else -> uiState.bubble
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeBubble != null,
                    enter = fadeIn() + scaleIn(initialScale = 0.8f),
                    exit = fadeOut() + scaleOut(targetScale = 0.85f),
                ) {
                    if (activeBubble != null) {
                        FloatingSpeechBubble(
                            bubble = activeBubble,
                            accentColor = if (isRecording) KidPalette.CoralRed else currentAnimal.accentColor,
                        )
                    }
                }
            }

            // Central Swipeable Interactive 3D Character Stage
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    val pageAnimal = animals[page]
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    ) {
                        // Soundwave glow ring when recording or repeating voice
                        if ((isRecording || isRepeating) && page == pagerState.currentPage) {
                            Box(
                                modifier = Modifier
                                    .size((240 + voiceAmplitude * 70).dp)
                                    .scale(1f + voiceAmplitude * 0.14f)
                                    .clip(CircleShape)
                                    .background(
                                        (if (isRecording) KidPalette.CoralRed else KidPalette.SunshineGold)
                                            .copy(alpha = 0.28f)
                                    )
                                    .border(
                                        3.dp,
                                        if (isRecording) KidPalette.CoralRed else KidPalette.SunshineGold,
                                        CircleShape,
                                    ),
                            )
                        }

                        AnimalCharacterView(
                            animalId = pageAnimal.id,
                            mood = if (page == pagerState.currentPage) effectiveMood else CharacterMood.IDLE,
                            isBaby = uiState.isBabyMode && settings.babyModeEnabled,
                            voiceAmplitude = if (page == pagerState.currentPage) voiceAmplitude else 0f,
                            interactive = page == pagerState.currentPage,
                            onZoneTap = onZoneTap,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 12.dp),
                        )

                        // Yummy feeding snack pop overlay
                        androidx.compose.animation.AnimatedVisibility(
                            visible = uiState.feedSnackVisible && page == pagerState.currentPage,
                            enter = scaleIn() + fadeIn(),
                            exit = scaleOut() + fadeOut(),
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 42.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color.White,
                                shadowElevation = 8.dp,
                                modifier = Modifier.border(3.dp, MeadowGreen, RoundedCornerShape(22.dp)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                ) {
                                    Icon(Icons.Rounded.Fastfood, contentDescription = null, tint = SunnyOrange, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (settings.languageMode == LanguageMode.HINDI) pageAnimal.foodHi else pageAnimal.foodEn,
                                        style = MaterialTheme.typography.titleMedium.copy(color = WarmCocoa),
                                    )
                                }
                            }
                        }
                    }
                }

                // Side Prev / Next Swipe Buttons for tiny fingers
                if (pagerState.currentPage > 0) {
                    RoundNavButton(
                        onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous animal",
                        containerColor = Color.White.copy(alpha = 0.85f),
                        testTag = "prev_animal_button",
                        modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp),
                    )
                }
                if (pagerState.currentPage < animals.lastIndex) {
                    RoundNavButton(
                        onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next animal",
                        containerColor = Color.White.copy(alpha = 0.85f),
                        testTag = "next_animal_button",
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
                    )
                }
            }

            // Big Chunky 3D Action Dock
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
            ) {
                ToyActionButton(
                    label = if (settings.languageMode == LanguageMode.HINDI) "आवाज" else "Sound",
                    icon = Icons.Rounded.VolumeUp,
                    color = SunnyOrange,
                    shadowColor = SunnyOrangeDark,
                    onClick = onPlaySound,
                    testTag = "btn_sound",
                    compact = true,
                )
                ToyActionButton(
                    label = when {
                        isRecording -> "Stop"
                        settings.languageMode == LanguageMode.HINDI -> "बोलो"
                        else -> "Repeat"
                    },
                    icon = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    color = if (isRecording) KidPalette.CoralRed else KidPalette.BerryPink,
                    shadowColor = if (isRecording) KidPalette.CoralShadow else KidPalette.BerryShadow,
                    isActive = isRecording || isRepeating,
                    enabled = settings.voiceRepeatEnabled && settings.micAllowedByParent,
                    onClick = ::handleMicTap,
                    testTag = "btn_voice_repeat",
                    compact = false,
                )
                ToyActionButton(
                    label = if (settings.languageMode == LanguageMode.HINDI) "खाना" else "Feed",
                    icon = Icons.Rounded.Fastfood,
                    color = MeadowGreen,
                    shadowColor = MeadowGreenDark,
                    enabled = settings.feedingEnabled,
                    onClick = onFeed,
                    testTag = "btn_feed",
                    compact = true,
                )
                ToyActionButton(
                    label = if (settings.languageMode == LanguageMode.HINDI) "डांस" else "Dance",
                    icon = Icons.Rounded.MusicNote,
                    color = SkyBlue,
                    shadowColor = SkyBlueDark,
                    isActive = uiState.isDancing,
                    enabled = settings.danceEnabled,
                    onClick = onToggleDance,
                    testTag = "btn_dance",
                    compact = true,
                )
                ToyActionButton(
                    label = if (settings.languageMode == LanguageMode.HINDI) "सोना" else "Sleep",
                    icon = Icons.Rounded.Bedtime,
                    color = KidPalette.GrapePurple,
                    shadowColor = KidPalette.GrapeShadow,
                    isActive = uiState.isSleeping,
                    enabled = settings.sleepModeEnabled,
                    onClick = onToggleSleep,
                    testTag = "btn_sleep",
                    compact = true,
                )
                ToyActionButton(
                    label = if (settings.languageMode == LanguageMode.HINDI) "छोटा" else "Baby",
                    icon = Icons.Rounded.ChildCare,
                    color = KidPalette.AquaSplash,
                    shadowColor = KidPalette.AquaShadow,
                    isActive = uiState.isBabyMode,
                    enabled = settings.babyModeEnabled,
                    onClick = onToggleBaby,
                    testTag = "btn_baby",
                    compact = true,
                )
            }
        }
    }

    if (showMicConsentDialog) {
        val allowedByParent = settings.voiceRepeatEnabled && settings.micAllowedByParent
        AlertDialog(
            onDismissRequest = { showMicConsentDialog = false },
            title = {
                Text(
                    if (allowedByParent) "Parent Consent • Microphone" else "Voice Repeat Disabled",
                    style = MaterialTheme.typography.headlineMedium,
                )
            },
            text = {
                Text(
                    if (allowedByParent) {
                        "Voice Repeat records your child's voice ONLY in temporary device memory to play it back in a cute cartoon voice (${settings.repeatCount}×). Nothing is saved or uploaded anywhere."
                    } else {
                        "Voice Repeat or Microphone permission is currently turned OFF in Parent Control. A parent can turn it ON inside Parent Settings."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMicConsentDialog = false
                        if (allowedByParent) {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        } else {
                            onOpenParentControl()
                        }
                    },
                ) {
                    Text(if (allowedByParent) "Allow & Speak" else "Open Parent Control")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMicConsentDialog = false }) {
                    Text("Not Now")
                }
            },
        )
    }
}

@Composable
private fun RoundNavButton(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    containerColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        RoundNavButton(
            onClick = onClick,
            icon = icon,
            contentDescription = contentDescription,
            containerColor = containerColor,
            testTag = testTag,
        )
    }
}
