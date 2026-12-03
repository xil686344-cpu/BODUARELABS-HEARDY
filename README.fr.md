[🇬🇧 English](README.md) · [🇮🇹 Italiano](README.it.md) · [🇪🇸 Español](README.es.md) · 🇫🇷 **Français** · [🇩🇪 Deutsch](README.de.md)

# PRIVATE-SHAZAM

![Démo de PRIVATE-SHAZAM : écoute puis reconnu](docs/demo-shazam-fr.gif)

Reconnaissance musicale privée pour PC, Android et iOS. Les empreintes restent
sur ton appareil — pas de cloud, pas de compte, pas de pistage.

![Écran de correspondance PRIVATE-SHAZAM](docs/screenshot-shazam-fr.png)

## Fonctionnement

1. Ajoute tes morceaux (fichiers WAV) à la bibliothèque locale.
2. Fais écouter 10 s depuis le micro ou un fichier.
3. Réponse avec titre, artiste, score et confiance — ou un honnête
   "aucune correspondance". Les correspondances faibles sont rejetées,
   jamais inventées.

## Les trois versions

- **PC** (`pc/`) : vrai moteur Python + CLI (`privazam add/list/id/listen`),
  bibliothèque SQLite, testé en CI.
- **Android** (`android/`) : app Kotlin (micro → empreintes → SQLite),
  même algorithme, tests unitaires JVM.
- **iOS** (`ios/`) : app Swift (AVAudioEngine → empreintes → JSON local),
  même algorithme, chemin vers SwiftData.
- Contrat commun : `docs/ALGORITHM.md`. Promesse de confidentialité :
  `docs/PRIVACY.md`. Notes mobiles : `docs/MOBILE.md`.

## Démarrage rapide sur PC

    python -m venv .venv
    source .venv/bin/activate
    pip install -e "pc[dev]"
    cd pc && pytest
    privazam add morceau.wav --title "Midnight Sun" --artist "Neon Coast"
    privazam listen --seconds 10

## Limites honnêtes

La reconnaissance est prouvée sur tons synthétiques en CI. La preuve réelle
(voiture, bar, reprises live, plus de 10 000 morceaux) doit se faire sur
matériel réel avec un vrai micro, sur chaque plateforme. D'ici là, les
versions mobiles sont des coquilles fidèles.

## Licence

MIT — voir `LICENSE`.

<p align="center">BoduareLabs ©</p>
