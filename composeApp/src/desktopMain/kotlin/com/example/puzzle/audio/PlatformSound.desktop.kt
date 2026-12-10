package com.example.puzzle.audio

import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

actual object PlatformSound {
    actual fun playSnap() {
        playTone(startFreq = 520.0, endFreq = 780.0, durationMs = 45, volume = 0.25)
    }

    actual fun playComplete() {
        playTone(startFreq = 523.25, endFreq = 783.99, durationMs = 180, volume = 0.28)
    }

    actual fun playPick() {
        playTone(startFreq = 290.0, endFreq = 370.0, durationMs = 24, volume = 0.14)
    }

    actual fun playDropInBox() {
        playTone(startFreq = 220.0, endFreq = 140.0, durationMs = 36, volume = 0.18)
    }

    actual fun playGroupMerge() {
        playTone(startFreq = 440.0, endFreq = 660.0, durationMs = 55, volume = 0.22)
    }

    actual fun playEdgeFrameDone() {
        playTone(startFreq = 587.33, endFreq = 880.0, durationMs = 140, volume = 0.26)
    }

    private fun playTone(startFreq: Double, endFreq: Double, durationMs: Int, volume: Double) {
        thread(isDaemon = true) {
            runCatching {
                val sampleRate = 22050f
                val count = ((sampleRate * durationMs) / 1000).toInt()
                val buf = ByteArray(count * 2)
                var phase = 0.0
                for (i in 0 until count) {
                    val t = i.toDouble() / count
                    val freq = startFreq + (endFreq - startFreq) * t
                    val env = exp(-t * 5.0)
                    phase += 2.0 * PI * freq / sampleRate
                    val sample = (sin(phase) * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767)
                    buf[i * 2] = (sample and 0xFF).toByte()
                    buf[i * 2 + 1] = ((sample ushr 8) and 0xFF).toByte()
                }
                val format = AudioFormat(sampleRate, 16, 1, true, false)
                AudioSystem.getSourceDataLine(format).use { line ->
                    line.open(format, buf.size)
                    line.start()
                    line.write(buf, 0, buf.size)
                    line.drain()
                }
            }
        }
    }
}
