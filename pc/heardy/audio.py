"""I/O audio: WAV 16-bit, mono, ricampionamento lineare a 8000 Hz.

Il ricampionatore è volutamente lineare (non polifase): deve dare gli stessi
campioni dell'implementazione Kotlin/Swift a meno di epsilon float, così gli
hash restano identici sulle tre piattaforme.
"""

import wave

import numpy as np

TARGET_SR = 8000


def read_wav(path: str) -> tuple[np.ndarray, int]:
    """Ritorna (campioni float32 mono in [-1, 1], sample rate nativo)."""
    with wave.open(path, "rb") as w:
        n_channels = w.getnchannels()
        sampwidth = w.getsampwidth()
        sr = w.getframerate()
        n = w.getnframes()
        raw = w.readframes(n)

    if sampwidth == 2:
        data = np.frombuffer(raw, dtype=np.int16).astype(np.float32) / 32768.0
    elif sampwidth == 1:
        data = (np.frombuffer(raw, dtype=np.uint8).astype(np.float32) - 128.0) / 128.0
    else:
        raise ValueError(f"Profondità non supportata: {sampwidth * 8} bit")

    if n_channels > 1:
        data = data.reshape(-1, n_channels).mean(axis=1).astype(np.float32)
    return data, sr


def write_wav(path: str, samples: np.ndarray, sr: int) -> None:
    """Scrive float32 mono come WAV 16-bit (per i test)."""
    pcm = np.clip(samples, -1.0, 1.0)
    pcm = (pcm * 32767.0).astype(np.int16)
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(sr)
        w.writeframes(pcm.tobytes())


def to_8000(samples: np.ndarray, sr: int) -> np.ndarray:
    """Mono float32 a 8000 Hz con interpolazione lineare (stessa su mobile)."""
    x = np.asarray(samples, dtype=np.float64)
    if sr == TARGET_SR:
        return x.astype(np.float32)
    duration = len(x) / sr
    n_out = int(round(duration * TARGET_SR))
    if n_out < 1:
        return np.zeros(0, dtype=np.float32)
    # Posizione in campioni sorgente per ogni campione destinazione.
    pos = np.arange(n_out, dtype=np.float64) * (sr / TARGET_SR)
    i0 = np.floor(pos).astype(np.int64)
    i0 = np.clip(i0, 0, len(x) - 2)
    frac = pos - i0
    out = x[i0] * (1.0 - frac) + x[i0 + 1] * frac
    return out.astype(np.float32)


def record(seconds: float, sr: int = TARGET_SR) -> np.ndarray:
    """Registra dal microfono. Richiede l'extra `mic` (sounddevice)."""
    try:
        import sounddevice as sd
    except ImportError as exc:
        raise RuntimeError(
            "Registrazione microfono non disponibile: "
            "pip install -e \".[mic]\""
        ) from exc
    data = sd.rec(int(seconds * sr), samplerate=sr, channels=1, dtype="float32")
    sd.wait()
    return np.asarray(data[:, 0], dtype=np.float32)
