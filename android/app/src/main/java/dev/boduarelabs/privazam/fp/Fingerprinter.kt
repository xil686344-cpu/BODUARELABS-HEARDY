package dev.boduarelabs.privazam.fp

/** Impronte Shazam-like, stessi parametri del core Python (docs/ALGORITHM.md).
 *  SR=8000, WIN=1024, HOP=512, Hann, 6 bande fisse, ancora banda 2,
 *  bersaglio banda 4, dt 2..8, soglia 10%. Niente dipendenze. */
object Fingerprinter {
    const val SR = 8000
    const val WIN = 1024
    const val HOP = 512
    // (inizio, fine) inclusivi — vedi docs/ALGORITHM.md per i conti.
    val BANDS = arrayOf(6 to 20, 21 to 51, 52 to 102, 103 to 204, 205 to 358, 359 to 511)
    const val ANCHOR_BAND = 2
    const val TARGET_BAND = 4
    const val DT_MIN = 2
    const val DT_MAX = 8
    const val PEAK_MIN_RATIO = 0.10

    fun hann(): DoubleArray =
        DoubleArray(WIN) { n -> 0.5 - 0.5 * kotlin.math.cos(2.0 * Math.PI * n / (WIN - 1)) }

    /** FFT radix-2 in-place su (re, im). */
    fun fft(re: DoubleArray, im: DoubleArray) {
        var j = 0
        for (i in 1 until re.size) {
            var bit = re.size shr 1
            while (j and bit != 0) { j = j xor bit; bit = bit shr 1 }
            j = j xor bit
            if (i < j) {
                var t = re[i]; re[i] = re[j]; re[j] = t
                t = im[i]; im[i] = im[j]; im[j] = t
            }
        }
        var len = 2
        while (len <= re.size) {
            val ang = -2.0 * Math.PI / len
            val wr = kotlin.math.cos(ang); val wi = kotlin.math.sin(ang)
            var i = 0
            while (i < re.size) {
                var cwr = 1.0; var cwi = 0.0
                for (k in 0 until len / 2) {
                    val ur = re[i + k]; val ui = im[i + k]
                    val vr = re[i + k + len / 2] * cwr - im[i + k + len / 2] * cwi
                    val vi = re[i + k + len / 2] * cwi + im[i + k + len / 2] * cwr
                    re[i + k] = ur + vr; im[i + k] = ui + vi
                    re[i + k + len / 2] = ur - vr; im[i + k + len / 2] = ui - vi
                    val nwr = cwr * wr - cwi * wi
                    cwi = cwr * wi + cwi * wr
                    cwr = nwr
                }
                i += len
            }
            len = len shl 1
        }
    }

    /** Picco per banda su magnitudini 0..512 (-1 se sotto soglia). */
    fun bandPeaks(mag: DoubleArray): IntArray {
        var gmax = 0.0
        for (b in 6..511) if (mag[b] > gmax) gmax = mag[b]
        if (gmax <= 0.0) return IntArray(BANDS.size) { -1 }
        return IntArray(BANDS.size) { bi ->
            val (lo, hi) = BANDS[bi]
            var best = lo
            for (b in lo + 1..hi) if (mag[b] > mag[best]) best = b
            if (mag[best] >= PEAK_MIN_RATIO * gmax) best else -1
        }
    }

    /** [(hash, tempoFrame)]. Deterministico come il Python. */
    fun fingerprint(samples: FloatArray): List<Pair<String, Int>> {
        if (samples.size < WIN) return emptyList()
        val hann = hann()
        val n = 1 + (samples.size - WIN) / HOP
        val peakTable = Array(n) { IntArray(BANDS.size) { -1 } }
        val re = DoubleArray(WIN); val im = DoubleArray(WIN)
        for (f in 0 until n) {
            for (k in 0 until WIN) { re[k] = samples[f * HOP + k] * hann[k]; im[k] = 0.0 }
            fft(re, im)
            val mag = DoubleArray(513) { k ->
                kotlin.math.sqrt(re[k] * re[k] + im[k] * im[k])
            }
            peakTable[f] = bandPeaks(mag)
        }
        val out = mutableListOf<Pair<String, Int>>()
        for (i in 0 until n) {
            val anchor = peakTable[i][ANCHOR_BAND]
            if (anchor < 0) continue
            for (dt in DT_MIN..DT_MAX) {
                val jj = i + dt
                if (jj >= n) break
                val target = peakTable[jj][TARGET_BAND]
                if (target < 0) continue
                out.add("%03d:%03d:%02d".format(anchor, target, dt) to i)
            }
        }
        return out
    }
}
