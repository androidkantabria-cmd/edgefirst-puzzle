package com.example.puzzle.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

actual object PlatformSound {
    actual fun playSnap() {
        playTone(startFreq = 520.0, endFreq = 780.0, durationMs = 45, volume = 0.28)
    }

    actual fun playComplete() {
        playTone(startFreq = 523.25, endFreq = 783.99, durationMs = 180, volume = 0.30)
    }

    actual fun playPick() {
        playTone(startFreq = 290.0, endFreq = 370.0, durationMs = 24, volume = 0.16)
    }

    actual fun playDropInBox() {
        playTone(startFreq = 220.0, endFreq = 140.0, durationMs = 36, volume = 0.20)
    }

    actual fun playGroupMerge() {
        playTone(startFreq = 440.0, endFreq = 660.0, durationMs = 55, volume = 0.24)
    }

    actual fun playEdgeFrameDone() {
        playTone(startFreq = 587.33, endFreq = 880.0, durationMs = 140, volume = 0.28)
    }

    private fun playTone(startFreq: Double, endFreq: Double, durationMs: Int, volume: Double) {
        thread(isDaemon = true) {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs) / 1000
                val samples = ShortArray(count)
                var phase = 0.0
                for (i in 0 until count) {
                    val t = i.toDouble() / count
                    val freq = startFreq + (endFreq - startFreq) * t
                    val env = exp(-t * 5.0)
                    phase += 2.0 * PI * freq / sampleRate
                    samples[i] = (sin(phase) * env * volume * Short.MAX_VALUE).toInt().toShort()
                }
                val track = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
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
                        .setBufferSizeInBytes(samples.size * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()
                } else {
                    @Suppress("DEPRECATION")
                    AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        samples.size * 2,
                        AudioTrack.MODE_STATIC
                    )
                }
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep(durationMs.toLong() + 30L)
                track.release()
            }
        }
    }
}
