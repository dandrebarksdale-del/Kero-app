package com.example

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.sin

/**
 * Procedural audio synthesizer, haptic feedback controller, and Japanese TextToSpeech.
 * Ensures zero missing asset failures while delivering vibrant, instant feedback.
 */
class SoundEffectPlayer(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (_: Exception) {
            isTtsReady = false
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.JAPANESE)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback to English if Japanese is unavailable
                tts?.setLanguage(Locale.US)
            }
            tts?.setPitch(1.3f) // Cute higher pitch for Kero
            tts?.setSpeechRate(0.95f)
            isTtsReady = true
        }
    }

    fun speak(text: String, isJapanese: Boolean = true) {
        if (!isTtsReady || tts == null) return
        try {
            if (isJapanese) {
                tts?.language = Locale.JAPANESE
            } else {
                tts?.language = Locale.US
            }
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kero_speech_${System.currentTimeMillis()}")
        } catch (_: Exception) {
            // Ignore speech failures
        }
    }

    fun vibrate(durationMs: Long = 40, amplitude: Int = 180) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255))
                vibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Ignore vibration errors
        }
    }

    // Procedural sound synthesizer
    private fun playToneSequence(tones: List<Pair<Int, Int>>, sampleRate: Int = 22050) {
        scope.launch {
            try {
                var totalSamples = 0
                for ((_, durMs) in tones) {
                    totalSamples += (sampleRate * durMs) / 1000
                }
                val buffer = ShortArray(totalSamples)
                var offset = 0

                for ((freq, durMs) in tones) {
                    val count = (sampleRate * durMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        // Soft envelope at edges to prevent clipping clicks
                        val attack = (i.toFloat() / (count * 0.1f)).coerceIn(0f, 1f)
                        val decay = ((count - i).toFloat() / (count * 0.2f)).coerceIn(0f, 1f)
                        val env = attack * decay
                        val sample = (sin(2.0 * Math.PI * freq * t) * Short.MAX_VALUE * 0.6 * env).toInt()
                        if (offset + i < buffer.size) {
                            buffer[offset + i] = sample.toShort()
                        }
                    }
                    offset += count
                }

                val audioTrack = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(buffer, 0, buffer.size)
                audioTrack.play()
                // Auto release after sound completes
                launch {
                    kotlinx.coroutines.delay((totalSamples * 1000L / sampleRate) + 150)
                    try {
                        audioTrack.stop()
                        audioTrack.release()
                    } catch (_: Exception) {}
                }
            } catch (_: Exception) {
                // Audio synthesis safe catch
            }
        }
    }

    fun playRibbit() {
        vibrate(60, 200)
        // Cute dual-tone frog ribbit
        playToneSequence(
            listOf(
                320 to 60,
                270 to 80,
                380 to 90,
                300 to 120
            )
        )
    }

    fun playPoke() {
        vibrate(30, 150)
        // Cute upward pop
        playToneSequence(
            listOf(
                440 to 40,
                660 to 50,
                880 to 70
            )
        )
    }

    fun playChomp() {
        vibrate(45, 220)
        // Eating crunch
        playToneSequence(
            listOf(
                220 to 40,
                340 to 45,
                180 to 50,
                260 to 60
            )
        )
    }

    fun playCheer() {
        vibrate(80, 240)
        // Happy triumphant arpeggio
        playToneSequence(
            listOf(
                523 to 60,  // C5
                659 to 60,  // E5
                784 to 70,  // G5
                1046 to 150 // C6
            )
        )
    }

    fun playScream() {
        vibrate(120, 255)
        // Comical slide scream for the red guy meme
        playToneSequence(
            listOf(
                800 to 50,
                950 to 50,
                1100 to 60,
                1350 to 80,
                1600 to 120
            )
        )
    }

    fun playBounce() {
        vibrate(35, 140)
        // Boing effect
        playToneSequence(
            listOf(
                300 to 30,
                450 to 35,
                600 to 40,
                750 to 70
            )
        )
    }

    fun playSparkle() {
        vibrate(25, 100)
        playToneSequence(
            listOf(
                987 to 40,
                1318 to 40,
                1567 to 50,
                1975 to 80
            )
        )
    }

    fun onDestroy() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
    }
}
