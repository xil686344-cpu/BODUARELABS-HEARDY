package dev.boduarelabs.privazam.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Stesso schema del Python: brani + hash. Solo storage locale. */
class SongDb(ctx: Context) : SQLiteOpenHelper(ctx, "privazam.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE songs(id INTEGER PRIMARY KEY, title TEXT NOT NULL, artist TEXT NOT NULL, duration_s REAL NOT NULL, hash_count INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE hashes(hash TEXT NOT NULL, song_id INTEGER NOT NULL REFERENCES songs(id) ON DELETE CASCADE, t INTEGER NOT NULL)")
        db.execSQL("CREATE INDEX idx_hashes_hash ON hashes(hash)")
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, cur: Int) {}

    fun addSong(title: String, artist: String, durationS: Double, pairs: List<Pair<String, Int>>): Long {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put("title", title); cv.put("artist", artist)
        cv.put("duration_s", durationS); cv.put("hash_count", pairs.size)
        val id = db.insert("songs", null, cv)
        db.beginTransaction()
        try {
            for ((h, t) in pairs) {
                val hc = ContentValues()
                hc.put("hash", h); hc.put("song_id", id); hc.put("t", t)
                db.insert("hashes", null, hc)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return id
    }

    data class Hit(val songId: Long, val title: String, val artist: String, val score: Int, val confidence: Double)

    /** Istogramma offset come il Python: vince un offset con >= 8 voti. */
    fun identify(pairs: List<Pair<String, Int>>, minPairs: Int = 8): Hit? {
        if (pairs.isEmpty()) return null
        val db = readableDatabase
        val votes = HashMap<Pair<Long, Int>, Int>()
        for ((h, tq) in pairs) {
            db.rawQuery("SELECT song_id, t FROM hashes WHERE hash = ?", arrayOf(h)).use { c ->
                while (c.moveToNext()) {
                    val key = c.getLong(0) to (c.getInt(1) - tq)
                    votes[key] = (votes[key] ?: 0) + 1
                }
            }
        }
        val (key, score) = votes.maxByOrNull { it.value } ?: return null
        if (score < minPairs) return null
        db.rawQuery("SELECT title, artist FROM songs WHERE id = ?", arrayOf(key.first.toString())).use { c ->
            if (!c.moveToFirst()) return null
            return Hit(key.first, c.getString(0), c.getString(1), score, score.toDouble() / pairs.size)
        }
    }
}
