# GambitTree — Offline Schach-Repertoire-Baum, SM-2-Training & Neuerungs-Notizbuch

**GambitTree** (`com.northfield.gambittree`) ist ein maßgeschneidertes, offline-erstes Android-Schacheröffnungsrepertoire-Studio, entwickelt mit nativem Kotlin, Jetpack Compose, Material 3, Room und benutzerdefinierten Compose-`Canvas`-Grafiken.

## Hauptfunktionen
- **Geteiltes Brett & ausklappbarer Variationsbaum**: Interaktives Vektor-Schachbrett per Drag & Tap paired mit einem pinch-zoombaren, ausklappbaren PGN-Zugbaum-Graph (`VariationTreeCanvas`).
- **Reine Kotlin-Schach- & PGN-Engine**: Vollständige Regelsuche, FEN-Parsing, verschachtelter RAV `( ... )` PGN-Import/-Export, NAG-Anmerkungen (`!`, `?`, `!!`, `!?`), taktisches Zeichnen von Pfeilen und deterministische 64-Bit-Zobrist-Transpositionserkennung.
- **SM-2-Intervall-Linientrainer**: Trainiere fällige Weiß- oder Schwarz-Linien mit automatisch ziehendem Gegner, Hinweisen, Serienverfolgung und Intervallplanung.
- **Android Share Target & Glance Widget**: Empfange `.pgn`-Dateien oder PGN-Text direkt aus jeder App über das Android-Share-Sheet sowie ein Jetpack Glance Startbildschirm-Widget für 1-Tipp-Tagestrainings.
- **Pro-Funktionen (Google Play Billing v8)**:
  - Unbegrenzte Repertoire-Bücher und vollständige Variationsgenauigkeits-Heatmap & Transpositionsmatrix.
  - **Gemini 2.5 Flash** (`com.google.firebase:firebase-ai`) strategischer Bauernbruch- & Nebenfallen-Kommentator (mit deterministischem Offline-Positionshalbierungs-Fallback).
  - Gebrandetes PDF-Eröffnungsstudienheft & mehrkapiteliger PGN/CSV-ZIP-Export.
  - Optionales Cloud-Backup über Google Credential Manager + Tenant-gescopes Firebase Auth + benanntes Cloud Firestore.

## Aus dem Quellcode bauen
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```

## Datenschutz
Die Kern-Repertoire-Bearbeitung, das PGN-Parsing und das SM-2-Intervalltraining laufen zu 100 % offline auf dem Gerät ohne Werbung und ohne erzwungene Anmeldung. Siehe [PRIVACY_POLICY.de.md](PRIVACY_POLICY.de.md).
