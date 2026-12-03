# HEARDY — note mobile

## Android (Android Studio)

1. Apri la cartella `android/`, lascia scaricare Gradle e le dipendenze.
2. Collega un telefono (o emulator con microfono host) e premi Run.
3. Concedi il microfono, tocca "Ascolta 10 s e riconosci".
4. Per riempire la libreria: copia WAV 16-bit sul telefono e usa il percorso
   di esempio in `MainActivity.addWavExample` (da collegare a un selettore file).
5. Test di parità: `./gradlew :app:testDebugUnitTest` (solo JVM, niente telefono).

## iOS (Xcode 15+)

1. Apri `ios/` come cartella (o crea un progetto e trascina `Heardy/*.swift`).
2. Target iOS 17+, aggiungi `NSMicrophoneUsageDescription` all'Info del target.
3. Esegui su iPhone vero (il simulatore non ha microfono reale).
4. La libreria è un JSON nei Documenti dell'app; via di crescita: SwiftData
   con lo stesso schema logico (brani + hash + t).

## Schermata di ascolto (nuova grafica)

Sfondo nero, cerchio bianco che vibra mentre ascolta (anelli d'eco +
arco di progresso), poi implosione nel titolo con score/confidenza e
sotto i link alla traccia: YouTube, Spotify, Apple Music, SoundCloud
(ricerca per `titolo + artista`, si aprono nel browser/app — la libreria
di impronte resta comunque solo sul dispositivo, niente rete per il match).

## Parità verificata a mano

Suono di test: seno 440 Hz, 1 s, 8000 Hz (generabile con qualsiasi DAW).
Atteso ovunque: picco banda 2 = bin 56, hash che iniziano per `056:`.
