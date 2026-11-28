package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class DashboardFocusAudioFeedback {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var released = false

    // Distinct pleasant C-major triad pitches per tile (Live TV -> Movies -> Series)
    private val tileFrequenciesHz = doubleArrayOf(523.25, 659.25, 783.99)

    fun playTileFocusTone(tileIndex: Int) {
        if (released) return
        val freq = tileFrequenciesHz[tileIndex.coerceIn(0, tileFrequenciesHz.lastIndex)]
        scope.launch {
            playSoftFocusChime(freq)
        }
    }

    private fun playSoftFocusChime(frequencyHz: Double) {
        runCatching {
            val sampleRate = 22050
            val durationMs = 95
            val numSamples = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(numSamples)
            val fadeInSamples = (sampleRate * 10) / 1000
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples
                val envIn = if (i < fadeInSamples) i.toDouble() / fadeInSamples else 1.0
                val envOut = (1.0 - progress) * (1.0 - progress)
                // Fundamental + subtle octave shimmer for a warm soft chime
                val wave = 0.80 * sin(2.0 * PI * frequencyHz * t) +
                    0.20 * sin(2.0 * PI * (frequencyHz * 2.0) * t)
                pcm[i] = (wave * envIn * envOut * 5200.0).toInt().toShort()
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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

            try {
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep(durationMs.toLong() + 15L)
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }

    fun release() {
        released = true
        scope.cancel()
    }
}

@Composable
fun rememberDashboardFocusAudioFeedback(): DashboardFocusAudioFeedback {
    val feedback = remember { DashboardFocusAudioFeedback() }
    DisposableEffect(feedback) {
        onDispose {
            feedback.release()
        }
    }
    return feedback
}
