package dev.boduarelabs.privazam

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import dev.boduarelabs.privazam.audio.Recorder
import dev.boduarelabs.privazam.audio.WavReader
import dev.boduarelabs.privazam.data.SongDb
import dev.boduarelabs.privazam.fp.Fingerprinter
import java.io.File

/** Shell minima: registra 10 s dal microfono e cerca nella libreria locale. */
class MainActivity : AppCompatActivity() {
    private lateinit var db: SongDb
    private lateinit var out: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = SongDb(this)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val btn = Button(this).apply { text = "Ascolta 10 s e riconosci" }
        out = TextView(this).apply { text = "Libreria solo sul telefono. Niente rete." }
        layout.addView(btn); layout.addView(out)
        setContentView(layout)
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        btn.setOnClickListener { listen() }
    }

    private fun listen() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            out.text = "Serve il permesso microfono."
            return
        }
        out.text = "Ascolto…"
        Thread {
            try {
                val x = Recorder().record(10f)
                val pairs = Fingerprinter.fingerprint(x)
                val hit = db.identify(pairs)
                runOnUiThread {
                    out.text = hit?.let {
                        "Riconosciuto: ${it.title} — ${it.artist}\nscore ${it.score}, ${(it.confidence * 100).toInt()}%"
                    } ?: "Nessuna corrispondenza."
                }
            } catch (e: Exception) {
                runOnUiThread { out.text = "Errore: ${e.message}" }
            }
        }.start()
    }

    @Suppress("unused")
    private fun addWavExample(file: File, title: String, artist: String) {
        val (samples, sr) = WavReader.read(file).let { it.samples to it.sampleRate }
        val x = WavReader.to8000(samples, sr)
        db.addSong(title, artist, x.size / 8000.0, Fingerprinter.fingerprint(x))
    }
}
