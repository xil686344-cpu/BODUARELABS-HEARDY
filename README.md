🇬🇧 **English** · [🇮🇹 Italiano](README.it.md) · [🇪🇸 Español](README.es.md) · [🇫🇷 Français](README.fr.md) · [🇩🇪 Deutsch](README.de.md)

# PRIVATE-SHAZAM

![PRIVATE-SHAZAM demo: listening then matched](docs/demo-shazam-en.gif)

Private music recognition for PC, Android and iOS. Fingerprints stay on
your device — no cloud, no account, no tracking.

![PRIVATE-SHAZAM match screen](docs/screenshot-shazam-en.png)

## How it works

1. Add your songs (WAV files) to the on-device library.
2. Let it listen for 10 s from microphone or file.
3. It answers with title, artist, score and confidence — or an honest
   "no match". Weak matches are rejected, never invented.

## The three builds

- **PC** (`pc/`): real Python engine + CLI (`privazam add/list/id/listen`),
  SQLite library, tested in CI.
- **Android** (`android/`): Kotlin app (mic → fingerprints → Room-less
  SQLite), same algorithm, JVM unit tests.
- **iOS** (`ios/`): Swift app (AVAudioEngine → fingerprints → local JSON),
  same algorithm, upgrade path to SwiftData.
- Contract all three implement: `docs/ALGORITHM.md`. Privacy promise:
  `docs/PRIVACY.md`. Mobile notes: `docs/MOBILE.md`.

## PC quickstart

    python -m venv .venv
    source .venv/bin/activate
    pip install -e "pc[dev]"
    cd pc && pytest
    privazam add song.wav --title "Midnight Sun" --artist "Neon Coast"
    privazam listen --seconds 10

## Honest limits

Recognition is proven on synthetic tones in CI. Real-world proof (car, bar,
live covers, 10k+ songs) must happen on real hardware with a real microphone,
on every platform. Until then the mobile builds are faithful shells.

## License

MIT — see `LICENSE`.

<p align="center">BoduareLabs ©</p>
