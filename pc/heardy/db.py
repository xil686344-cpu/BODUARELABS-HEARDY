"""Database locale SQLite: brani + hash. Niente rete, mai."""

import sqlite3
from pathlib import Path

SCHEMA = """
CREATE TABLE IF NOT EXISTS songs (
    id INTEGER PRIMARY KEY,
    title TEXT NOT NULL,
    artist TEXT NOT NULL,
    duration_s REAL NOT NULL,
    hash_count INTEGER NOT NULL
);
CREATE TABLE IF NOT EXISTS hashes (
    hash TEXT NOT NULL,
    song_id INTEGER NOT NULL REFERENCES songs(id) ON DELETE CASCADE,
    t INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_hashes_hash ON hashes(hash);
"""


class SongDb:
    def __init__(self, path: str | Path):
        self.path = Path(path)
        self.conn = sqlite3.connect(str(self.path))
        self.conn.execute("PRAGMA foreign_keys = ON")
        self.conn.executescript(SCHEMA)

    def close(self) -> None:
        self.conn.close()

    def add_song(
        self, title: str, artist: str, duration_s: float,
        pairs: list[tuple[str, int]],
    ) -> int:
        cur = self.conn.execute(
            "INSERT INTO songs(title, artist, duration_s, hash_count)"
            " VALUES (?, ?, ?, ?)",
            (title, artist, duration_s, len(pairs)),
        )
        song_id = int(cur.lastrowid)
        self.conn.executemany(
            "INSERT INTO hashes(hash, song_id, t) VALUES (?, ?, ?)",
            [(h, song_id, t) for h, t in pairs],
        )
        self.conn.commit()
        return song_id

    def songs(self) -> list[tuple[int, str, str, float, int]]:
        return list(
            self.conn.execute(
                "SELECT id, title, artist, duration_s, hash_count"
                " FROM songs ORDER BY id"
            )
        )

    def lookup(self, h: str) -> list[tuple[int, int]]:
        """Ritorna [(song_id, t_db)] per un hash."""
        return list(
            self.conn.execute(
                "SELECT song_id, t FROM hashes WHERE hash = ?", (h,)
            )
        )
