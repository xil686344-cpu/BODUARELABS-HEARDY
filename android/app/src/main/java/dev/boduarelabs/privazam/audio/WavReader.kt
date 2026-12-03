package dev.boduarelabs.privazam.audio

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Lettore WAV 16-bit minimale, niente dipendenze. */
object WavReader {
    data class Pcm(val samples: FloatArray, val sampleRate: Int)

    fun read(file: File): Pcm {
        val b = file.readBytes()
        require(b.size > 44 && b[0] == 'R'.code.toByte()) { "Non è un WAV" }
        val channels = ByteBuffer.wrap(b, 22, 2).order(ByteOrder.LITTLE_ENDIAN).short.toInt()
        val sr = ByteBuffer.wrap(b, 24, 4).order(ByteOrder.LITTLE_ENDIAN).int
        val bits = ByteBuffer.wrap(b, 34, 2).order(ByteOrder.LITTLE_ENDIAN).short.toInt()
        require(bits == 16) { "Solo 16 bit, trovato $bits" }
        // Cerca il chunk "data".
        var pos = 12
        while (!(b[pos] == 'd'.code.toByte() && b[pos + 1] == 'a'.code.toByte()) && pos < b.size - 8) {
            val size = ByteBuffer.wrap(b, pos + 4, 4).order(ByteOrder.LITTLE_ENDIAN).int
            pos += 8 + size
        }
        val dataSize = ByteBuffer.wrap(b, pos + 4, 4).order(ByteOrder.LITTLE_ENDIAN).int
        val start = pos + 8
        val frames = dataSize / 2 / channels
        val out = FloatArray(frames)
        val bb = ByteBuffer.wrap(b, start, frames * channels * 2).order(ByteOrder.LITTLE_ENDIAN)
        for (f in 0 until frames) {
            var acc = 0
            for (c in 0 until channels) acc += bb.short.toInt()
            out[f] = (acc.toFloat() / channels) / 32768f
        }
        return Pcm(out, sr)
    }

    /** Stesso ricampionatore lineare del Python: risultati identici. */
    fun to8000(samples: FloatArray, sr: Int): FloatArray {
        if (sr == 8000) return samples
        val nOut = (samples.size.toDouble() / sr * 8000).toInt()
        if (nOut < 1) return FloatArray(0)
        return FloatArray(nOut) { o ->
            val pos = o.toDouble() * sr / 8000.0
            var i0 = pos.toInt().coerceIn(0, samples.size - 2)
            val frac = (pos - i0).toFloat()
            samples[i0] * (1 - frac) + samples[i0 + 1] * frac
        }
    }
}
