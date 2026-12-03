🇬🇧 **English** · [🇮🇹 Italiano](README.it.md) · [🇪🇸 Español](README.es.md) · [🇫🇷 Français](README.fr.md) · [🇩🇪 Deutsch](README.de.md)

# HEARDY

![HEARDY demo: listening then matched](docs/demo-heardy-en.gif)

Private music recognition for PC, Android and iOS. Fingerprints stay on
your device — no cloud, no account, no tracking.

![HEARDY match screen](docs/screenshot-heardy-en.png)

## How it works

1. Add your songs (WAV files) to the on-device library.
2. Let it listen for 10 s from microphone or file.
3. It answers with title, artist, score and confidence — or an honest
   "no match". Weak matches are rejected, never invented.

## The three builds

- **PC** (`pc/`): real Python engine + CLI (`heardy add/list/id/listen`),
  SQLite library, tested in CI.
- **Android** (`android/`): Kotlin app (mic → fingerprints → Room-less
  SQLite), same algorithm, JVM unit tests.
- **iOS** (`ios/`): Swift app (AVAudioEngine → fingerprints → local JSON),
  same algorithm, upgrade path to SwiftData.
- Contract all three implement: `docs/ALGORITHM.md`. Privacy promise:
  `docs/PRIVACY.md`. Mobile notes: `docs/MOBILE.md`.
- Listening UI: black screen, vibrating circle while it listens, implosion
  into the title, then links to YouTube, Spotify, Apple Music and more
  below the track.

## PC quickstart

    python -m venv .venv
    source .venv/bin/activate
    pip install -e "pc[dev]"
    cd pc && pytest
    heardy add song.wav --title "Midnight Sun" --artist "Neon Coast"
    heardy listen --seconds 10

## Honest limits

Recognition is proven on synthetic tones in CI. Real-world proof (car, bar,
live covers, 10k+ songs) must happen on real hardware with a real microphone,
on every platform. Until then the mobile builds are faithful shells.

## Monterey on Mac Pro 2013 (Trashcan): TIPS and WORKAROUNDS

Written for this Mac: **Mac Pro 2013 (MacPro6,1, Trashcan) — 6-core Xeon, 64 GB RAM, dual AMD FirePro D500 — running macOS Monterey (12.x)**, the last official macOS for this machine. Catalina is still supported: below are extra notes for Monterey.

- **PC on Monterey**: `python -m venv .venv && source .venv/bin/activate && pip install -e "pc[dev]"` with python.org Intel Python; tests run with no network.
- **Android**: build with Android Studio (a version that still supports Monterey — it bundles Java/JBR, no JDK to install).
- **WORKAROUND iOS**: `ios/` needs Xcode (max 14.2 on Monterey): fine for personal sideload, newest APIs missing — otherwise use the `pc/` version.

## License

MIT — see `LICENSE`.

<p align="center">BoduareLabs ©</p>
