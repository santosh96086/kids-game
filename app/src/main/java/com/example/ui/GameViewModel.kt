package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AnimalSoundEngine
import com.example.audio.BilingualSpeechEngine
import com.example.audio.VoiceRepeatEngine
import com.example.data.ParentSettings
import com.example.data.ParentSettingsRepository
import com.example.model.AnimalCatalog
import com.example.model.AnimalId
import com.example.model.AppScreen
import com.example.model.CharacterMood
import com.example.model.LanguageMode
import com.example.model.TouchZone
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BubbleMessage(
    val textPrimary: String,
    val textSecondary: String = "",
    val isReaction: Boolean = false,
)

data class GameUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val selectedAnimalId: AnimalId = AnimalId.LION,
    val mood: CharacterMood = CharacterMood.IDLE,
    val isBabyMode: Boolean = false,
    val isSleeping: Boolean = false,
    val isDancing: Boolean = false,
    val bubble: BubbleMessage? = null,
    val bodyTapCounter: Int = 0,
    val feedSnackVisible: Boolean = false,
    val parentUnlocked: Boolean = false,
    val pinError: Boolean = false,
    val pinChangeSuccess: Boolean = false,
    val timeRemainingSeconds: Int? = null,
    val isTimeUpLocked: Boolean = false,
    val quizQuestion: QuizQuestion? = null,
    val quizFeedback: QuizFeedback = QuizFeedback.NONE,
    val friendsDancing: Boolean = false,
    val activeFriendId: AnimalId? = null,
)

data class QuizQuestion(
    val target: AnimalId,
    val options: List<AnimalId>,
)

enum class QuizFeedback { NONE, CORRECT, TRY_AGAIN }

class GameViewModel(application: Application) : AndroidViewModel(application) {
    val settingsRepo = ParentSettingsRepository(application)
    val settings: StateFlow<ParentSettings> = settingsRepo.settings

    val soundEngine = AnimalSoundEngine()
    val speechEngine = BilingualSpeechEngine(application)
    val voiceEngine = VoiceRepeatEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var moodResetJob: Job? = null
    private var timerJob: Job? = null

    init {
        syncVolumes(settings.value.volume)
        viewModelScope.launch {
            settings.collect { s ->
                syncVolumes(s.volume)
            }
        }
        startOrRestartTimer(settings.value.playTimeLimitMinutes)
    }

    private fun syncVolumes(v: Float) {
        soundEngine.volume = v
        speechEngine.volume = v
        voiceEngine.volume = v
    }

    fun navigateTo(screen: AppScreen, animalId: AnimalId? = null) {
        stopActiveLoops()
        _uiState.update { state ->
            state.copy(
                currentScreen = screen,
                selectedAnimalId = animalId ?: state.selectedAnimalId,
                mood = CharacterMood.IDLE,
                isSleeping = false,
                isDancing = false,
                friendsDancing = false,
                activeFriendId = null,
                bubble = null,
                feedSnackVisible = false,
                pinError = false,
                pinChangeSuccess = false,
                parentUnlocked = if (screen == AppScreen.PARENT_CONTROL) false else state.parentUnlocked,
                quizQuestion = if (screen == AppScreen.QUIZ || screen == AppScreen.GUESS_SOUND) newQuizQuestion() else state.quizQuestion,
                quizFeedback = QuizFeedback.NONE,
            )
        }
        when (screen) {
            AppScreen.STAGE -> {
                val target = animalId ?: _uiState.value.selectedAnimalId
                announceAnimal(target, alsoPlaySound = true)
            }
            AppScreen.GUESS_SOUND -> {
                _uiState.value.quizQuestion?.let { q ->
                    viewModelScope.launch {
                        delay(260)
                        soundEngine.playAnimalSound(q.target, isBaby = false)
                    }
                }
            }
            AppScreen.QUIZ -> {
                _uiState.value.quizQuestion?.let { q ->
                    val info = AnimalCatalog.get(q.target)
                    viewModelScope.launch {
                        delay(250)
                        speechEngine.speak(
                            textHi = "${info.nameHi} कहां है?",
                            textEn = "Where is the ${info.nameEn}?",
                            languageMode = settings.value.languageMode,
                            cutePitch = true,
                        )
                    }
                }
            }
            else -> Unit
        }
    }

    fun selectAnimalOnStage(id: AnimalId) {
        if (_uiState.value.selectedAnimalId == id) return
        stopActiveLoops()
        _uiState.update {
            it.copy(
                selectedAnimalId = id,
                mood = CharacterMood.IDLE,
                isSleeping = false,
                isDancing = false,
                feedSnackVisible = false,
                bubble = null,
            )
        }
        announceAnimal(id, alsoPlaySound = true)
    }

