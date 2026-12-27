package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.screens.AnimalFriendsScreen
import com.example.ui.screens.AnimalQuizScreen
import com.example.ui.screens.AnimalStageScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsectWorldScreen
import com.example.ui.screens.ParentControlScreen
import com.example.ui.screens.TalkingParrotScreen
import com.example.ui.screens.TimeUpLockScreen
import com.example.ui.theme.AnimalVoiceTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AnimalVoiceTheme {
                AnimalVoiceApp(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.stopActiveLoops()
    }
}

@Composable
fun AnimalVoiceApp(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isRecording by viewModel.voiceEngine.isRecording.collectAsStateWithLifecycle()
    val isRepeating by viewModel.voiceEngine.isRepeating.collectAsStateWithLifecycle()
    val voiceAmplitude by viewModel.voiceEngine.amplitude.collectAsStateWithLifecycle()
    val currentRepeatIndex by viewModel.voiceEngine.currentRepeatIndex.collectAsStateWithLifecycle()

    if (uiState.isTimeUpLocked && uiState.currentScreen != AppScreen.PARENT_CONTROL) {
        TimeUpLockScreen(
            onOpenParentControl = { viewModel.navigateTo(AppScreen.PARENT_CONTROL) },
            modifier = Modifier.fillMaxSize(),
        )
        return
    }

    Crossfade(
        targetState = uiState.currentScreen,
        animationSpec = tween(durationMillis = 220),
        label = "screen_crossfade",
        modifier = Modifier.fillMaxSize(),
    ) { screen ->
        when (screen) {
            AppScreen.HOME -> HomeScreen(
                settings = settings,
                timeRemainingSeconds = uiState.timeRemainingSeconds,
                onOpenAnimal = { id -> viewModel.navigateTo(AppScreen.STAGE, id) },
                onNavigate = { target -> viewModel.navigateTo(target) },
            )
            AppScreen.STAGE -> AnimalStageScreen(
                uiState = uiState,
                settings = settings,
                isRecording = isRecording,
                isRepeating = isRepeating,
                voiceAmplitude = voiceAmplitude,
                currentRepeatIndex = currentRepeatIndex,
                onBack = { viewModel.navigateTo(AppScreen.HOME) },
                onSelectAnimal = viewModel::selectAnimalOnStage,
                onPlaySound = viewModel::playCurrentAnimalSound,
                onSpeakName = { viewModel.announceAnimal(uiState.selectedAnimalId, alsoPlaySound = false) },
                onZoneTap = viewModel::handleZoneTap,
                onToggleBaby = viewModel::toggleBabyMode,
                onToggleDance = viewModel::toggleDanceMode,
                onToggleSleep = viewModel::toggleSleepMode,
                onFeed = viewModel::feedCurrentAnimal,
                onStartVoiceRepeat = viewModel::startVoiceRepeat,
                onStopVoiceRepeat = viewModel::stopVoiceRepeatAndPlay,
                onOpenParentControl = { viewModel.navigateTo(AppScreen.PARENT_CONTROL) },
            )
            AppScreen.QUIZ -> AnimalQuizScreen(
                isGuessSoundMode = false,
                question = uiState.quizQuestion,
                feedback = uiState.quizFeedback,
                settings = settings,
                onReplayPrompt = viewModel::replayQuizPrompt,
                onAnswer = viewModel::answerQuiz,
                onBack = { viewModel.navigateTo(AppScreen.HOME) },
            )
            AppScreen.GUESS_SOUND -> AnimalQuizScreen(
                isGuessSoundMode = true,
                question = uiState.quizQuestion,
                feedback = uiState.quizFeedback,
                settings = settings,
                onReplayPrompt = viewModel::replayQuizPrompt,
                onAnswer = viewModel::answerQuiz,
                onBack = { viewModel.navigateTo(AppScreen.HOME) },
            )
            AppScreen.TALKING_PARROT -> TalkingParrotScreen(
                settings = settings,
                isRecording = isRecording,
                isRepeating = isRepeating,
                amplitude = voiceAmplitude,
                currentRepeatIndex = currentRepeatIndex,
                onStartRecording = viewModel::startVoiceRepeat,
                onStopAndRepeat = viewModel::stopVoiceRepeatAndPlay,
                onOpenParentControl = { viewModel.navigateTo(AppScreen.PARENT_CONTROL) },
                onBack = { viewModel.navigateTo(AppScreen.HOME) },
            )
            AppScreen.FRIENDS -> AnimalFriendsScreen(
                settings = settings,
                friendsDancing = uiState.friendsDancing,
                activeFriendId = uiState.activeFriendId,
                onTapFriend = viewModel::tapFriendAnimal,
                onToggleDanceAll = viewModel::toggleFriendsDance,
                onBack = { viewModel.navigateTo(AppScreen.HOME) },
            )
            AppScreen.INSECT_WORLD -> InsectWorldScreen(
                settings = settings,
                activeInsectId = uiState.activeFriendId,
                onTapInsect = viewModel::speakInsectFact,
                onBack = { viewModel.navigateTo(AppScreen.HOME) },
            )
            AppScreen.PARENT_CONTROL -> ParentControlScreen(
                unlocked = uiState.parentUnlocked,
                pinError = uiState.pinError,
                pinChangeSuccess = uiState.pinChangeSuccess,
                settings = settings,
                timeRemainingSeconds = uiState.timeRemainingSeconds,
                onSubmitPin = viewModel::submitPin,
                onClearPinError = viewModel::clearPinError,
                onChangePin = viewModel::changePin,
                onUpdateSettings = viewModel.settingsRepo::update,
                onUpdateTimeLimit = viewModel::updateTimeLimit,
                onSetVolume = viewModel::setVolume,
                onPreviewVolume = viewModel::playVolumePreview,
                onBack = { viewModel.navigateTo(AppScreen.HOME) },
            )
        }
    }
}
