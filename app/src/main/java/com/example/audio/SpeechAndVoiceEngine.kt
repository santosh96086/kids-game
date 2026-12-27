package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Bundle
import android.speech.tts.TextToSpeech
import com.example.model.LanguageMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

/**
 * Offline-capable bilingual TextToSpeech helper (Hindi & English).
 * Safely falls back if device lacks a specific language pack.
 */
class BilingualSpeechEngine(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var hindiAvailable = false
    private var englishAvailable = false

    @Volatile
    var volume: Float = 0.9f

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ready = true
                    val hiRes = tts?.isLanguageAvailable(Locale("hi", "IN")) ?: TextToSpeech.LANG_NOT_SUPPORTED
                    val enRes = tts?.isLanguageAvailable(Locale.US) ?: TextToSpeech.LANG_NOT_SUPPORTED
                    hindiAvailable = hiRes >= TextToSpeech.LANG_AVAILABLE
                    englishAvailable = enRes >= TextToSpeech.LANG_AVAILABLE
                }
            }
        } catch (_: Exception) {
            ready = false
        }
    }

    fun speak(
        textHi: String,
        textEn: String,
        languageMode: LanguageMode,
        cutePitch: Boolean = false,
        flush: Boolean = true,
    ) {
        val engine = tts ?: return
        if (!ready || volume <= 0.01f) return
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
        }
        engine.setPitch(if (cutePitch) 1.38f else 1.08f)
        engine.setSpeechRate(if (cutePitch) 1.06f else 0.96f)

        val queueMode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        when (languageMode) {
            LanguageMode.HINDI -> {
                if (hindiAvailable) {
                    engine.language = Locale("hi", "IN")
                    engine.speak(textHi, queueMode, params, "hi_${System.nanoTime()}")
                } else if (englishAvailable) {
                    engine.language = Locale.US
                    engine.speak(textEn, queueMode, params, "en_${System.nanoTime()}")
                }
            }
            LanguageMode.ENGLISH -> {
                if (englishAvailable) {
                    engine.language = Locale.US
                    engine.speak(textEn, queueMode, params, "en_${System.nanoTime()}")
                }
            }
            LanguageMode.BOTH -> {
                if (englishAvailable) {
                    engine.language = Locale.US
                    engine.speak(textEn, queueMode, params, "en_${System.nanoTime()}")
                }
                if (hindiAvailable) {
                    engine.language = Locale("hi", "IN")
                    engine.speak(textHi, TextToSpeech.QUEUE_ADD, params, "hi_${System.nanoTime()}")
                }
            }
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}

/**
 * Child-safe in-memory voice repeat recorder.
 * Records up to 5 seconds of PCM audio in RAM ONLY — never saved to disk, never uploaded.
 * Replays in a cute high-pitched cartoon kid voice 1, 2, or 3 times per Parent Control setting.
 */
class VoiceRepeatEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val recordSampleRate = 16000
    private val maxSeconds = 5

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isRepeating = MutableStateFlow(false)
    val isRepeating: StateFlow<Boolean> = _isRepeating.asStateFlow()

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    private val _currentRepeatIndex = MutableStateFlow(0)
    val currentRepeatIndex: StateFlow<Int> = _currentRepeatIndex.asStateFlow()

    private val _lastRecordedError = MutableStateFlow<String?>(null)
    val lastRecordedError: StateFlow<String?> = _lastRecordedError.asStateFlow()

    private var recordJob: Job? = null
    private var playJob: Job? = null
    private var inMemoryBuffer: ShortArray = ShortArray(0)
    private var activeTrack: AudioTrack? = null

    @Volatile
    var volume: Float = 0.9f

    @SuppressLint("MissingPermission")
    fun startRecording(repeatCount: Int, onFinishedSpeaking: (() -> Unit)? = null) {
        stopAll()
        _lastRecordedError.value = null

        val minBuf = AudioRecord.getMinBufferSize(
            recordSampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBuf <= 0) {
            _lastRecordedError.value = "Microphone unavailable"
            return
        }

        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                recordSampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minBuf * 2, recordSampleRate),
            )
        } catch (_: Exception) {
            _lastRecordedError.value = "Microphone permission needed"
            return
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            _lastRecordedError.value = "Microphone unavailable"
            return
        }

        _isRecording.value = true
        recordJob = scope.launch {
            val maxSamples = recordSampleRate * maxSeconds
            val collected = ShortArray(maxSamples)
            var totalRead = 0
            val chunk = ShortArray(1024)
            try {
                recorder.startRecording()
                while (isActive && _isRecording.value && totalRead < maxSamples) {
                    val read = recorder.read(chunk, 0, chunk.size)
                    if (read > 0) {
                        var sum = 0.0
                        val copyLen = minOf(read, maxSamples - totalRead)
                        System.arraycopy(chunk, 0, collected, totalRead, copyLen)
                        totalRead += copyLen
                        for (i in 0 until copyLen) {
                            sum += abs(chunk[i].toDouble())
                        }
                        val avg = (sum / copyLen) / 7000.0
                        _amplitude.value = avg.toFloat().coerceIn(0f, 1f)
                    }
                }
            } catch (_: Exception) {
                _lastRecordedError.value = "Could not listen right now"
            } finally {
                try {
                    recorder.stop()
                } catch (_: Exception) {
                }
                recorder.release()
                _isRecording.value = false
                _amplitude.value = 0f
            }

            if (totalRead > recordSampleRate / 6) {
                inMemoryBuffer = collected.copyOf(totalRead)
                playCartoonRepeat(repeatCount.coerceIn(1, 3), onFinishedSpeaking)
            } else {
                onFinishedSpeaking?.invoke()
            }
        }
    }

    fun stopRecordingAndRepeat(repeatCount: Int) {
        if (_isRecording.value) {
            _isRecording.value = false
        } else if (inMemoryBuffer.isNotEmpty() && !_isRepeating.value) {
            playCartoonRepeat(repeatCount.coerceIn(1, 3), null)
        }
    }

    private fun playCartoonRepeat(times: Int, onFinishedSpeaking: (() -> Unit)?) {
        val raw = inMemoryBuffer
        if (raw.isEmpty() || volume <= 0.01f) {
            onFinishedSpeaking?.invoke()
            return
        }
        // Mild gain normalization so quiet kid voices sound loud & cheerful
        val peak = raw.maxOfOrNull { abs(it.toInt()) }?.coerceAtLeast(1) ?: 1
        val gain = (24000f / peak).coerceIn(1.0f, 3.2f) * volume.coerceIn(0f, 1f)
        val processed = ShortArray(raw.size) { i ->
            val v = (raw[i] * gain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            v.toShort()
        }

        // Cute kid/cartoon chipmunk voice: play 16kHz buffer at 1.42x faster sample rate!
        val cartoonSampleRate = (recordSampleRate * 1.42).toInt()
        playJob?.cancel()
        playJob = scope.launch {
            _isRepeating.value = true
            try {
                for (r in 1..times) {
                    if (!isActive) break
                    _currentRepeatIndex.value = r
                    val byteLen = processed.size * 2
                    val track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(cartoonSampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .setBufferSizeInBytes(byteLen)
                        .build()
                    activeTrack = track
                    track.write(processed, 0, processed.size)
                    track.play()
                    val durMs = (processed.size * 1000L) / cartoonSampleRate + 80L
                    var elapsed = 0L
                    while (elapsed < durMs && isActive) {
                        val idx = ((elapsed * processed.size) / durMs).toInt().coerceIn(0, processed.lastIndex)
                        _amplitude.value = (abs(processed[idx].toFloat()) / 20000f).coerceIn(0.15f, 1f)
                        delay(50)
                        elapsed += 50
                    }
                    try {
                        track.stop()
                        track.release()
                    } catch (_: Exception) {
                    }
                    if (activeTrack === track) activeTrack = null
                    _amplitude.value = 0f
                    if (r < times && isActive) delay(280)
                }
            } catch (_: Exception) {
            } finally {
                _isRepeating.value = false
                _currentRepeatIndex.value = 0
                _amplitude.value = 0f
                onFinishedSpeaking?.invoke()
            }
        }
    }

    fun stopAll() {
        _isRecording.value = false
        recordJob?.cancel()
        recordJob = null
        playJob?.cancel()
        playJob = null
        try {
            activeTrack?.stop()
            activeTrack?.release()
        } catch (_: Exception) {
        }
        activeTrack = null
        _isRepeating.value = false
        _currentRepeatIndex.value = 0
        _amplitude.value = 0f
    }

    /** Explicitly zeroes out recorded voice buffer from memory for privacy. */
    fun clearBuffer() {
        stopAll()
        inMemoryBuffer.fill(0)
        inMemoryBuffer = ShortArray(0)
    }
}
