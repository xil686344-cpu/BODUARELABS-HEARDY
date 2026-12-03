"""CLI: privazam add/brani/ascolta/riconosci. Tutto locale."""

import argparse
import sys
from pathlib import Path

from privazam import audio, fingerprint, matcher
from privazam.db import SongDb

DEFAULT_DB = str(Path.home() / ".privazam" / "libreria.db")


def _open_db(path: str) -> SongDb:
    p = Path(path)
    p.parent.mkdir(parents=True, exist_ok=True)
    return SongDb(p)


def cmd_add(args) -> int:
    samples, sr = audio.read_wav(args.file)
    x = audio.to_8000(samples, sr)
    pairs = fingerprint.fingerprint(x)
    if not pairs:
        print("Nessuna impronta estraibile: audio troppo corto o silenzio.")
        return 1
    db = _open_db(args.db)
    song_id = db.add_song(args.title, args.artist, len(x) / 8000.0, pairs)
    db.close()
    print(f"Brano #{song_id}: {args.title} — {args.artist} ({len(pairs)} hash)")
    return 0


def cmd_list(args) -> int:
    db = _open_db(args.db)
    for sid, title, artist, dur, n in db.songs():
        print(f"#{sid} {title} — {artist} ({dur:.1f}s, {n} hash)")
    db.close()
    return 0


def _identify_file(path: str, db: SongDb, seconds: float | None) -> int:
    samples, sr = audio.read_wav(path)
    x = audio.to_8000(samples, sr)
    if seconds is not None:
        x = x[: int(seconds * 8000)]
    pairs = fingerprint.fingerprint(x)
    m = matcher.identify(pairs, db)
    if m is None:
        print("Nessuna corrispondenza nella libreria locale.")
        return 2
    print(f"Riconosciuto: {m.title} — {m.artist}")
    print(f"score {m.score} coppie, confidenza {m.confidence * 100:.1f}%")
    return 0


def cmd_id(args) -> int:
    db = _open_db(args.db)
    rc = _identify_file(args.file, db, args.seconds)
    db.close()
    return rc


def cmd_listen(args) -> int:
    print(f"Ascolto {args.seconds:.0f}s dal microfono… (resta tutto sul PC)")
    try:
        x = audio.record(args.seconds)
    except RuntimeError as exc:
        print(exc)
        return 1
    pairs = fingerprint.fingerprint(x)
    db = _open_db(args.db)
    m = matcher.identify(pairs, db)
    db.close()
    if m is None:
        print("Nessuna corrispondenza nella libreria locale.")
        return 2
    print(f"Riconosciuto: {m.title} — {m.artist}")
    print(f"score {m.score} coppie, confidenza {m.confidence * 100:.1f}%")
    return 0


def main(argv=None) -> int:
    ap = argparse.ArgumentParser(prog="privazam",
                                 description="Shazam privato, tutto on-device.")
    ap.add_argument("--db", default=DEFAULT_DB)
    sub = ap.add_subparsers(dest="cmd", required=True)

    p_add = sub.add_parser("add", help="Aggiunge un WAV alla libreria")
    p_add.add_argument("file")
    p_add.add_argument("--title", required=True)
    p_add.add_argument("--artist", default="Sconosciuto")
    p_add.set_defaults(func=cmd_add)

    p_list = sub.add_parser("list", help="Elenca i brani")
    p_list.set_defaults(func=cmd_list)

    p_id = sub.add_parser("id", help="Riconosce un file WAV")
    p_id.add_argument("file")
    p_id.add_argument("--seconds", type=float, default=10.0)
    p_id.set_defaults(func=cmd_id)

    p_li = sub.add_parser("listen", help="Riconosce dal microfono")
    p_li.add_argument("--seconds", type=float, default=10.0)
    p_li.set_defaults(func=cmd_listen)

    args = ap.parse_args(argv)
    return args.func(args)


if __name__ == "__main__":
    sys.exit(main())
