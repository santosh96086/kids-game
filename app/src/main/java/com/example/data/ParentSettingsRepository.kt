package com.example.data

import android.content.Context
import com.example.model.LanguageMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest

data class ParentSettings(
    val voiceRepeatEnabled: Boolean = true,
    val repeatCount: Int = 3,
    val micAllowedByParent: Boolean = true,
    val playTimeLimitMinutes: Int = 0, // 0 = Unlimited
    val volume: Float = 0.9f,
    val languageMode: LanguageMode = LanguageMode.BOTH,
    val touchReactionsEnabled: Boolean = true,
    val quizEnabled: Boolean = true,
    val guessSoundEnabled: Boolean = true,
    val babyModeEnabled: Boolean = true,
    val danceEnabled: Boolean = true,
    val talkingParrotEnabled: Boolean = true,
    val feedingEnabled: Boolean = true,
    val sleepModeEnabled: Boolean = true,
    val friendsEnabled: Boolean = true,
    val insectWorldEnabled: Boolean = true,
    val starsEarned: Int = 0,
)

/**
 * Local-only SharedPreferences store for Parent Control settings and kids stars.
 * No personal info or voice recordings are ever stored on disk or uploaded.
 */
class ParentSettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("animal_voice_parent_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<ParentSettings> = _settings.asStateFlow()

    init {
        if (!prefs.contains(KEY_PIN_HASH)) {
            setPin("1234")
        }
    }

    private fun loadSettings(): ParentSettings {
        val langName = prefs.getString(KEY_LANGUAGE, LanguageMode.BOTH.name)
        val language = LanguageMode.entries.firstOrNull { it.name == langName } ?: LanguageMode.BOTH
        return ParentSettings(
            voiceRepeatEnabled = prefs.getBoolean(KEY_VOICE_REPEAT, true),
            repeatCount = prefs.getInt(KEY_REPEAT_COUNT, 3).coerceIn(1, 3),
            micAllowedByParent = prefs.getBoolean(KEY_MIC_ALLOWED, true),
            playTimeLimitMinutes = prefs.getInt(KEY_PLAY_TIME_LIMIT, 0),
            volume = prefs.getFloat(KEY_VOLUME, 0.9f).coerceIn(0f, 1f),
            languageMode = language,
            touchReactionsEnabled = prefs.getBoolean(KEY_TOUCH_REACTIONS, true),
            quizEnabled = prefs.getBoolean(KEY_QUIZ, true),
            guessSoundEnabled = prefs.getBoolean(KEY_GUESS_SOUND, true),
            babyModeEnabled = prefs.getBoolean(KEY_BABY_MODE, true),
            danceEnabled = prefs.getBoolean(KEY_DANCE, true),
            talkingParrotEnabled = prefs.getBoolean(KEY_TALKING_PARROT, true),
            feedingEnabled = prefs.getBoolean(KEY_FEEDING, true),
            sleepModeEnabled = prefs.getBoolean(KEY_SLEEP_MODE, true),
            friendsEnabled = prefs.getBoolean(KEY_FRIENDS, true),
            insectWorldEnabled = prefs.getBoolean(KEY_INSECTS, true),
            starsEarned = prefs.getInt(KEY_STARS, 0),
        )
    }

    fun update(transform: (ParentSettings) -> ParentSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        prefs.edit()
            .putBoolean(KEY_VOICE_REPEAT, updated.voiceRepeatEnabled)
            .putInt(KEY_REPEAT_COUNT, updated.repeatCount.coerceIn(1, 3))
            .putBoolean(KEY_MIC_ALLOWED, updated.micAllowedByParent)
            .putInt(KEY_PLAY_TIME_LIMIT, updated.playTimeLimitMinutes)
            .putFloat(KEY_VOLUME, updated.volume.coerceIn(0f, 1f))
            .putString(KEY_LANGUAGE, updated.languageMode.name)
            .putBoolean(KEY_TOUCH_REACTIONS, updated.touchReactionsEnabled)
            .putBoolean(KEY_QUIZ, updated.quizEnabled)
            .putBoolean(KEY_GUESS_SOUND, updated.guessSoundEnabled)
            .putBoolean(KEY_BABY_MODE, updated.babyModeEnabled)
            .putBoolean(KEY_DANCE, updated.danceEnabled)
            .putBoolean(KEY_TALKING_PARROT, updated.talkingParrotEnabled)
            .putBoolean(KEY_FEEDING, updated.feedingEnabled)
            .putBoolean(KEY_SLEEP_MODE, updated.sleepModeEnabled)
            .putBoolean(KEY_FRIENDS, updated.friendsEnabled)
            .putBoolean(KEY_INSECTS, updated.insectWorldEnabled)
            .putInt(KEY_STARS, updated.starsEarned)
            .apply()
    }

    fun addStar(count: Int = 1) {
        update { it.copy(starsEarned = it.starsEarned + count) }
    }

    fun verifyPin(candidate: String): Boolean {
        val stored = prefs.getString(KEY_PIN_HASH, null) ?: return candidate == "1234"
        return hashPin(candidate) == stored
    }

    fun setPin(newPin: String): Boolean {
        if (newPin.length != 4 || newPin.any { !it.isDigit() }) return false
        prefs.edit().putString(KEY_PIN_HASH, hashPin(newPin)).apply()
        return true
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(("animal_voice_salt_v1:$pin").toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_VOICE_REPEAT = "voice_repeat"
        private const val KEY_REPEAT_COUNT = "repeat_count"
        private const val KEY_MIC_ALLOWED = "mic_allowed"
        private const val KEY_PLAY_TIME_LIMIT = "play_time_limit"
        private const val KEY_VOLUME = "volume"
        private const val KEY_LANGUAGE = "language_mode"
        private const val KEY_TOUCH_REACTIONS = "touch_reactions"
        private const val KEY_QUIZ = "quiz_enabled"
        private const val KEY_GUESS_SOUND = "guess_sound"
        private const val KEY_BABY_MODE = "baby_mode"
        private const val KEY_DANCE = "dance_enabled"
        private const val KEY_TALKING_PARROT = "talking_parrot"
        private const val KEY_FEEDING = "feeding_enabled"
        private const val KEY_SLEEP_MODE = "sleep_mode"
        private const val KEY_FRIENDS = "friends_enabled"
        private const val KEY_INSECTS = "insects_enabled"
        private const val KEY_STARS = "stars_earned"
    }
}
