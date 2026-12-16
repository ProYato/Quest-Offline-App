package com.offlinequest.app.system.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

enum class AmbientSoundscape(val label: String) {
    NONE("Silent"),
    RAIN("Rain on Leaves"),
    FOREST("Forest Wind"),
    FIREPLACE("Cozy Fireplace"),
    BROWN_NOISE("Brown Noise")
}

@Singleton
class AmbientSoundPlayer @Inject constructor() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null
    private var audioTrack: AudioTrack? = null
    var currentSoundscape: AmbientSoundscape = AmbientSoundscape.NONE
        private set

    fun play(soundscape: AmbientSoundscape) {
        stop()
        currentSoundscape = soundscape
        if (soundscape == AmbientSoundscape.NONE) return

        val sampleRate = 22050
        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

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
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        track.play()

        playJob = scope.launch {
            val buffer = ShortArray(bufferSize / 2)
            var lastOut = 0f
            var b0 = 0f
            var b1 = 0f
            var b2 = 0f
            var crackleCountdown = 0

            while (isActive) {
                for (i in buffer.indices) {
                    val white = Random.nextFloat() * 2f - 1f
                    val sample = when (soundscape) {
                        AmbientSoundscape.BROWN_NOISE -> {
                            lastOut = (lastOut + (0.02f * white)) / 1.02f
                            lastOut * 1.8f
                        }
                        AmbientSoundscape.RAIN -> {
                            b0 = 0.997f * b0 + white * 0.029f
                            b1 = 0.985f * b1 + white * 0.032f
                            b2 = 0.950f * b2 + white * 0.048f
                            (b0 + b1 + b2 + white * 0.08f) * 0.25f
                        }
                        AmbientSoundscape.FOREST -> {
                            lastOut = 0.992f * lastOut + white * 0.015f
                            lastOut * 1.4f
                        }
                        AmbientSoundscape.FIREPLACE -> {
                            lastOut = 0.985f * lastOut + white * 0.025f
                            var crackle = 0f
                            if (crackleCountdown <= 0 && Random.nextFloat() < 0.0005f) {
                                crackleCountdown = 25
                            }
                            if (crackleCountdown > 0) {
                                crackle = white * 0.35f * (crackleCountdown / 25f)
                                crackleCountdown--
                            }
                            (lastOut * 1.3f) + crackle
                        }
                        AmbientSoundscape.NONE -> 0f
                    }
                    buffer[i] = (sample.coerceIn(-0.95f, 0.95f) * Short.MAX_VALUE * 0.4f).toInt().toShort()
                }
                runCatching { track.write(buffer, 0, buffer.size) }
            }
        }
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        }
        audioTrack = null
        currentSoundscape = AmbientSoundscape.NONE
    }
}
