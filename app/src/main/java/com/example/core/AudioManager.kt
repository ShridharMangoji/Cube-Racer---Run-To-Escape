package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Self-contained procedural synthwave audio engine + haptics.
 * Produces neon arcade music loops and punchy sound effects with zero missing files.
 */
class AudioManager(context: Context) {

    enum class MusicMode {
        MENU, GAMEPLAY, INTENSE, NONE
    }

    private val appContext = context.applicationContext
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var musicVolume: Float = 0.65f
    private var sfxVolume: Float = 0.85f
    private var vibrationEnabled: Boolean = true
    private var currentMusicMode: MusicMode = MusicMode.NONE
    private var musicJob: Job? = null
    private var isPaused: Boolean = false

    private val coinSfx = buildTone(freqStart = 880.0, freqEnd = 1480.0, durationMs = 95, wave = 0, amp = 0.55f)
    private val jumpSfx = buildTone(freqStart = 240.0, freqEnd = 680.0, durationMs = 150, wave = 1, amp = 0.45f)
    private val slideSfx = buildTone(freqStart = 420.0, freqEnd = 140.0, durationMs = 130, wave = 2, amp = 0.35f)
    private val landSfx = buildTone(freqStart = 150.0, freqEnd = 55.0, durationMs = 90, wave = 0, amp = 0.42f)
    private val laneSfx = buildTone(freqStart = 500.0, freqEnd = 720.0, durationMs = 60, wave = 0, amp = 0.25f)
    private val hitSfx = buildTone(freqStart = 190.0, freqEnd = 40.0, durationMs = 280, wave = 2, amp = 0.72f)
    private val clickSfx = buildTone(freqStart = 660.0, freqEnd = 820.0, durationMs = 45, wave = 0, amp = 0.32f)
    private val powerUpSfx = buildArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.5), stepMs = 55)
    private val victorySfx = buildArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.5, 1318.5), stepMs = 85)
    private val gameOverSfx = buildArpeggio(doubleArrayOf(392.0, 349.23, 311.13, 261.63), stepMs = 115)

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    fun applySettings(settings: GameSettings) {
        musicVolume = settings.musicVolume.coerceIn(0f, 1f)
        sfxVolume = settings.sfxVolume.coerceIn(0f, 1f)
        vibrationEnabled = settings.vibrationEnabled
        if (musicVolume <= 0.01f) {
            stopMusicLoop()
        } else if (!isPaused && currentMusicMode != MusicMode.NONE && musicJob?.isActive != true) {
            startMusicLoop(currentMusicMode)
        }
    }

    fun setMusicMode(mode: MusicMode) {
        if (currentMusicMode == mode && musicJob?.isActive == true) return
        currentMusicMode = mode
        if (mode == MusicMode.NONE || isPaused || musicVolume <= 0.01f) {
            stopMusicLoop()
        } else {
            startMusicLoop(mode)
        }
    }

    fun onPause() {
        isPaused = true
        stopMusicLoop()
    }

    fun onResume() {
        isPaused = false
        if (currentMusicMode != MusicMode.NONE && musicVolume > 0.01f) {
            startMusicLoop(currentMusicMode)
        }
    }

    fun release() {
        stopMusicLoop()
        scope.cancel()
    }

    fun playCoin() = playSfx(coinSfx)
    fun playJump() {
        playSfx(jumpSfx)
        vibrate(18)
    }
    fun playSlide() {
        playSfx(slideSfx)
        vibrate(15)
    }
    fun playLand() = playSfx(landSfx)
    fun playLaneSwitch() = playSfx(laneSfx)
    fun playClick() = playSfx(clickSfx)
    fun playPowerUp() {
        playSfx(powerUpSfx)
        vibrate(35)
    }
    fun playVictory() {
        playSfx(victorySfx)
        vibrate(60)
    }
    fun playGameOver() {
        playSfx(gameOverSfx)
        vibrate(95)
    }
    fun playCollision() {
        playSfx(hitSfx)
        vibrate(120)
    }

    private fun vibrate(durationMs: Long) {
        if (!vibrationEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Device may lack vibration motor
        }
    }

    private fun playSfx(samples: ShortArray) {
        if (sfxVolume <= 0.01f) return
        scope.launch {
            try {
                val track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.setVolume(sfxVolume)
                track.play()
                val sleepMs = (samples.size * 1000L / sampleRate) + 30L
                kotlinx.coroutines.delay(sleepMs)
                track.stop()
                track.release()
            } catch (_: Exception) {
                // Ignore audio hardware failures
            }
        }
    }

    private fun stopMusicLoop() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun startMusicLoop(mode: MusicMode) {
        stopMusicLoop()
        val loopBuffer = when (mode) {
            MusicMode.MENU -> buildSynthLoop(
                bassNotes = doubleArrayOf(110.0, 110.0, 130.81, 146.83, 98.0, 98.0, 123.47, 130.81),
                arpNotes = doubleArrayOf(220.0, 329.63, 440.0, 329.63, 261.63, 392.0, 523.25, 392.0),
                bpm = 112.0
            )
            MusicMode.GAMEPLAY -> buildSynthLoop(
                bassNotes = doubleArrayOf(110.0, 110.0, 130.81, 110.0, 146.83, 130.81, 98.0, 123.47),
                arpNotes = doubleArrayOf(440.0, 523.25, 659.25, 523.25, 587.33, 493.88, 392.0, 493.88),
                bpm = 132.0
            )
            MusicMode.INTENSE -> buildSynthLoop(
                bassNotes = doubleArrayOf(130.81, 130.81, 146.83, 164.81, 110.0, 110.0, 123.47, 146.83),
                arpNotes = doubleArrayOf(523.25, 659.25, 783.99, 659.25, 698.46, 587.33, 523.25, 783.99),
                bpm = 148.0
            )
            MusicMode.NONE -> return
        }

        musicJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(sampleRate / 2)
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track.play()
                val chunk = 1024
                var offset = 0
                while (isActive && musicVolume > 0.01f && !isPaused) {
                    track.setVolume(musicVolume * 0.42f)
                    val end = (offset + chunk).coerceAtMost(loopBuffer.size)
                    track.write(loopBuffer, offset, end - offset)
                    offset = if (end >= loopBuffer.size) 0 else end
                }
            } catch (_: Exception) {
                // Audio track gracefully unavailable in headless environments
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun buildTone(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        wave: Int,
        amp: Float
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = freqStart + (freqEnd - freqStart) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - t) * exp(-t * 2.2)
            val raw = when (wave) {
                1 -> if (sin(phase) >= 0) 0.7 else -0.7
                2 -> ((phase / PI) % 2.0 - 1.0) * 0.8
                else -> sin(phase)
            }
            out[i] = (raw * env * amp * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun buildArpeggio(notes: DoubleArray, stepMs: Int): ShortArray {
        val stepSamples = (sampleRate * stepMs) / 1000
        val out = ShortArray(stepSamples * notes.size)
        var phase = 0.0
        for (nIdx in notes.indices) {
            val freq = notes[nIdx]
            for (i in 0 until stepSamples) {
                val t = i.toDouble() / stepSamples
                phase += 2.0 * PI * freq / sampleRate
                val env = (1.0 - t * 0.85) * 0.55
                val raw = sin(phase) * 0.7 + (if (sin(phase * 2) > 0) 0.25 else -0.25)
                out[nIdx * stepSamples + i] = (raw * env * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return out
    }

    private fun buildSynthLoop(
        bassNotes: DoubleArray,
        arpNotes: DoubleArray,
        bpm: Double
    ): ShortArray {
        val beatSec = 60.0 / bpm
        val stepSec = beatSec / 2.0
        val stepSamples = (sampleRate * stepSec).toInt()
        val totalSamples = stepSamples * bassNotes.size
        val out = ShortArray(totalSamples)
        var bassPhase = 0.0
        var arpPhase = 0.0
        for (step in bassNotes.indices) {
            val bassF = bassNotes[step]
            val arpF = arpNotes[step]
            val isKick = step % 2 == 0
            for (i in 0 until stepSamples) {
                val t = i.toDouble() / stepSamples
                bassPhase += 2.0 * PI * bassF / sampleRate
                arpPhase += 2.0 * PI * arpF / sampleRate
                val bass = (if (sin(bassPhase) > 0) 0.35 else -0.35) * (1.0 - t * 0.45)
                val arp = sin(arpPhase) * exp(-t * 3.8) * 0.28
                val kick = if (isKick) {
                    val kickEnv = exp(-t * 10.0)
                    sin(2.0 * PI * (120.0 - 75.0 * t) * (i.toDouble() / sampleRate)) * kickEnv * 0.45
                } else 0.0
                val mix = (bass * 0.5 + arp * 0.75 + kick * 0.85).coerceIn(-0.95, 0.95)
                out[step * stepSamples + i] = (mix * Short.MAX_VALUE).toInt().toShort()
            }
        }
        return out
    }
}
