package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.AnimalId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * 100% offline synthesized sound engine for all 16 animals, baby animal pitch shift,
 * feeding crunch, snoring lullaby, upbeat marimba dance loop, and quiz feedback chimes.
 */
class AnimalSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var activeTrack: AudioTrack? = null
    private var loopJob: Job? = null
    private val sampleRate = 22050

    @Volatile
    var volume: Float = 0.9f

    fun stopAll() {
        loopJob?.cancel()
        loopJob = null
        releaseActiveTrack()
    }

    private fun releaseActiveTrack() {
        try {
            activeTrack?.stop()
            activeTrack?.release()
        } catch (_: Exception) {
        }
        activeTrack = null
    }

    fun playAnimalSound(id: AnimalId, isBaby: Boolean = false, onComplete: (() -> Unit)? = null) {
        if (volume <= 0.01f) {
            onComplete?.invoke()
            return
        }
        loopJob?.cancel()
        val pitchScale = if (isBaby) 1.42 else 1.0
        val durScale = if (isBaby) 0.85 else 1.0
        scope.launch {
            val pcm = synthesizeAnimal(id, pitchScale, durScale)
            playPcm(pcm)
            onComplete?.invoke()
        }
    }

    fun playCrunch() {
        if (volume <= 0.01f) return
        scope.launch {
            val n = (sampleRate * 0.62).toInt()
            val out = ShortArray(n)
            val rng = Random(42)
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val biteEnv = listOf(0.08, 0.28, 0.48).sumOf { center ->
                    val d = (t - center) / 0.05
                    kotlin.math.exp(-d * d)
                }
                val noise = (rng.nextDouble() * 2.0 - 1.0)
                val pop = sin(2.0 * PI * (260 + 180 * sin(2 * PI * 18 * t)) * t)
                val s = (0.65 * noise + 0.35 * pop) * biteEnv * 0.85
                out[i] = toShort(s * volume)
            }
            playPcm(out)
        }
    }

    fun playCorrectChime() {
        if (volume <= 0.01f) return
        scope.launch {
            val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5)
            val n = (sampleRate * 0.65).toInt()
            val out = ShortArray(n)
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                var s = 0.0
                notes.forEachIndexed { idx, freq ->
                    val start = idx * 0.11
                    if (t >= start) {
                        val lt = t - start
                        val env = kotlin.math.exp(-lt * 6.5)
                        s += (sin(2 * PI * freq * lt) + 0.25 * sin(4 * PI * freq * lt)) * env * 0.4
                    }
                }
                out[i] = toShort(s * volume)
            }
            playPcm(out)
        }
    }

    fun playGentleOops() {
        if (volume <= 0.01f) return
        scope.launch {
            val n = (sampleRate * 0.42).toInt()
            val out = ShortArray(n)
            var phase = 0.0
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val freq = 380.0 - 180.0 * (t / 0.42)
                phase += 2 * PI * freq / sampleRate
                val env = sin(PI * (t / 0.42).coerceIn(0.0, 1.0))
                out[i] = toShort(sin(phase) * env * 0.55 * volume)
            }
            playPcm(out)
        }
    }

    fun playBoing() {
        if (volume <= 0.01f) return
        scope.launch {
            val n = (sampleRate * 0.36).toInt()
            val out = ShortArray(n)
            var phase = 0.0
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val freq = 220.0 + 340.0 * sin(PI * t / 0.36) + 60.0 * sin(2 * PI * 24 * t)
                phase += 2 * PI * freq / sampleRate
                val env = kotlin.math.exp(-t * 4.5)
                out[i] = toShort(sin(phase) * env * 0.65 * volume)
            }
            playPcm(out)
        }
    }

    fun startDanceBeat() {
        stopAll()
        loopJob = scope.launch {
            val melody = doubleArrayOf(523.25, 659.25, 783.99, 659.25, 587.33, 739.99, 880.0, 783.99)
            val bass = doubleArrayOf(130.81, 130.81, 146.83, 146.83, 164.81, 164.81, 196.0, 146.83)
            val beatDur = 0.24
            val samplesPerBeat = (sampleRate * beatDur).toInt()
            val total = samplesPerBeat * melody.size
            val pcm = ShortArray(total)
            for (b in melody.indices) {
                val mFreq = melody[b]
                val bFreq = bass[b]
                for (j in 0 until samplesPerBeat) {
                    val lt = j.toDouble() / sampleRate
                    val mEnv = kotlin.math.exp(-lt * 11.0)
                    val bEnv = kotlin.math.exp(-lt * 7.0)
                    val marimba = (sin(2 * PI * mFreq * lt) + 0.3 * sin(2 * PI * mFreq * 2 * lt)) * mEnv * 0.42
                    val kick = sin(2 * PI * (bFreq + 90 * kotlin.math.exp(-lt * 26.0)) * lt) * bEnv * 0.45
                    val s = marimba + kick
                    pcm[b * samplesPerBeat + j] = toShort(s * volume.coerceAtLeast(0.0f) * 0.7)
                }
            }
            while (isActive) {
                if (volume > 0.01f) {
                    playPcmBlocking(pcm)
                } else {
                    delay(400)
                }
            }
        }
    }

    fun startSnoreLoop() {
        stopAll()
        loopJob = scope.launch {
            val dur = 2.4
            val n = (sampleRate * dur).toInt()
            val pcm = ShortArray(n)
            val rng = Random(7)
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val inhaleEnv = if (t in 0.1..1.0) sin(PI * (t - 0.1) / 0.9) else 0.0
                val exhaleEnv = if (t in 1.25..2.05) sin(PI * (t - 1.25) / 0.8) else 0.0
                val flutter = 0.55 + 0.45 * sin(2 * PI * 28.0 * t)
                val breath = (rng.nextDouble() * 2.0 - 1.0) * 0.25
                val rumble = sin(2 * PI * 92.0 * t) * 0.35 + sin(2 * PI * 184.0 * t) * 0.12
                val inhale = (rumble * flutter + breath * 0.5) * inhaleEnv * 0.6
                val exhale = (breath * 0.9 + sin(2 * PI * 140.0 * t) * 0.08) * exhaleEnv * 0.35
                pcm[i] = toShort((inhale + exhale) * volume * 0.75)
            }
            while (isActive) {
                if (volume > 0.01f) {
                    playPcmBlocking(pcm)
                }
                delay(450)
            }
        }
    }

    private fun synthesizeAnimal(id: AnimalId, pitch: Double, durScale: Double): ShortArray {
        val rng = Random(id.ordinal + 101)
        val duration = when (id) {
            AnimalId.LION -> 1.15
            AnimalId.TIGER -> 1.0
            AnimalId.CAT -> 0.82
            AnimalId.DOG -> 0.72
            AnimalId.PARROT -> 0.9
            AnimalId.ELEPHANT -> 1.05
            AnimalId.MONKEY -> 0.95
            AnimalId.COW -> 1.15
            AnimalId.BUFFALO -> 1.2
            AnimalId.ZEBRA -> 0.9
            AnimalId.CAMEL -> 1.0
            AnimalId.RABBIT -> 0.55
            AnimalId.SNAKE -> 0.95
            AnimalId.BEE -> 0.95
            AnimalId.BUTTERFLY -> 0.85
            AnimalId.ANT -> 0.55
        } * durScale
        val n = (sampleRate * duration).toInt().coerceAtLeast(1000)
        val out = ShortArray(n)
        var phase = 0.0
        var phase2 = 0.0
        var prevNoise = 0.0

        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val p = t / duration
            val fade = sin(PI * p.coerceIn(0.0, 1.0)).let { it * it }.coerceAtLeast(0.0)
            val noise = rng.nextDouble() * 2.0 - 1.0
            val sample = when (id) {
                AnimalId.LION -> {
                    val f = (128.0 - 48.0 * p + 18.0 * sin(2 * PI * 6.0 * t)) * pitch
                    phase += 2 * PI * f / sampleRate
                    val growl = sin(phase) + 0.6 * sin(phase * 2) + 0.35 * sin(phase * 3) + 0.28 * noise
                    tanh(growl * (0.7 + 0.3 * sin(2 * PI * 32.0 * t))) * fade * 0.82
                }
                AnimalId.TIGER -> {
                    val f = (110.0 + 30.0 * sin(PI * p) - 25.0 * p) * pitch
                    phase += 2 * PI * f / sampleRate
                    val chuff = sin(phase) + 0.55 * sin(phase * 2) + 0.4 * noise
                    tanh(chuff * (0.65 + 0.35 * sin(2 * PI * 24.0 * t))) * fade * 0.78
                }
                AnimalId.CAT -> {
                    val arch = sin(PI * p.coerceIn(0.0, 1.0))
                    val f = (460.0 + 390.0 * arch - 90.0 * p) * pitch
                    phase += 2 * PI * f / sampleRate
                    val meow = sin(phase) + 0.42 * sin(phase * 2) + 0.18 * sin(phase * 3) + 0.08 * sin(phase * 4)
                    val env = if (p < 0.12) p / 0.12 else (1.0 - (p - 0.12) / 0.88).coerceAtLeast(0.0)
                    meow * env * 0.55
                }
                AnimalId.DOG -> {
                    val b1 = if (t in 0.03..0.24) sin(PI * (t - 0.03) / 0.21) else 0.0
                    val b2 = if (t in 0.36..0.59) sin(PI * (t - 0.36) / 0.23) else 0.0
                    val env = (b1 + b2).coerceAtMost(1.0)
                    val f = (290.0 + 210.0 * env - 60.0 * (t % 0.33)) * pitch
                    phase += 2 * PI * f / sampleRate
                    val bark = tanh((sin(phase) + 0.5 * sin(phase * 2) + 0.35 * noise) * 1.4)
                    bark * env * 0.75
                }
                AnimalId.PARROT -> {
                    val note = when {
                        p < 0.3 -> 980.0 + 520.0 * (p / 0.3)
                        p < 0.55 -> 1650.0 - 450.0 * ((p - 0.3) / 0.25)
                        p < 0.8 -> 1220.0 + 620.0 * ((p - 0.55) / 0.25)
                        else -> 1480.0 - 380.0 * ((p - 0.8) / 0.2)
                    } * pitch
                    phase += 2 * PI * note / sampleRate
                    val chirpy = sin(phase) + 0.35 * sin(phase * 2)
                    val gate = 0.45 + 0.55 * sin(2 * PI * 14.0 * t).coerceAtLeast(0.0)
                    chirpy * fade * gate * 0.58
                }
                AnimalId.ELEPHANT -> {
                    val f = (380.0 + 420.0 * sin(PI * p.coerceIn(0.0, 1.0)) + 28.0 * sin(2 * PI * 18.0 * t)) * pitch
                    phase += 2 * PI * f / sampleRate
                    val brass = tanh((sin(phase) + 0.7 * sin(phase * 2) + 0.45 * sin(phase * 3) + 0.22 * noise) * 1.25)
                    brass * fade * 0.78
                }
                AnimalId.MONKEY -> {
                    val cycle = (t * 4.4) % 1.0
                    val chirpEnv = sin(PI * cycle).let { it * it }
                    val f = (520.0 + 560.0 * chirpEnv) * pitch
                    phase += 2 * PI * f / sampleRate
                    (sin(phase) + 0.38 * sin(phase * 2)) * chirpEnv * fade * 0.75
                }
                AnimalId.COW -> {
                    val f = (165.0 + 42.0 * sin(PI * p) - 22.0 * p) * pitch
                    phase += 2 * PI * f / sampleRate
                    val moo = sin(phase) + 0.55 * sin(phase * 2) + 0.28 * sin(phase * 3) + 0.12 * sin(phase * 4)
                    moo * fade * 0.65
                }
                AnimalId.BUFFALO -> {
                    val f = (112.0 + 28.0 * sin(PI * p) - 18.0 * p) * pitch
                    phase += 2 * PI * f / sampleRate
                    val moo = sin(phase) + 0.65 * sin(phase * 2) + 0.38 * sin(phase * 3) + 0.12 * noise
                    tanh(moo * 1.1) * fade * 0.72
                }
                AnimalId.ZEBRA -> {
                    val cycle = (t * 6.5) % 1.0
                    val f = (680.0 - 240.0 * p + 210.0 * sin(2 * PI * cycle)) * pitch
                    phase += 2 * PI * f / sampleRate
                    val bray = sin(phase) + 0.4 * sin(phase * 2) + 0.18 * noise
                    bray * fade * 0.65
                }
                AnimalId.CAMEL -> {
                    val f = (135.0 + 55.0 * sin(2 * PI * 7.5 * t)) * pitch
                    phase += 2 * PI * f / sampleRate
                    val grumble = tanh((sin(phase) + 0.5 * sin(phase * 2) + 0.35 * noise) * 1.3)
                    grumble * (0.65 + 0.35 * sin(2 * PI * 19.0 * t)) * fade * 0.72
                }
                AnimalId.RABBIT -> {
                    val pulse = sin(PI * ((t * 4.0) % 1.0)).let { it * it }
                    val f = (1120.0 + 420.0 * pulse) * pitch
                    phase += 2 * PI * f / sampleRate
                    sin(phase) * pulse * fade * 0.52
                }
                AnimalId.SNAKE -> {
                    val hp = noise - prevNoise * 0.85
                    prevNoise = noise
                    hp * fade * (0.75 + 0.25 * sin(2 * PI * 9.0 * t)) * 0.62
                }
                AnimalId.BEE -> {
                    val f = (195.0 + 18.0 * sin(2 * PI * 4.5 * t)) * pitch
                    phase += 2 * PI * f / sampleRate
                    phase2 += 2 * PI * (f * 2.0) / sampleRate
                    val buzz = sin(phase) + 0.6 * sin(phase2) + 0.35 * sin(phase * 3) + 0.15 * sin(phase * 5)
                    buzz * fade * 0.42
                }
                AnimalId.BUTTERFLY -> {
                    val flap = 0.5 + 0.5 * sin(2 * PI * 11.0 * t)
                    val chimeFreq = (660.0 + 220.0 * sin(2 * PI * 2.5 * t)) * pitch
                    phase += 2 * PI * chimeFreq / sampleRate
                    (sin(phase) * 0.28 + (noise - prevNoise * 0.6) * 0.18 * flap) * fade * 0.8
                        .also { prevNoise = noise }
                }
                AnimalId.ANT -> {
                    val step = if (((t * 14.0) % 1.0) < 0.22) 1.0 else 0.0
                    val f = (1450.0 + 250.0 * sin(2 * PI * 5.0 * t)) * pitch
                    phase += 2 * PI * f / sampleRate
                    sin(phase) * step * fade * 0.42
                }
            }
            out[i] = toShort(sample * volume)
        }
        return out
    }

    private fun toShort(v: Double): Short = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()

    private fun playPcm(pcm: ShortArray) {
        releaseActiveTrack()
        playPcmBlocking(pcm)
    }

    private fun playPcmBlocking(pcm: ShortArray) {
        val byteSize = pcm.size * 2
        if (byteSize <= 0) return
        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteSize)
                .build()
        } catch (_: Exception) {
            return
        }
        activeTrack = track
        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val durationMs = (pcm.size * 1000L) / sampleRate + 60L
            Thread.sleep(durationMs)
        } catch (_: Exception) {
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Exception) {
            }
            if (activeTrack === track) activeTrack = null
        }
    }
}
