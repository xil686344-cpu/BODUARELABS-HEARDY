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

## Lizenz

MIT — siehe `LICENSE`.

<p align="center">BoduareLabs ©</p>
