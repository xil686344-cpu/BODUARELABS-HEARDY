"""Spettro: finestra di Hann + FFT, picchi per banda.

Parametri condivisi con i port Kotlin/Swift (vedi docs/ALGORITHM.md):
SR=8000, WIN=1024, HOP=512, 6 bande fisse in bin, soglia 10% del max di frame.
"""

import numpy as np

SR = 8000
WIN = 1024
HOP = 512
# (bin_inizio, bin_fine) inclusivi, vedi docs/ALGORITHM.md per i conti.
BANDS = ((6, 20), (21, 51), (52, 102), (103, 204), (205, 358), (359, 511))
PEAK_MIN_RATIO = 0.10

_HANN = 0.5 - 0.5 * np.cos(2.0 * np.pi * np.arange(WIN) / (WIN - 1))


def frames(samples: np.ndarray) -> np.ndarray:
    """Ritaglia frame da 1024 campioni ogni 512, con Hann applicata."""
    x = np.asarray(samples, dtype=np.float64)
    if len(x) < WIN:
        return np.zeros((0, WIN))
    n = 1 + (len(x) - WIN) // HOP
    idx = np.arange(WIN)[None, :] + HOP * np.arange(n)[:, None]
    return x[idx] * _HANN


def magnitudes(fr: np.ndarray) -> np.ndarray:
    """Magnitudine 0..512 per ogni frame."""
    spec = np.fft.rfft(fr, n=WIN)
    return np.abs(spec)


def band_peaks(mag: np.ndarray) -> list[int]:
    """Picco per banda (bin, -1 se sotto soglia). Pareggio -> bin più basso."""
    gmax = float(np.max(mag[6:512])) if mag.shape[0] > 512 else 0.0
    if gmax <= 0.0:
        return [-1] * len(BANDS)
    out: list[int] = []
    for lo, hi in BANDS:
        seg = mag[lo : hi + 1]
        best = int(np.argmax(seg)) + lo
        out.append(best if float(mag[best]) >= PEAK_MIN_RATIO * gmax else -1)
    return out