    fun announceAnimal(id: AnimalId, alsoPlaySound: Boolean = false) {
        val info = AnimalCatalog.get(id)
        val lang = settings.value.languageMode
        val baby = _uiState.value.isBabyMode && settings.value.babyModeEnabled
        _uiState.update {
            it.copy(
                bubble = BubbleMessage(
                    textPrimary = info.displayName(lang, baby),
                    textSecondary = if (lang == LanguageMode.ENGLISH) info.soundLabelEn else info.soundLabelHi,
                )
            )
        }
        if (alsoPlaySound) {
            playCurrentAnimalSound()
        } else {
            speechEngine.speak(
                textHi = if (baby) info.babyNameHi else info.nameHi,
                textEn = if (baby) info.babyNameEn else info.nameEn,
                languageMode = lang,
                cutePitch = baby,
            )
        }
    }

    fun playCurrentAnimalSound() {
        val state = _uiState.value
        val info = AnimalCatalog.get(state.selectedAnimalId)
        val baby = state.isBabyMode && settings.value.babyModeEnabled
        val lang = settings.value.languageMode
        if (state.isSleeping) {
            _uiState.update { it.copy(isSleeping = false) }
            soundEngine.stopAll()
        }
        if (state.isDancing) {
            _uiState.update { it.copy(isDancing = false) }
            soundEngine.stopAll()
        }
        _uiState.update {
            it.copy(
                mood = CharacterMood.SOUND_PLAYING,
                bubble = BubbleMessage(
                    textPrimary = when (lang) {
                        LanguageMode.HINDI -> info.soundLabelHi
                        LanguageMode.ENGLISH -> info.soundLabelEn
                        LanguageMode.BOTH -> "${info.soundLabelEn} ${info.soundLabelHi}"
                    },
                    textSecondary = info.displayName(lang, baby),
                ),
            )
        }
        soundEngine.playAnimalSound(state.selectedAnimalId, isBaby = baby)
        scheduleMoodReset(1350)
    }

    fun handleZoneTap(zone: TouchZone) {
        if (!settings.value.touchReactionsEnabled) {
            playCurrentAnimalSound()
            return
        }
        val state = _uiState.value
        if (state.isSleeping) {
            _uiState.update { it.copy(isSleeping = false) }
            soundEngine.stopAll()
        }
        if (state.isDancing) {
            _uiState.update { it.copy(isDancing = false) }
            soundEngine.stopAll()
        }
        val variant = state.bodyTapCounter
        val reaction = AnimalCatalog.touchReactionFor(zone, variant)
        val lang = settings.value.languageMode
        _uiState.update {
            it.copy(
                mood = reaction.mood,
                bodyTapCounter = it.bodyTapCounter + 1,
                bubble = BubbleMessage(
                    textPrimary = when (lang) {
                        LanguageMode.HINDI -> reaction.textHi
                        LanguageMode.ENGLISH -> reaction.textEn
                        LanguageMode.BOTH -> reaction.textHi
                    },
                    textSecondary = if (lang == LanguageMode.BOTH) reaction.textEn else "",
                    isReaction = true,
                ),
            )
        }
        soundEngine.playBoing()
        speechEngine.speak(
            textHi = reaction.textHi,
            textEn = reaction.textEn,
            languageMode = lang,
            cutePitch = true,
        )
        scheduleMoodReset(1850)
    }

    fun toggleBabyMode() {
        if (!settings.value.babyModeEnabled) return
        val next = !_uiState.value.isBabyMode
        _uiState.update { it.copy(isBabyMode = next) }
        announceAnimal(_uiState.value.selectedAnimalId, alsoPlaySound = true)
    }

    fun toggleDanceMode() {
        if (!settings.value.danceEnabled) return
        val next = !_uiState.value.isDancing
        stopActiveLoops()
        if (next) {
            _uiState.update {
                it.copy(
                    isDancing = true,
                    isSleeping = false,
                    mood = CharacterMood.DANCING,
                    bubble = BubbleMessage(
                        textPrimary = "चलो डांस करें!",
                        textSecondary = "Dance Party!",
                    ),
                )
            }
            soundEngine.startDanceBeat()
        } else {
            _uiState.update { it.copy(isDancing = false, mood = CharacterMood.IDLE, bubble = null) }
        }
    }

