"""FFT e picchi: il 440 Hz deve cadere nel bin 56, banda 2."""

import numpy as np

from privazam import fingerprint, spectrum
from tests.synth import tone


def test_fft_peak_bin_440hz():
    x = tone(440.0, 1.0)
    fr = spectrum.frames(x)
    mag = spectrum.magnitudes(fr)
    peaks = spectrum.band_peaks(mag[len(mag) // 2])
    # 440 / (8000/1024) = 56.3 -> bin 56, dentro la banda 2 (52..102).
    assert peaks[2] == 56


def test_fingerprint_is_deterministic():
    from tests.synth import song_a
    x = song_a(3.0)
    assert fingerprint.fingerprint(x) == fingerprint.fingerprint(x)
    assert len(fingerprint.fingerprint(x)) > 50


def test_silence_gives_no_hashes():
    x = np.zeros(8000 * 2, dtype=np.float32)
    assert fingerprint.fingerprint(x) == []
