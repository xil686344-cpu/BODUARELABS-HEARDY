# PRIVATE-SHAZAM — algoritmo in una pagina (contratto a 3 vie)

Python (`pc/`), Kotlin (`android/`) e Swift (`ios/`) implementano
**esattamente** questi parametri. Stessi campioni in ingresso →
stessi hash in uscita (a meno di epsilon float, innocuo per l'argmax).

## Catena

1. Mono float in [-1, 1] a **8000 Hz** (ricampionatore lineare, identico ovunque).
2. Frame **1024** campioni, hop **512**, finestra di Hann `0.5 - 0.5*cos(2πn/1023)`.
3. Magnitudine FFT sui bin **0..512**.
4. Picco per banda: argmax; pareggio → bin più basso; banda valida solo se
   picco ≥ **10%** del massimo di frame (bin 6..511, sopra la continua).
5. Coppie: ancora = picco **banda 2**, bersaglio = picco **banda 4**,
   `dt` in **2..8** frame. Hash `"aaa:bbb:dd"` + tempo ancora in frame.

## Bande (Hz → bin, inclusivi)

| Banda | Hz | Bin |
|---|---|---|
| 0 | 40–160 | 6–20 |
| 1 | 160–400 | 21–51 |
| 2 (ancora) | 400–800 | 52–102 |
| 3 | 800–1600 | 103–204 |
| 4 (bersaglio) | 1600–2800 | 205–358 |
| 5 | 2800–4000 | 359–511 |

Bin = Hz / 7.8125, estremi arrotondati verso l'interno, Nyquist incluso.

## Match (identico ovunque)

Istogramma `offset = t_db − t_query` per brano. Vince un brano se un singolo
offset accumula **≥ 8 voti**. Confidenza = voti / coppie query.

## Vettori di parità (senza eseguire nulla)

- Seno 440 Hz @8000 Hz, 1 s → picco banda 2 sempre **bin 56** (440/7.8125=56.3).
- Silenzio → zero hash, su tutte le piattaforme.
- Stesso WAV → stesse liste `(hash, t)` su Python, Kotlin e Swift.

## Cosa NON è

Niente rete, niente cloud, niente "impronta del dispositivo". La libreria
vive in SQLite (PC/Android) o JSON locale (iOS, via di crescita SwiftData).
