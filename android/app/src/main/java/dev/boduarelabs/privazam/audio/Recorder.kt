package dev.boduarelabs.privazam.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder

/** Registra 8000 Hz mono 16-bit. Niente rete: i byte restano sul telefono. */
class Recorder(private val sampleRate: Int = 8000) {
    private var rec: AudioRecord? = null

    fun record(seconds: Float): FloatArray {
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        require(minBuf > 0) { "Microfono non disponibile a $sampleRate Hz" }
        val n = (seconds * sampleRate).toInt()
        val pcm = ShortArray(n)
        val rec = AudioRecord(
            MediaRecorder.AudioSource.MIC, sampleRate,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
            maxOf(minBuf, n * 2)
        )
        this.rec = rec
        try {
            rec.startRecording()
            var read = 0
            while (read < n) {
                val r = rec.read(pcm, read, n - read)
                if (r <= 0) break
                read += r
            }
            rec.stop()
        } finally {
            rec.release()
            this.rec = null
        }
        return FloatArray(n) { i -> pcm[i] / 32768f }
    }
}
