package com.example.audio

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
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SiuuuSoundMode(
    val title: String,
    val subtitle: String,
    val basePitchMultiplier: Float,
    val echoIntensity: Float,
    val bassBoost: Float,
    val durationSeconds: Float
) {
    CLASSIC("SIUUU Clásico", "El grito legendario de Bernabéu y Turín", 1.0f, 0.3f, 1.0f, 1.5f),
    GOLDEN("Balón de Oro", "Mayor potencia con eco dorado de victoria", 1.15f, 0.5f, 1.4f, 1.8f),
    CHAMPIONS("Míster Champions", "Ecos de estadio en noche europea", 0.92f, 0.7f, 1.6f, 2.0f),
    ULTRA_REMIX("Siuuu Electro", "Tono agudo con explosión de graves", 1.35f, 0.4f, 1.8f, 1.4f)
}

class SiuuuAudioEngine(private val context: Context) {

    private val sampleRate = 44100
    private val scope = CoroutineScope(Dispatchers.Default)

    // Pre-generated audio tracks cache for zero latency playback
    private val audioCache = mutableMapOf<SiuuuSoundMode, ByteArray>()

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    init {
        // Warm up audio buffer cache in background
        scope.launch {
            SiuuuSoundMode.values().forEach { mode ->
                audioCache[mode] = generateSiuuuBuffer(mode)
            }
        }
    }

    fun playSiuuu(mode: SiuuuSoundMode, pitchOffset: Float = 1.0f, enableVibration: Boolean = true) {
        scope.launch {
            val pcmData = audioCache[mode] ?: generateSiuuuBuffer(mode)

            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )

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
                        .setSampleRate((sampleRate * pitchOffset).toInt())
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcmData.size.coerceAtLeast(minBufferSize))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(pcmData, 0, pcmData.size)
            audioTrack.play()

            // Release AudioTrack after playback finishes
            launch {
                val durationMs = (mode.durationSeconds * 1000 / pitchOffset).toLong()
                kotlinx.coroutines.delay(durationMs + 200)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (_: Exception) {}
            }
        }

        if (enableVibration) {
            triggerVibration(mode)
        }
    }

    private fun triggerVibration(mode: SiuuuSoundMode) {
        try {
            vibrator?.let { v ->
                if (v.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val timings = longArrayOf(0, 80, 50, 150, 50, 400)
                        val amplitudes = intArrayOf(0, 100, 0, 200, 0, 255)
                        val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
                        v.vibrate(effect)
                    } else {
                        @Suppress("DEPRECATION")
                        v.vibrate(500)
                    }
                }
            }
        } catch (_: Exception) {
            // Safe fallback if vibration permission or hardware fails
        }
    }

    /**
     * Synthesizes PCM 16-bit sound buffer representing the iconic vocal scream "S-I-I-I-I-U-U-U-U!"
     */
    private fun generateSiuuuBuffer(mode: SiuuuSoundMode): ByteArray {
        val totalSamples = (sampleRate * mode.durationSeconds).toInt()
        val pcm = ShortArray(totalSamples)

        val pitchMult = mode.basePitchMultiplier
        val sDuration = (sampleRate * 0.15f).toInt()
        val iDuration = (sampleRate * 0.45f).toInt()
        val uGlideDuration = (sampleRate * 0.50f).toInt()
        val tailDuration = totalSamples - (sDuration + iDuration + uGlideDuration)

        var phase = 0.0
        var subPhase = 0.0
        val random = Random(42)

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / sampleRate
            var sample = 0.0

            if (i < sDuration) {
                // Phase 1: "Sssss" - Filtered noise with high frequency hiss
                val env = (i.toFloat() / sDuration) * 0.4f
                val noise = (random.nextFloat() * 2f - 1f)
                sample = noise * env * 0.5
            } else if (i < sDuration + iDuration) {
                // Phase 2: "SIIII" - Crisp resonant vocal tone (~165Hz base pitch)
                val relI = (i - sDuration).toFloat() / iDuration
                val baseFreq = (165f + sin(relI * 15f) * 8f) * pitchMult
                val formant1 = baseFreq * 2.1f // Crisp vowel overtone
                val formant2 = baseFreq * 4.2f

                val env = sin(relI * PI).toFloat() * 0.85f
                phase += (2.0 * PI * baseFreq) / sampleRate
                val voiceWave = sin(phase) + 0.5 * sin(phase * 2.0) + 0.25 * sin(phase * 3.0) + 0.15 * sin(2.0 * PI * formant1 * t)

                // Crowd roar noise overlay
                val crowdNoise = (random.nextFloat() * 2f - 1f) * 0.12f

                sample = (voiceWave * 0.75 + crowdNoise) * env
            } else if (i < sDuration + iDuration + uGlideDuration) {
                // Phase 3: "UUUUU!" - Pitch drops to 110Hz, deep resonant throat power
                val relU = (i - sDuration - iDuration).toFloat() / uGlideDuration
                val currentPitch = (165f - relU * 60f) * pitchMult // Glide down
                val bassSub = (60f + sin(relU * 8f) * 10f) * pitchMult

                val env = exp(-relU * 1.5f) * 0.95f
                phase += (2.0 * PI * currentPitch) / sampleRate
                subPhase += (2.0 * PI * bassSub) / sampleRate

                val voiceU = sin(phase) + 0.8 * sin(phase * 0.5) + 0.4 * sin(subPhase) * mode.bassBoost

                // Stadium cheer
                val stadiumCheer = sin(2.0 * PI * 320 * t) * (random.nextFloat() * 0.15)

                sample = (voiceU * 0.8 + stadiumCheer) * env
            } else {
                // Phase 4: Echo tail & Sub-bass stadium decay
                val relTail = (i - sDuration - iDuration - uGlideDuration).toFloat() / tailDuration.coerceAtLeast(1)
                val env = exp(-relTail * 3.5f) * 0.5f

                val bassSub = 55f * pitchMult
                subPhase += (2.0 * PI * bassSub) / sampleRate

                // Reverberation delays
                val echoDelay = (sampleRate * 0.12f).toInt()
                val echoSample = if (i - echoDelay >= 0) (pcm[i - echoDelay].toDouble() / 32768.0) * mode.echoIntensity else 0.0

                sample = (sin(subPhase) * 0.6 + echoSample) * env
            }

            // Soft clipping / limiter to prevent distortion
            val maxAmp = 32000.0
            val scaledSample = (sample * maxAmp).coerceIn(-maxAmp, maxAmp)
            pcm[i] = scaledSample.toInt().toShort()
        }

        // Convert ShortArray to ByteArray PCM 16-bit Little Endian
        val byteArray = ByteArray(totalSamples * 2)
        for (idx in pcm.indices) {
            val v = pcm[idx].toInt()
            byteArray[idx * 2] = v.toByte()
            byteArray[idx * 2 + 1] = (v shr 8).toByte()
        }

        return byteArray
    }
}
