package com.example.game.render

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight 8-bit chiptune synthesizer using static AudioTrack buffers.
 * Plays crisp retro SFX on a dedicated single-thread executor with mute support.
 */
class RetroAudio {
    @Volatile
    var muted: Boolean = false

    private val sampleRate = 22050
    private val executor = Executors.newSingleThreadExecutor()

    private val jumpPcm by lazy { synthSweep(260f, 620f, 0.11f, square = true, volume = 0.25f) }
    private val slashPcm by lazy { synthNoiseSweep(900f, 220f, 0.09f, volume = 0.28f) }
    private val wavePcm by lazy { synthSweep(780f, 340f, 0.16f, square = true, volume = 0.22f) }
    private val dashPcm by lazy { synthSweep(420f, 880f, 0.08f, square = false, volume = 0.20f) }
    private val hitPcm by lazy { synthNoiseSweep(320f, 90f, 0.11f, volume = 0.35f) }
    private val hurtPcm by lazy { synthSweep(240f, 75f, 0.20f, square = true, volume = 0.32f) }
    private val shardPcm by lazy { synthNotes(listOf(880f, 1318f), 0.06f, volume = 0.22f) }
    private val powerUpPcm by lazy { synthNotes(listOf(523f, 659f, 784f, 1046f), 0.07f, volume = 0.25f) }
    private val victoryPcm by lazy { synthNotes(listOf(523f, 659f, 784f, 1046f, 1318f), 0.10f, volume = 0.26f) }

    fun playJump() = playAsync(jumpPcm)
    fun playSlash() = playAsync(slashPcm)
    fun playSpiritWave() = playAsync(wavePcm)
    fun playDash() = playAsync(dashPcm)
    fun playHitEnemy() = playAsync(hitPcm)
    fun playHurt() = playAsync(hurtPcm)
    fun playShard() = playAsync(shardPcm)
    fun playPowerUp() = playAsync(powerUpPcm)
    fun playVictory() = playAsync(victoryPcm)

    private fun playAsync(pcm: ShortArray) {
        if (muted) return
        executor.execute {
            if (muted) return@execute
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep(((pcm.size.toFloat() / sampleRate) * 1000f).toLong() + 30L)
                track.release()
            } catch (_: Throwable) {
                // Ignore audio unavailability on headless/test devices
            }
        }
    }

    fun release() {
        executor.shutdownNow()
    }

    private fun synthSweep(
        startHz: Float,
        endHz: Float,
        durationSec: Float,
        square: Boolean,
        volume: Float
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val raw = if (square) {
                if (sin(phase) >= 0.0) 1.0 else -1.0
            } else {
                sin(phase)
            }
            val env = (1f - t) * volume
            out[i] = (raw * env * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthNoiseSweep(
        startHz: Float,
        endHz: Float,
        durationSec: Float,
        volume: Float
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        var seed = 0x13579BDF
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            seed = seed * 1664525 + 1013904223
            val noise = ((seed ushr 16) and 0xFFFF) / 32768.0 - 1.0
            val tone = if (sin(phase) >= 0.0) 1.0 else -1.0
            val env = exp(-t * 4.5f) * volume
            out[i] = (((tone * 0.55 + noise * 0.45) * env) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthNotes(freqs: List<Float>, noteSec: Float, volume: Float): ShortArray {
        val perNote = (sampleRate * noteSec).toInt().coerceAtLeast(1)
        val out = ShortArray(perNote * freqs.size)
        var idx = 0
        for (freq in freqs) {
            var phase = 0.0
            for (i in 0 until perNote) {
                val t = i.toFloat() / perNote
                phase += 2.0 * PI * freq / sampleRate
                val raw = if (sin(phase) >= 0.0) 1.0 else -1.0
                val env = (1f - t * 0.6f) * volume
                out[idx++] = (raw * env * Short.MAX_VALUE).toInt().toShort()
            }
        }
        return out
    }
}
