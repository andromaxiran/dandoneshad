package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundEffectType {
    TAP_POP,
    GERM_ZAP,
    BRUSH_SWISH,
    FLOSS_PING,
    WATER_SPLASH,
    STAR_CHIME,
    VICTORY_FANFARE
}

class AudioFeedbackEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var soundEnabled = true

    @Volatile
    private var voiceEnabled = true

    @Volatile
    private var ttsReady = false

    @Volatile
    private var persianAvailable = false

    @Volatile
    private var lastSwishTimeMs = 0L

    private var tts: TextToSpeech? = null

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    val faLocale = Locale("fa", "IR")
                    val res = engine.setLanguage(faLocale)
                    persianAvailable = res != TextToSpeech.LANG_MISSING_DATA &&
                        res != TextToSpeech.LANG_NOT_SUPPORTED
                    engine.setSpeechRate(0.95f)
                    engine.setPitch(1.08f)
                    ttsReady = true
                }
            }
        } catch (_: Throwable) {
            ttsReady = false
        }
    }

    fun updatePreferences(soundEnabled: Boolean, voiceEnabled: Boolean) {
        this.soundEnabled = soundEnabled
        this.voiceEnabled = voiceEnabled
        if (!voiceEnabled) {
            try {
                tts?.stop()
            } catch (_: Throwable) {
            }
        }
    }

    fun speakPersian(text: String) {
        if (!voiceEnabled || !ttsReady || !persianAvailable) return
        try {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "dandoon_tts_${System.nanoTime()}")
        } catch (_: Throwable) {
        }
    }

    fun stopSpeech() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
        }
    }

    fun playEffect(type: SoundEffectType) {
        if (!soundEnabled) return
        val now = System.currentTimeMillis()
        if (type == SoundEffectType.BRUSH_SWISH) {
            if (now - lastSwishTimeMs < 180L) return
            lastSwishTimeMs = now
        }
        scope.launch {
            playSynthesizedWave(type)
        }
    }

    private fun playSynthesizedWave(type: SoundEffectType) {
        val sampleRate = 22050
        val samples: ShortArray = when (type) {
            SoundEffectType.TAP_POP -> generateSweep(sampleRate, 0.08, 440.0, 760.0, 0.35)
            SoundEffectType.GERM_ZAP -> generateSweep(sampleRate, 0.13, 880.0, 320.0, 0.42)
            SoundEffectType.BRUSH_SWISH -> generateSoftBubbleSwish(sampleRate, 0.12)
            SoundEffectType.FLOSS_PING -> generateSweep(sampleRate, 0.15, 660.0, 990.0, 0.38)
            SoundEffectType.WATER_SPLASH -> generateSoftBubbleSwish(sampleRate, 0.18)
            SoundEffectType.STAR_CHIME -> generateArpeggio(sampleRate, listOf(523.25, 659.25, 783.99), 0.09)
            SoundEffectType.VICTORY_FANFARE -> generateArpeggio(
                sampleRate,
                listOf(523.25, 659.25, 783.99, 1046.5),
                0.12
            )
        }

        try {
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferBytes = maxOf(minBuffer, samples.size * 2)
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
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(bufferBytes)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((samples.size * 1000L / sampleRate) + 40L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
        }
    }

    private fun generateSweep(
        sampleRate: Int,
        durationSec: Double,
        startFreq: Double,
        endFreq: Double,
        volume: Double
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * PI * freq / sampleRate
            val envelope = sin(PI * t) * exp(-2.2 * t)
            val sample = (sin(phase) * envelope * volume * Short.MAX_VALUE).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateSoftBubbleSwish(sampleRate: Int, durationSec: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = 320.0 + 280.0 * sin(t * PI * 3.0)
            phase += 2.0 * PI * freq / sampleRate
            val envelope = sin(PI * t)
            val sample = (sin(phase) * envelope * 0.25 * Short.MAX_VALUE).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateArpeggio(
        sampleRate: Int,
        notesHz: List<Double>,
        noteDurationSec: Double
    ): ShortArray {
        val perNote = (sampleRate * noteDurationSec).toInt()
        val out = ShortArray(perNote * notesHz.size)
        notesHz.forEachIndexed { idx, freq ->
            for (i in 0 until perNote) {
                val t = i.toDouble() / perNote
                val phase = 2.0 * PI * freq * (i.toDouble() / sampleRate)
                val env = sin(PI * t) * exp(-1.5 * t)
                val sample = (sin(phase) * env * 0.42 * Short.MAX_VALUE).toInt()
                out[idx * perNote + i] =
                    sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return out
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        }
    }
}
