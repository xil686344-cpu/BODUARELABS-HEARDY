package dev.boduarelabs.heardy

import android.Manifest
import android.animation.ValueAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import dev.boduarelabs.heardy.audio.Recorder
import dev.boduarelabs.heardy.data.SongDb
import dev.boduarelabs.heardy.fp.Fingerprinter
import java.net.URLEncoder
import kotlin.math.cos
import kotlin.math.sin

/** Schermata nera, cerchio che vibra in ascolto, implosione nel titolo + link piattaforme. */
class MainActivity : AppCompatActivity() {

    private enum class Phase { IDLE, LISTENING, IMPLODING, DONE }

    private inner class CircleView(context: android.content.Context) : View(context) {
        var phase = Phase.IDLE
        var t = 0f
        var implodeK = 0f
        private val white = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 7f
        }
        private val faint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(70, 255, 255, 255); style = Paint.Style.STROKE; strokeWidth = 3f
        }
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0x10, 0x10, 0x14); style = Paint.Style.FILL
        }
        private val teal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0x5E, 0xEA, 0xD4); style = Paint.Style.STROKE; strokeWidth = 7f
        }

        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            val cx = width / 2f
            val cy = height / 2f
            val base = (width.coerceAtMost(height) / 2f - 28f).coerceAtLeast(60f)
            when (phase) {
                Phase.IDLE -> {
                    c.drawCircle(cx, cy, base, fill)
                    c.drawCircle(cx, cy, base, white)
                }
                Phase.LISTENING -> {
                    val vib = 11f * sin(2 * Math.PI.toFloat() * 3 * t) +
                        5f * sin(2 * Math.PI.toFloat() * 9 * t + 1)
                    val dx = 6f * sin(2 * Math.PI.toFloat() * 11 * t)
                    val dy = 6f * cos(2 * Math.PI.toFloat() * 13 * t)
                    val r = base + vib
                    for (k in 0..1) {
                        val ph = ((t * 0.9f) + k * 0.5f) % 1f
                        faint.alpha = ((1 - ph) * 80).toInt()
                        c.drawCircle(cx + dx * 0.4f, cy + dy * 0.4f, r + 24 + ph * 130, faint)
                    }
                    c.drawCircle(cx + dx, cy + dy, r, fill)
                    white.alpha = 255
                    c.drawCircle(cx + dx, cy + dy, r, white)
                    teal.alpha = 255
                    val sweep = ((t % 10f) / 10f) * 360f
                    c.drawArc(cx + dx - r - 16, cy + dy - r - 16, cx + dx + r + 16, cy + dy + r + 16,
                        -90f, sweep, false, teal)
                }
                Phase.IMPLODING -> {
                    val r = base * (1 - implodeK * 0.88f) + 4
                    for (j in 0..2) {
                        val er = (base + 60 + j * 44) * (1 - implodeK * 0.92f)
                        white.alpha = ((60 + implodeK * 150) * (1 - j * 0.25f)).toInt().coerceAtMost(255)
                        if (er > 4) c.drawCircle(cx, cy, er, white)
                    }
                    white.alpha = 255
                    c.drawCircle(cx, cy, r.coerceAtLeast(4f), white)
                }
                Phase.DONE -> {
                    teal.alpha = 120
                    c.drawCircle(cx, cy, 120f, teal)
                    faint.alpha = 70
                    c.drawCircle(cx, cy, 84f, faint)
                    val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                    c.drawCircle(cx, cy, 18f, dot)
                }
            }
        }
    }

    private lateinit var db: SongDb
    private lateinit var circle: CircleView
    private lateinit var status: TextView
    private lateinit var pill: TextView
    private lateinit var titleV: TextView
    private lateinit var artistV: TextView
    private lateinit var scoreV: TextView
    private lateinit var linksRow1: LinearLayout
    private lateinit var linksRow2: LinearLayout
    private var ticker: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = SongDb(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(Color.rgb(0x06, 0x06, 0x08))
            setPadding(32, 48, 32, 48)
        }
        val top = TextView(this).apply {
            text = "HEARDY   ● 100% offline"
            setTextColor(Color.rgb(0x8B, 0x8B, 0x96))
            textSize = 13f
        }
        circle = CircleView(this).apply {
            layoutParams = LinearLayout.LayoutParams(560, 560)
        }
        status = TextView(this).apply {
            text = "Libreria solo sul telefono. Niente rete."
            setTextColor(Color.WHITE); textSize = 17f; gravity = Gravity.CENTER
        }
        val btn = Button(this).apply { text = "Ascolta 10 s e riconosci" }
        pill = TextView(this).apply {
            textSize = 14f; gravity = Gravity.CENTER
            setTextColor(Color.rgb(0x5E, 0xEA, 0xD4)); visibility = View.GONE
        }
        titleV = TextView(this).apply {
            textSize = 30f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); visibility = View.GONE
        }
        artistV = TextView(this).apply {
            textSize = 18f; gravity = Gravity.CENTER
            setTextColor(Color.rgb(0xB9, 0xB9, 0xC4)); visibility = View.GONE
        }
        scoreV = TextView(this).apply {
            textSize = 14f; gravity = Gravity.CENTER
            setTextColor(Color.rgb(0xFF, 0xD7, 0x5E)); visibility = View.GONE
        }
        linksRow1 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; visibility = View.GONE
        }
        linksRow2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; visibility = View.GONE
        }
        root.addView(top); root.addView(circle); root.addView(status)
        root.addView(pill); root.addView(titleV); root.addView(artistV); root.addView(scoreV)
        root.addView(btn); root.addView(linksRow1); root.addView(linksRow2)
        setContentView(root)
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        btn.setOnClickListener { listen(btn) }
    }

    private fun listen(btn: Button) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            status.text = "Serve il permesso microfono."
            return
        }
        hideResult()
        btn.isEnabled = false
        status.text = "Ascolto…"
        circle.phase = Phase.LISTENING
        ticker?.cancel()
        ticker = ValueAnimator.ofFloat(0f, 100f).apply {
            duration = 10_000; interpolator = LinearInterpolator()
            addUpdateListener { a ->
                circle.t = (a.animatedValue as Float) / 10f
                circle.invalidate()
            }
            start()
        }
        Thread {
            try {
                val x = Recorder().record(10f)
                val pairs = Fingerprinter.fingerprint(x)
                val hit = db.identify(pairs)
                runOnUiThread {
                    ticker?.cancel()
                    circle.phase = Phase.IMPLODING
                    ValueAnimator.ofFloat(0f, 1f).apply {
                        duration = 600
                        addUpdateListener { a ->
                            circle.implodeK = a.animatedValue as Float
                            circle.invalidate()
                        }
                        start()
                    }
                    circle.postDelayed({
                        circle.phase = Phase.DONE
                        circle.invalidate()
                        btn.isEnabled = true
                        if (hit != null) showResult(hit.title, hit.artist, hit.score, hit.confidence)
                        else status.text = "Nessuna corrispondenza."
                    }, 650)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    ticker?.cancel()
                    circle.phase = Phase.IDLE; circle.invalidate()
                    btn.isEnabled = true
                    status.text = "Errore: ${e.message}"
                }
            }
        }.start()
    }

    private fun hideResult() {
        pill.visibility = View.GONE; titleV.visibility = View.GONE
        artistV.visibility = View.GONE; scoreV.visibility = View.GONE
        linksRow1.visibility = View.GONE; linksRow2.visibility = View.GONE
        linksRow1.removeAllViews(); linksRow2.removeAllViews()
    }

    private fun showResult(title: String, artist: String, score: Int, conf: Float) {
        val q = URLEncoder.encode("$title $artist", "UTF-8")
        status.text = ""
        pill.text = "✓ RICONOSCIUTA"
        pill.visibility = View.VISIBLE
        titleV.text = title; titleV.visibility = View.VISIBLE
        artistV.text = artist; artistV.visibility = View.VISIBLE
        scoreV.text = "score $score, ${(conf * 100).toInt()}%"
        scoreV.visibility = View.VISIBLE
        val links = listOf(
            "YouTube" to "https://www.youtube.com/results?search_query=$q",
            "Spotify" to "https://open.spotify.com/search/$q",
            "Apple Music" to "https://music.apple.com/search?term=$q",
            "SoundCloud" to "https://soundcloud.com/search?q=$q"
        )
        links.take(2).forEach { (label, url) -> linksRow1.addView(linkButton(label, url)) }
        links.drop(2).forEach { (label, url) -> linksRow2.addView(linkButton(label, url)) }
        linksRow1.visibility = View.VISIBLE; linksRow2.visibility = View.VISIBLE
    }

    private fun linkButton(label: String, url: String): Button {
        return Button(this).apply {
            text = "↗ $label"
            setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        }
    }
}
