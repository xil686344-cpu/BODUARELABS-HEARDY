"""Impronte: coppie (ancora, bersaglio, dt) in stile Heardy, interi deterministici.

Per ogni frame: ancora = picco banda 2 (400-800 Hz, zona fondamentale voce).
Per dt in 2..8 frame: bersaglio = picco banda 4 (1600-2800 Hz, armoniche).
Hash "aaa:bbb:dd" + tempo ancora in frame. Stessa regola su Kotlin/Swift.
"""

from heardy import spectrum

ANCHOR_BAND = 2
TARGET_BAND = 4
DT_MIN = 2
DT_MAX = 8


def fingerprint(samples) -> list[tuple[str, int]]:
    """Ritorna [(hash, tempo_frame)]. Deterministico a meno di epsilon float."""
    fr = spectrum.frames(samples)
    if len(fr) == 0:
        return []
    mag = spectrum.magnitudes(fr)
    peaks = [spectrum.band_peaks(m) for m in mag]
    out: list[tuple[str, int]] = []
    n = len(peaks)
    for i in range(n):
        anchor = peaks[i][ANCHOR_BAND]
        if anchor < 0:
            continue
        for dt in range(DT_MIN, DT_MAX + 1):
            j = i + dt
            if j >= n:
                break
            target = peaks[j][TARGET_BAND]
            if target < 0:
                continue
            out.append((f"{anchor:03d}:{target:03d}:{dt:02d}", i))
    return out
