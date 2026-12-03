[🇬🇧 English](README.md) · [🇮🇹 Italiano](README.it.md) · [🇪🇸 Español](README.es.md) · 🇫🇷 **Français** · [🇩🇪 Deutsch](README.de.md)

# HEARDY

![Démo de HEARDY : écoute puis reconnu](docs/demo-heardy-fr.gif)

Reconnaissance musicale privée pour PC, Android et iOS. Les empreintes restent
sur ton appareil — pas de cloud, pas de compte, pas de pistage.

![Écran de correspondance HEARDY](docs/screenshot-heardy-fr.png)

## Fonctionnement

1. Ajoute tes morceaux (fichiers WAV) à la bibliothèque locale.
2. Fais écouter 10 s depuis le micro ou un fichier.
3. Réponse avec titre, artiste, score et confiance — ou un honnête
   "aucune correspondance". Les correspondances faibles sont rejetées,
   jamais inventées.

## Les trois versions

- **PC** (`pc/`) : vrai moteur Python + CLI (`heardy add/list/id/listen`),
  bibliothèque SQLite, testé en CI.
- **Android** (`android/`) : app Kotlin (micro → empreintes → SQLite),
  même algorithme, tests unitaires JVM.
- **iOS** (`ios/`) : app Swift (AVAudioEngine → empreintes → JSON local),
  même algorithme, chemin vers SwiftData.
- Contrat commun : `docs/ALGORITHM.md`. Promesse de confidentialité :
  `docs/PRIVACY.md`. Notes mobiles : `docs/MOBILE.md`.
- Écran d'écoute : fond noir, cercle qui vibre pendant l'écoute,
  implosion vers le titre, puis liens YouTube, Spotify, Apple Music
  et plus sous la piste.

## Démarrage rapide sur PC

    python -m venv .venv
    source .venv/bin/activate
    pip install -e "pc[dev]"
    cd pc && pytest
    heardy add morceau.wav --title "Midnight Sun" --artist "Neon Coast"
    heardy listen --seconds 10

## Limites honnêtes

La reconnaissance est prouvée sur tons synthétiques en CI. La preuve réelle
(voiture, bar, reprises live, plus de 10 000 morceaux) doit se faire sur
matériel réel avec un vrai micro, sur chaque plateforme. D'ici là, les
versions mobiles sont des coquilles fidèles.

## Monterey sur Mac Pro 2013 (Trashcan) : TIPS et SOLUTIONS

Pensé pour ce Mac : **Mac Pro 2013 (MacPro6,1, Trashcan) — Xeon 6 cœurs, 64 Go de RAM, double AMD FirePro D500 — sous macOS Monterey (12.x)**, le dernier macOS officiel pour cette machine. Catalina reste pris en charge : ci-dessous des notes pour Monterey.

- **PC sur Monterey** : `python -m venv .venv && source .venv/bin/activate && pip install -e "pc[dev]"` avec Python Intel de python.org ; les tests tournent sans réseau.
- **Android** : compile avec Android Studio (version supportant encore Monterey — Java/JBR inclus, rien à installer).
- **WORKAROUND iOS** : `ios/` exige Xcode (max 14.2 sur Monterey) : OK pour sideload perso, les toutes dernières API manquent — sinon utilise la version `pc/`.

## Licence

MIT — voir `LICENSE`.

<p align="center">BoduareLabs ©</p>
