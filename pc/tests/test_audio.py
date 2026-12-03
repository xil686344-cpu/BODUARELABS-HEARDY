"""WAV e ricampionamento: il 440 Hz sopravvive al passaggio dai 44100 Hz."""

import numpy as np

from privazam import audio


def test_wav_roundtrip_and_resample(tmp_path):
    sr = 44100
    t = np.arange(sr) / sr
    x = (0.5 * np.sin(2 * np.pi * 440 * t)).astype(np.float32)
    p = tmp_path / "a.wav"
    audio.write_wav(str(p), x, sr)
    back, sr2 = audio.read_wav(str(p))
    assert sr2 == sr
    y = audio.to_8000(back, sr2)
    assert len(y) == 8000
    # Picco spettrale ancora a 440 Hz (+-1 bin).
    spec = np.abs(np.fft.rfft(y * np.hanning(len(y))))
    peak = int(np.argmax(spec[1:])) + 1
    assert abs(peak * 8000 / len(y) - 440) < 16
