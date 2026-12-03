# PRIVATE-SHAZAM — promessa di privacy

1. **Tutto on-device.** Impronte, libreria e registrazioni non lasciano mai
   il dispositivo. Il codice non contiene chiamate di rete nel percorso audio.
2. **Microfono con consenso.** Android chiede `RECORD_AUDIO` a runtime, iOS usa
   la sua richiesta di sistema, il PC registra solo col comando `listen`.
3. **Niente account, niente tracking.** Nessun SDK analytics, nessun crash
   reporter di rete, nessun identificatore inviato altrove.
4. **Libreria tua.** I brani li aggiungi tu dai tuoi file. Cancellare un brano
   cancella anche i suoi hash (`ON DELETE CASCADE` / rimozione JSON).

## Verifica in 1 minuto

- PC: `git grep -ri "http\|urlopen\|requests\|socket" pc/privazam/` → zero nel
  percorso audio (solo i test usano `tmp_path` locale).
- Android: `grep -ri "INTERNET" android/` → nessun permesso rete nel manifest.
- iOS: nessuna `URLSession` in `ios/`.

## Checklist prima di distribuire

- Licenze dei brani di esempio (i test usano toni sintetici: ok).
- Permessi microfono dichiarati e motivati negli store listing.
- Build release senza log verbosi con dati audio.
