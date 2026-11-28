package com.example.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

class DashboardFocusAudioFeedback(
    context: Context,
    initialLocale: Locale
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var currentLocale: Locale = initialLocale
    @Volatile
    private var ttsReady: Boolean = false
    private var tts: TextToSpeech? = null
    @Volatile
    private var released = false

    // Distinct pleasant C-major triad pitches per tile (Live TV -> Movies -> Series)
    private val tileFrequenciesHz = doubleArrayOf(523.25, 659.25, 783.99)

    init {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                if (!released && status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    applyLocale(currentLocale)
                }
            }
        }
    }

    fun updateLocale(locale: Locale) {
        currentLocale = locale
        if (ttsReady) {
            applyLocale(locale)
        }
    }

    private fun applyLocale(locale: Locale) {
        runCatching {
            val engine = tts ?: return
            val res = engine.setLanguage(locale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.getDefault())
            }
            engine.setPitch(1.04f)
            engine.setSpeechRate(1.02f)
        }
    }

    fun announceTileFocus(tileIndex: Int, title: String) {
        if (released) return
        val freq = tileFrequenciesHz[tileIndex.coerceIn(0, tileFrequenciesHz.lastIndex)]
        scope.launch {
            playSoftFocusChime(freq)
        }
        if (ttsReady && title.isNotBlank()) {
            runCatching {
                tts?.speak(
                    title,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "dashboard_tile_focus_$tileIndex"
                )
            }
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
        ttsReady = false
        scope.cancel()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}

@Composable
fun rememberDashboardFocusAudioFeedback(): DashboardFocusAudioFeedback {
    val context = LocalContext.current
    val activeLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val feedback = remember(context) {
        DashboardFocusAudioFeedback(context = context, initialLocale = activeLocale)
    }
    LaunchedEffect(activeLocale) {
        feedback.updateLocale(activeLocale)
    }
    DisposableEffect(feedback) {
        onDispose {
            feedback.release()
        }
    }
    return feedback
}
