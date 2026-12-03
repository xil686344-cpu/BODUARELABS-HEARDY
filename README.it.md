[🇬🇧 English](README.md) · 🇮🇹 **Italiano** · [🇪🇸 Español](README.es.md) · [🇫🇷 Français](README.fr.md) · [🇩🇪 Deutsch](README.de.md)

# HEARDY

![Demo di HEARDY: ascolto e poi riconosciuto](docs/demo-heardy-it.gif)

Riconoscimento musicale privato per PC, Android e iOS. Le impronte restano
sul tuo dispositivo — niente cloud, niente account, niente tracciamento.

![Schermata di riconoscimento di HEARDY](docs/screenshot-heardy-it.png)

## Come funziona

1. Aggiungi i tuoi brani (file WAV) alla libreria sul dispositivo.
2. Fallo ascoltare 10 s da microfono o file.
3. Risponde con titolo, artista, score e confidenza — oppure con un onesto
   "nessuna corrispondenza". I match deboli sono rifiutati, mai inventati.

## Le tre versioni

- **PC** (`pc/`): motore Python reale + CLI (`heardy add/list/id/listen`),
  libreria SQLite, testato in CI.
- **Android** (`android/`): app Kotlin (microfono → impronte → SQLite),
  stesso algoritmo, unit test JVM.
- **iOS** (`ios/`): app Swift (AVAudioEngine → impronte → JSON locale),
  stesso algoritmo, percorso verso SwiftData.
- Contratto comune: `docs/ALGORITHM.md`. Promessa privacy: `docs/PRIVACY.md`.
  Note mobile: `docs/MOBILE.md`.
- Grafica di ascolto: sfondo nero, cerchio che vibra mentre ascolta,
  implosione nel titolo, poi sotto la traccia i link a YouTube, Spotify,
  Apple Music e altre piattaforme.

## Avvio rapido PC

    python -m venv .venv
    source .venv/bin/activate
    pip install -e "pc[dev]"
    cd pc && pytest
    heardy add brano.wav --title "Midnight Sun" --artist "Neon Coast"
    heardy listen --seconds 10

## Limiti onesti

Il riconoscimento è provato su toni sintetici in CI. La prova nel mondo reale
(auto, bar, cover dal vivo, 10k+ brani) va fatta su hardware vero con microfono
vero, su ogni piattaforma. Fino ad allora le versioni mobile sono shell fedeli.

## Licenza

MIT — vedi `LICENSE`.

<p align="center">BoduareLabs ©</p>
