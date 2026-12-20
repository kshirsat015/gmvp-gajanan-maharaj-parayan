package com.gmvp.parayan.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Plays opening temple bell chime and ending arzav / aarti music at the end of an Adhyay.
 *
 * Drop-in custom audio files:
 *   - `app/src/main/res/raw/temple_bell.mp3` (or `.wav`)
 *   - `app/src/main/res/raw/arzav_ending.mp3` (or `.wav`)
 *
 * If those files are not yet added, falls back to synthesized serene brass temple bell
 * and warm devotional harmonic cadence using `AudioTrack` so playback works immediately.
 */
class TempleAudioManager(private val context: Context) {

    private var activePlayer: MediaPlayer? = null

    suspend fun playBell() {
        val customResId = resolveRawRes("temple_bell")
        if (customResId != 0) {
            playRawResource(customResId)
        } else {
            withContext(Dispatchers.Default) {
                playSynthesizedBell()
            }
        }
    }

    suspend fun playArzavEnding() {
        val customResId = resolveRawRes("arzav_ending")
        if (customResId != 0) {
            playRawResource(customResId)
        } else {
            withContext(Dispatchers.Default) {
                playSynthesizedArzavCadence()
            }
        }
    }

    fun stopAll() {
        runCatching {
            activePlayer?.stop()
            activePlayer?.release()
        }
        activePlayer = null
    }

    private fun resolveRawRes(name: String): Int {
        return context.resources.getIdentifier(name, "raw", context.packageName)
    }

    private fun playRawResource(resId: Int) {
        stopAll()
        runCatching {
            activePlayer = MediaPlayer.create(context, resId)?.apply {
                setOnCompletionListener {
                    it.release()
                    if (activePlayer === it) activePlayer = null
                }
                start()
            }
        }
    }

    private fun playSynthesizedBell() {
        val sampleRate = 44100
        val durationSec = 2.6
        val numSamples = (sampleRate * durationSec).toInt()
        val samples = ShortArray(numSamples)

        // Brass temple bell harmonics
        val freqs = doubleArrayOf(587.33, 1174.66, 1762.0, 2349.32, 3136.0)
        val amps = doubleArrayOf(0.55, 0.25, 0.14, 0.08, 0.05)
        val decays = doubleArrayOf(1.6, 2.4, 3.2, 4.1, 5.2)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            var value = 0.0
            for (h in freqs.indices) {
                value += amps[h] * exp(-decays[h] * t) * sin(2.0 * PI * freqs[h] * t)
            }
            // Gentle attack envelope
            val attack = (t / 0.008).coerceIn(0.0, 1.0)
            samples[i] = (value * attack * 26000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        streamPcm(samples, sampleRate)
    }

    private fun playSynthesizedArzavCadence() {
        val sampleRate = 44100
        val durationSec = 3.8
        val numSamples = (sampleRate * durationSec).toInt()
        val samples = ShortArray(numSamples)

        // Peaceful Sa-Pa-Sa-Ga-Pa devotional ending cadence
        val notes = listOf(
            0.0 to 261.63, // Sa
            0.65 to 392.00, // Pa
            1.30 to 523.25, // High Sa
            1.95 to 329.63, // Ga
            2.60 to 261.63  // Resting Sa
        )

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            var value = 0.0
            // Soft tanpura drone undercurrent
            val droneEnv = (t / 0.3).coerceIn(0.0, 1.0) * ((durationSec - t) / 0.8).coerceIn(0.0, 1.0)
            value += 0.10 * droneEnv * sin(2.0 * PI * 130.81 * t)
            value += 0.06 * droneEnv * sin(2.0 * PI * 196.00 * t)

            for ((start, freq) in notes) {
                if (t >= start) {
                    val dt = t - start
                    val env = exp(-1.8 * dt) * (dt / 0.025).coerceIn(0.0, 1.0)
                    value += 0.30 * env * (sin(2.0 * PI * freq * dt) + 0.3 * sin(4.0 * PI * freq * dt))
                }
            }
            samples[i] = (value * 24000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        streamPcm(samples, sampleRate)
    }

    private fun streamPcm(samples: ShortArray, sampleRate: Int) {
        val bufferSize = samples.size * 2
        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(((samples.size.toDouble() / sampleRate) * 1000).toLong() + 120)
            track.release()
        }
    }
}
