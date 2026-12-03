[🇬🇧 English](README.md) · [🇮🇹 Italiano](README.it.md) · [🇪🇸 Español](README.es.md) · [🇫🇷 Français](README.fr.md) · 🇩🇪 **Deutsch**

# HEARDY

![HEARDY-Demo: Zuhören und dann erkannt](docs/demo-heardy-de.gif)

Private Musikerkennung für PC, Android und iOS. Fingerabdrücke bleiben auf
deinem Gerät — keine Cloud, kein Konto, kein Tracking.

![HEARDY-Trefferbildschirm](docs/screenshot-heardy-de.png)

## Funktionsweise

1. Eigene Songs (WAV-Dateien) zur Gerätebibliothek hinzufügen.
2. 10 s über Mikrofon oder Datei zuhören lassen.
3. Antwort mit Titel, Künstler, Score und Konfidenz — oder ehrliches
   "kein Treffer". Schwache Treffer werden abgelehnt, nie erfunden.

## Die drei Versionen

- **PC** (`pc/`): echte Python-Engine + CLI (`heardy add/list/id/listen`),
  SQLite-Bibliothek, in CI getestet.
- **Android** (`android/`): Kotlin-App (Mikro → Fingerabdrücke → SQLite),
  gleicher Algorithmus, JVM-Unit-Tests.
- **iOS** (`ios/`): Swift-App (AVAudioEngine → Fingerabdrücke → lokales JSON),
  gleicher Algorithmus, Weg zu SwiftData.
- Gemeinsamer Vertrag: `docs/ALGORITHM.md`. Datenschutzversprechen:
  `docs/PRIVACY.md`. Mobile Hinweise: `docs/MOBILE.md`.
- Hör-Ansicht: schwarzer Hintergrund, vibrierender Kreis beim Zuhören,
  Implosion zum Titel, darunter Links zu YouTube, Spotify,
  Apple Music und mehr.

## Schnellstart am PC

    python -m venv .venv
    source .venv/bin/activate
    pip install -e "pc[dev]"
    cd pc && pytest
    heardy add song.wav --title "Midnight Sun" --artist "Neon Coast"
    heardy listen --seconds 10

## Ehrliche Grenzen

Erkennung ist in CI mit synthetischen Tönen bewiesen. Der echte Beweis
(Auto, Bar, Live-Cover, über 10.000 Songs) braucht echte Hardware mit echtem
Mikrofon, auf jeder Plattform. Bis dahin sind die Mobilversionen treue Hüllen.

## Monterey auf Mac Pro 2013 (Trashcan): TIPPS und WORKAROUNDS

Gedacht für diesen Mac: **Mac Pro 2013 (MacPro6,1, Trashcan) — 6-Kern-Xeon, 64 GB RAM, doppelte AMD FirePro D500 — mit macOS Monterey (12.x)**, dem letzten offiziellen macOS für dieses Gerät. Catalina wird weiterhin unterstützt: unten zusätzliche Hinweise für Monterey.

- **PC auf Monterey**: `python -m venv .venv && source .venv/bin/activate && pip install -e "pc[dev]"` mit Intel-Python von python.org; Tests laufen ohne Netz.
- **Android**: Mit Android Studio bauen (Version mit Monterey-Support — Java/JBR inklusive, kein JDK nötig).
- **WORKAROUND iOS**: `ios/` braucht Xcode (max. 14.2 auf Monterey): Für persönlichen Sideload OK, neueste APIs fehlen — sonst die `pc/`-Version nutzen.

## Lizenz

MIT — siehe `LICENSE`.

<p align="center">BoduareLabs ©</p>
