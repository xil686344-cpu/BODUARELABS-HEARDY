"""Abbinamento: istogramma degli offset temporali (metodo Shazam).

Per ogni hash della query, ogni occorrenza nel DB vota per
offset = t_db - t_query. Il brano vince se un singolo offset accumula
almeno MATCH_MIN_PAIRS voti: significa che i tempi relativi coincidono,
non solo i suoni isolati.
"""

from collections import Counter
from dataclasses import dataclass

from privazam.db import SongDb

MATCH_MIN_PAIRS = 8


@dataclass(frozen=True)
class Match:
    song_id: int
    title: str
    artist: str
    score: int
    confidence: float  # score / max(1, coppie query)


def identify(
    pairs: list[tuple[str, int]],
    db: SongDb,
    min_pairs: int = MATCH_MIN_PAIRS,
) -> Match | None:
    if not pairs:
        return None
    votes: Counter[tuple[int, int]] = Counter()
    for h, tq in pairs:
        for song_id, t_db in db.lookup(h):
            votes[(song_id, t_db - tq)] += 1
    if not votes:
        return None
    (best_song, _offset), score = votes.most_common(1)[0]
    if score < min_pairs:
        return None
    info = db.conn.execute(
        "SELECT title, artist FROM songs WHERE id = ?", (best_song,)
    ).fetchone()
    if info is None:
        return None
    title, artist = info
    return Match(
        song_id=best_song,
        title=title,
        artist=artist,
        score=score,
        confidence=score / max(1, len(pairs)),
    )
