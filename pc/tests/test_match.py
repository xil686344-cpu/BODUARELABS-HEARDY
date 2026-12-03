"""Match vero: estratto rumoroso di A deve vincere su B."""

from privazam import fingerprint, matcher
from privazam.db import SongDb
from tests.synth import excerpt_with_noise, song_a, song_b


def _seeded_db(path):
    db = SongDb(path)
    a = song_a()
    b = song_b()
    db.add_song("Alba Elettrica", "Neon Coast", len(a) / 8000.0,
                fingerprint.fingerprint(a))
    db.add_song("Notte Fonda", "Vetro Opaco", len(b) / 8000.0,
                fingerprint.fingerprint(b))
    return db


def test_identifies_noisy_excerpt(tmp_path):
    db = _seeded_db(tmp_path / "lib.db")
    clip = excerpt_with_noise(song_a(), start_s=1.0, seconds=8.0)
    m = matcher.identify(fingerprint.fingerprint(clip), db)
    db.close()
    assert m is not None
    assert m.title == "Alba Elettrica"
    assert m.score >= 8


def test_rejects_unknown_song(tmp_path):
    db = _seeded_db(tmp_path / "lib.db")
    other = excerpt_with_noise(song_b(), start_s=0.0, seconds=2.0)
    # Brano B c'è, ma un frammento troppo corto non basta per il quorum.
    m = matcher.identify(fingerprint.fingerprint(other[:8000]), db,
                         min_pairs=10_000)
    db.close()
    assert m is None


def test_short_clip_needs_quorum(tmp_path):
    db = _seeded_db(tmp_path / "lib.db")
    clip = excerpt_with_noise(song_a(), start_s=1.0, seconds=1.0)
    m = matcher.identify(fingerprint.fingerprint(clip), db, min_pairs=10_000)
    db.close()
    assert m is None
