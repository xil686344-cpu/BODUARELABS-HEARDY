"""Brani sintetici deterministici: accordi diversi = brani diversi."""

import numpy as np

from privazam import audio

SR = 8000


def tone(freq: float, seconds: float, amp: float = 0.4) -> np.ndarray:
    t = np.arange(int(seconds * SR)) / SR
    return (amp * np.sin(2.0 * np.pi * freq * t)).astype(np.float32)


def song_a(seconds: float = 6.0) -> np.ndarray:
    """Brano A: giro 220 + 277 + 330 Hz con melodia 440/523/587."""
    t = np.arange(int(seconds * SR)) / SR
    base = (0.25 * np.sin(2 * np.pi * 220 * t)
            + 0.20 * np.sin(2 * np.pi * 277 * t)
            + 0.20 * np.sin(2 * np.pi * 330 * t))
    mel = np.zeros_like(t)
    for i, f in enumerate([440.0, 523.0, 587.0, 659.0]):
        a, b = int(i * len(t) / 4), int((i + 1) * len(t) / 4)
        mel[a:b] = 0.30 * np.sin(2 * np.pi * f * t[a:b])
    return (base + mel).astype(np.float32)


def song_b(seconds: float = 6.0) -> np.ndarray:
    """Brano B: giro 196 + 246 + 294 Hz con melodia 392/466/523."""
    t = np.arange(int(seconds * SR)) / SR
    base = (0.25 * np.sin(2 * np.pi * 196 * t)
            + 0.20 * np.sin(2 * np.pi * 246 * t)
            + 0.20 * np.sin(2 * np.pi * 294 * t))
    mel = np.zeros_like(t)
    for i, f in enumerate([392.0, 466.0, 523.0, 587.0]):
        a, b = int(i * len(t) / 4), int((i + 1) * len(t) / 4)
        mel[a:b] = 0.30 * np.sin(2 * np.pi * f * t[a:b])
    return (base + mel).astype(np.float32)


def excerpt_with_noise(x: np.ndarray, start_s: float, seconds: float,
                       seed: int = 7) -> np.ndarray:
    rng = np.random.default_rng(seed)
    a = int(start_s * SR)
    clip = x[a:a + int(seconds * SR)].copy()
    clip += (0.03 * rng.standard_normal(clip.shape)).astype(np.float32)
    return clip