    fun toggleSleepMode() {
        if (!settings.value.sleepModeEnabled) return
        val next = !_uiState.value.isSleeping
        stopActiveLoops()
        if (next) {
            _uiState.update {
                it.copy(
                    isSleeping = true,
                    isDancing = false,
                    mood = CharacterMood.SLEEPING,
                    bubble = BubbleMessage(
                        textPrimary = "ज़ज़्ज़... शुभ रात्रि!",
                        textSecondary = "Zzz... Sweet Dreams!",
                    ),
                )
            }
            soundEngine.startSnoreLoop()
        } else {
            _uiState.update { it.copy(isSleeping = false, mood = CharacterMood.IDLE, bubble = null) }
        }
    }

    fun feedCurrentAnimal() {
        if (!settings.value.feedingEnabled) return
        stopActiveLoops()
        val info = AnimalCatalog.get(_uiState.value.selectedAnimalId)
        val lang = settings.value.languageMode
        _uiState.update {
            it.copy(
                isSleeping = false,
                isDancing = false,
                mood = CharacterMood.EATING,
                feedSnackVisible = true,
                bubble = BubbleMessage(
                    textPrimary = "यम यम! स्वादिष्ट!",
                    textSecondary = if (lang == LanguageMode.HINDI) info.foodHi else "Yummy ${info.foodEn}!",
                ),
            )
        }
        soundEngine.playCrunch()
        viewModelScope.launch {
            delay(650)
            speechEngine.speak(
                textHi = "यम यम! बहुत स्वादिष्ट!",
                textEn = "Yummy! Thank you!",
                languageMode = lang,
                cutePitch = true,
            )
            delay(1300)
            _uiState.update { it.copy(feedSnackVisible = false, mood = CharacterMood.HAPPY_JUMP) }
            delay(750)
            _uiState.update { if (it.mood == CharacterMood.HAPPY_JUMP) it.copy(mood = CharacterMood.IDLE) else it }
        }
    }

    fun startVoiceRepeat() {
        val s = settings.value
        if (!s.voiceRepeatEnabled || !s.micAllowedByParent) return
        stopActiveLoops()
        _uiState.update {
            it.copy(
                isSleeping = false,
                isDancing = false,
                mood = CharacterMood.LISTENING,
                bubble = BubbleMessage(
                    textPrimary = "बोलो, मैं सुन रहा हूं!",
                    textSecondary = "Speak now!",
                ),
            )
        }
        voiceEngine.startRecording(repeatCount = s.repeatCount) {
            _uiState.update {
                if (it.mood == CharacterMood.LISTENING || it.mood == CharacterMood.REPEATING) {
                    it.copy(mood = CharacterMood.IDLE, bubble = null)
                } else it
            }
        }
    }

    fun stopVoiceRepeatAndPlay() {
        val count = settings.value.repeatCount
        _uiState.update {
            it.copy(
                mood = CharacterMood.REPEATING,
                bubble = BubbleMessage(
                    textPrimary = "मजेदार आवाज रिपीट ($count×)!",
                    textSecondary = "Repeating your voice!",
                ),
            )
        }
        voiceEngine.stopRecordingAndRepeat(repeatCount = count)
    }

    // --- Friends & Insect World ---
    fun tapFriendAnimal(id: AnimalId) {
        val info = AnimalCatalog.get(id)
        _uiState.update { it.copy(activeFriendId = id) }
        soundEngine.playAnimalSound(id, isBaby = false)
        viewModelScope.launch {
            delay(250)
            speechEngine.speak(
                textHi = info.nameHi,
                textEn = info.nameEn,
                languageMode = settings.value.languageMode,
                cutePitch = true,
                flush = false,
            )
            delay(1300)
            _uiState.update { if (it.activeFriendId == id) it.copy(activeFriendId = null) else it }
        }
    }

    fun toggleFriendsDance() {
        val next = !_uiState.value.friendsDancing
        _uiState.update { it.copy(friendsDancing = next) }
        if (next) soundEngine.startDanceBeat() else soundEngine.stopAll()
    }

    fun speakInsectFact(id: AnimalId) {
        val info = AnimalCatalog.get(id)
        _uiState.update { it.copy(activeFriendId = id) }
        soundEngine.playAnimalSound(id, isBaby = false)
        viewModelScope.launch {
            delay(350)
            speechEngine.speak(
                textHi = info.funFactHi,
                textEn = info.funFactEn,
                languageMode = settings.value.languageMode,
                cutePitch = true,
            )
            delay(1800)
            _uiState.update { if (it.activeFriendId == id) it.copy(activeFriendId = null) else it }
        }
    }

    // --- Quiz & Guess the Sound ---
    private fun newQuizQuestion(): QuizQuestion {
        val allIds = AnimalCatalog.all.map { it.id }.shuffled()
        val options = allIds.take(4)
        return QuizQuestion(target = options.random(), options = options)
    }

