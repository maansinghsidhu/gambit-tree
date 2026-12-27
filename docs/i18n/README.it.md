# Documentazione — GambitTree (Italiano)

**GambitTree** (`com.northfield.gambittree`) è uno studio di repertorio di aperture scacchistiche offline e di alta qualità, progettato in Kotlin nativo, Jetpack Compose, Material 3, Room e grafica personalizzata `Canvas`.

## Caratteristiche Principali
- **Scacchiera a schermo diviso e albero di variazioni comprimibile**: scacchiera vettoriale interattiva con trascinamento e tocco, abbinata a un grafico ad albero PGN comprimibile con zoom a pinza (`VariationTreeCanvas`).
- **Motore di scacchi e PGN in puro Kotlin**: convalida completa delle mosse legali, analisi FEN, importazione/esportazione PGN RAV nidificata `( ... )`, annotazioni NAG (`!`, `?`, `!!`, `!?`), disegno di frecce tattiche e rilevamento deterministico delle trasposizioni Zobrist a 64 bit.
- **Allenatore di linee a ripetizione spaziata SM-2**: allena linee del Bianco o del Nero in scadenza con risposte automatiche dell'avversario, suggerimenti, monitoraggio delle serie e pianificazione degli intervalli.
- **Condivisione Android e widget Glance**: ricevi file `.pgn` o testo PGN direttamente da qualsiasi app tramite la scheda di condivisione Android, oltre a un widget Glance per la schermata iniziale per ripetizioni rapide in 1 tocco.
- **Funzionalità Pro (Google Play Billing v8)**:
  - Libri di repertorio illimitati e mappa termica completa della precisione delle variazioni con matrice di trasposizione.
  - **Gemini 2.5 Flash** (`com.google.firebase:firebase-ai`) per la generazione di piani di rottura dei pedoni e avvisi su trappole (con fallback euristico posizionale offline deterministico).
  - Libretto di studio di apertura PDF brandizzato ed esportazione ZIP PGN/CSV multi-capitolo.
  - Backup cloud multidispositivo opzionale tramite Google Credential Manager + Firebase Auth con isolamento tenant + Cloud Firestore denominato.

## Compilazione dal codice sorgente
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```

## Privacy
La modifica principale del repertorio, l'analisi PGN e la ripetizione spaziata SM-2 funzionano al 100% offline sul dispositivo con zero annunci e zero accesso obbligatorio. Vedi [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md).
