package de.pianoflow.ui.extra

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack

/** Ganz einfacher Klavier-ähnlicher Klang für das Akkord-Lexikon. */
object MiniSynth {
    fun arpeggio(midis: List<Int>) {
        Thread { for (m in midis) { play(listOf(m), 900); Thread.sleep(380) } }.start()
    }

    fun play(midis: List<Int>, ms: Int = 1200) {
        Thread {
            try {
                val sr = 22050
                val n = sr * ms / 1000
                val buf = ShortArray(n)
                for (i in 0 until n) {
                    val t = i.toDouble() / sr
                    var v = 0.0
                    for (m in midis) {
                        val f = 440.0 * Math.pow(2.0, (m - 69) / 12.0)
                        v += Math.sin(2 * Math.PI * f * t) + 0.3 * Math.sin(4 * Math.PI * f * t)
                    }
                    val env = Math.exp(-3.0 * t / (ms / 1000.0)) * minOf(1.0, (n - i) / (sr * 0.03))
                    buf[i] = (v / (midis.size * 1.6) * env * 28000).toInt().toShort()
                }
                val at = AudioTrack.Builder()
                    .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
                    .setAudioFormat(AudioFormat.Builder().setSampleRate(sr).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(n * 2).setTransferMode(AudioTrack.MODE_STATIC).build()
                at.write(buf, 0, n)
                at.play()
                Thread.sleep(ms + 200L)
                at.release()
            } catch (e: Exception) { }
        }.start()
    }
}
