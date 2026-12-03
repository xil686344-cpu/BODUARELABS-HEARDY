[🇬🇧 English](README.md) · [🇮🇹 Italiano](README.it.md) · 🇪🇸 **Español** · [🇫🇷 Français](README.fr.md) · [🇩🇪 Deutsch](README.de.md)

# HEARDY

![Demostración de HEARDY: escucha y luego reconocido](docs/demo-heardy-es.gif)

Reconocimiento musical privado para PC, Android e iOS. Las huellas se quedan
en tu dispositivo — sin nube, sin cuenta, sin rastreo.

![Pantalla de coincidencia de HEARDY](docs/screenshot-heardy-es.png)

## Cómo funciona

1. Añade tus canciones (archivos WAV) a la biblioteca del dispositivo.
2. Déjalo escuchar 10 s desde el micrófono o un archivo.
3. Responde con título, artista, puntuación y confianza — o con un honesto
   "sin coincidencia". Las coincidencias débiles se rechazan, jamás se inventan.

## Las tres versiones

- **PC** (`pc/`): motor Python real + CLI (`heardy add/list/id/listen`),
  biblioteca SQLite, probado en CI.
- **Android** (`android/`): app Kotlin (micrófono → huellas → SQLite),
  mismo algoritmo, pruebas unitarias JVM.
- **iOS** (`ios/`): app Swift (AVAudioEngine → huellas → JSON local),
  mismo algoritmo, ruta hacia SwiftData.
- Contrato común: `docs/ALGORITHM.md`. Promesa de privacidad: `docs/PRIVACY.md`.
  Notas móviles: `docs/MOBILE.md`.
- Interfaz de escucha: fondo negro, círculo que vibra mientras escucha,
  implosión hacia el título y debajo enlaces a YouTube, Spotify,
  Apple Music y más.

## Inicio rápido en PC

    python -m venv .venv
    source .venv/bin/activate
    pip install -e "pc[dev]"
    cd pc && pytest
    heardy add tema.wav --title "Midnight Sun" --artist "Neon Coast"
    heardy listen --seconds 10

## Límites honestos

El reconocimiento está probado con tonos sintéticos en CI. La prueba real
(coche, bar, versiones en vivo, más de 10.000 canciones) debe hacerse en
hardware real con micrófono real, en cada plataforma. Hasta entonces, las
versiones móviles son carcasas fieles.

## Monterey en Mac Pro 2013 (Trashcan): TIPS y SOLUCIONES

Pensado para este Mac: **Mac Pro 2013 (MacPro6,1, Trashcan) — Xeon de 6 núcleos, 64 GB de RAM, doble AMD FirePro D500 — con macOS Monterey (12.x)**, el último macOS oficial para esta máquina. Catalina sigue siendo compatible: abajo hay notas adicionales para Monterey.

- **PC en Monterey**: `python -m venv .venv && source .venv/bin/activate && pip install -e "pc[dev]"` con Python Intel de python.org; los tests corren sin red.
- **Android**: compila con Android Studio (versión que aún soporte Monterey — ya trae Java/JBR, nada que instalar).
- **WORKAROUND iOS**: `ios/` necesita Xcode (máx. 14.2 en Monterey): vale para sideload personal, faltan las API más nuevas — si no, usa la versión `pc/`.

## Licencia

MIT — ver `LICENSE`.

<p align="center">BoduareLabs ©</p>
