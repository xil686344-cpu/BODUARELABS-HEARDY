package dev.boduarelabs.privazam.fp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Parità col Python: il 440 Hz cade nel bin 56 (banda 2: 52..102). */
class FingerprinterTest {
    private fun tone(freq: Double, seconds: Double): FloatArray {
        val n = (seconds * Fingerprinter.SR).toInt()
        return FloatArray(n) { i ->
            (0.4 * kotlin.math.sin(2.0 * Math.PI * freq * i / Fingerprinter.SR)).toFloat()
        }
    }

    @Test
    fun peak440fallsInBin56() {
        val x = tone(440.0, 1.0)
        val pairs = Fingerprinter.fingerprint(x)
        assertTrue(pairs.isNotEmpty())
        // Tutte le ancore devono essere il bin 56 (tono puro stabile).
        assertTrue(pairs.all { it.first.startsWith("056:") })
        assertEquals(56, pairs[0].first.substring(0, 3).toInt())
    }

    @Test
    fun silenceGivesNoHashes() {
        assertTrue(Fingerprinter.fingerprint(FloatArray(16000)).isEmpty())
    }

    @Test
    fun deterministic() {
        val x = tone(330.0, 2.0)
        assertEquals(Fingerprinter.fingerprint(x), Fingerprinter.fingerprint(x))
    }
}
