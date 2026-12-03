# PRIVATE-SHAZAM — consegne per la prossima IA

Shazam privato: riconoscimento musicale tutto sul dispositivo, su PC,
Android e iOS. Mai rete nel percorso audio.

## Requisiti principali

- L'utente aggiunge i suoi brani (WAV) a una libreria locale.
- L'utente fa ascoltare 10 s dal microfono (o da file) e ottiene titolo,
  artista, score e confidenza — oppure "nessuna corrispondenza", mai inventata.
- Stesso algoritmo sulle 3 piattaforme (docs/ALGORITHM.md è il contratto).
- Soglia onesta: quorum 8 coppie sullo stesso offset, niente match deboli.
- Prima piattaforma motore: PC Python (testato in CI). Mobile: shell reali
  da provare su hardware vero con microfono vero.

## Priorità di implementazione

1. PC: engine + CLI + test (fatto, CI verde richiesta).
2. Parità mobile: vettore 440 Hz → bin 56 su JVM (test) e Xcode (playground).
3. Android: selettore file per aggiungere WAV, lista brani, gestione errori mic.
4. iOS: passaggio a SwiftData, mesmoschermo lista + revisione errori.
5. Rumore reale: provare in auto, bar, con cover dal vivo; alzare il quorum
   o le bande se i falsi positivi salgono.
6. Librerie grandi: indicizzare per prefisso hash, misurare tempi oltre 10k brani.

Non dichiarare il riconoscitore "funzionante" finché non è provato con
microfono vero in ambiente rumoroso, su ogni piattaforma.