    fun replayQuizPrompt() {
        val q = _uiState.value.quizQuestion ?: return
        val info = AnimalCatalog.get(q.target)
        if (_uiState.value.currentScreen == AppScreen.GUESS_SOUND) {
            soundEngine.playAnimalSound(q.target, isBaby = false)
        } else {
            speechEngine.speak(
                textHi = "${info.nameHi} कहां है?",
                textEn = "Where is the ${info.nameEn}?",
                languageMode = settings.value.languageMode,
                cutePitch = true,
            )
        }
    }

    fun answerQuiz(chosen: AnimalId) {
        val q = _uiState.value.quizQuestion ?: return
        if (_uiState.value.quizFeedback == QuizFeedback.CORRECT) return
        if (chosen == q.target) {
            settingsRepo.addStar(1)
            soundEngine.playCorrectChime()
            _uiState.update { it.copy(quizFeedback = QuizFeedback.CORRECT) }
            speechEngine.speak(
                textHi = "शाबाश! बिल्कुल सही!",
                textEn = "Great job! You got it!",
                languageMode = settings.value.languageMode,
                cutePitch = true,
            )
            viewModelScope.launch {
                delay(1650)
                val next = newQuizQuestion()
                _uiState.update { it.copy(quizQuestion = next, quizFeedback = QuizFeedback.NONE) }
                if (_uiState.value.currentScreen == AppScreen.GUESS_SOUND) {
                    soundEngine.playAnimalSound(next.target, isBaby = false)
                } else {
                    val info = AnimalCatalog.get(next.target)
                    speechEngine.speak(
                        textHi = "${info.nameHi} कहां है?",
                        textEn = "Where is the ${info.nameEn}?",
                        languageMode = settings.value.languageMode,
                        cutePitch = true,
                    )
                }
            }
        } else {
            soundEngine.playGentleOops()
            _uiState.update { it.copy(quizFeedback = QuizFeedback.TRY_AGAIN) }
            viewModelScope.launch {
                delay(900)
                _uiState.update { if (it.quizFeedback == QuizFeedback.TRY_AGAIN) it.copy(quizFeedback = QuizFeedback.NONE) else it }
            }
        }
    }

    // --- Parent Control & Timer ---
    fun submitPin(pin: String) {
        if (settingsRepo.verifyPin(pin)) {
            _uiState.update {
                it.copy(
                    parentUnlocked = true,
                    pinError = false,
                    isTimeUpLocked = false,
                )
            }
        } else {
            soundEngine.playGentleOops()
            _uiState.update { it.copy(pinError = true) }
        }
    }

    fun clearPinError() {
        _uiState.update { it.copy(pinError = false) }
    }

    fun changePin(newPin: String) {
        if (settingsRepo.setPin(newPin)) {
            soundEngine.playCorrectChime()
            _uiState.update { it.copy(pinChangeSuccess = true) }
        }
    }

    fun updateTimeLimit(minutes: Int) {
        settingsRepo.update { it.copy(playTimeLimitMinutes = minutes) }
        startOrRestartTimer(minutes)
    }

    private fun startOrRestartTimer(minutes: Int) {
        timerJob?.cancel()
        if (minutes <= 0) {
            _uiState.update { it.copy(timeRemainingSeconds = null, isTimeUpLocked = false) }
            return
        }
        var remaining = minutes * 60
        _uiState.update { it.copy(timeRemainingSeconds = remaining, isTimeUpLocked = false) }
        timerJob = viewModelScope.launch {
            while (remaining > 0) {
                delay(1000)
                remaining--
                _uiState.update { it.copy(timeRemainingSeconds = remaining) }
            }
            stopActiveLoops()
            _uiState.update { it.copy(isTimeUpLocked = true, isDancing = false, isSleeping = false) }
        }
    }

    fun setVolume(v: Float) {
        settingsRepo.update { it.copy(volume = v.coerceIn(0f, 1f)) }
    }

    fun playVolumePreview() {
        soundEngine.playCorrectChime()
    }

    private fun scheduleMoodReset(delayMs: Long) {
        moodResetJob?.cancel()
        moodResetJob = viewModelScope.launch {
            delay(delayMs)
            _uiState.update {
                if (!it.isSleeping && !it.isDancing && it.mood != CharacterMood.LISTENING && it.mood != CharacterMood.REPEATING) {
                    it.copy(mood = CharacterMood.IDLE)
                } else it
            }
        }
    }

    fun stopActiveLoops() {
        moodResetJob?.cancel()
        soundEngine.stopAll()
        speechEngine.stop()
        voiceEngine.stopAll()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        soundEngine.stopAll()
        speechEngine.release()
        voiceEngine.clearBuffer()
    }
}
