# GambitTree — Offline Chess Repertoire Tree, SM-2 Drill & Novelty Notebook

**GambitTree** (`com.northfield.gambittree`) is a bespoke, offline-first Android chess opening repertoire studio built with native Kotlin, Jetpack Compose, Material 3, Room, and custom Compose `Canvas` graphics.

## Key Features
- **Split-Pane Board & Collapsible Variation Tree**: Interactive drag-and-tap vector chess board paired with a pinch-zoomable collapsible PGN move-tree graph (`VariationTreeCanvas`).
- **Pure-Kotlin Chess & PGN Engine**: Full legal-move validation, FEN parsing, nested RAV `( ... )` PGN import/export, NAG annotations (`!`, `?`, `!!`, `!?`), tactical arrow drawing, and deterministic 64-bit Zobrist transposition detection.
- **SM-2 Spaced-Repetition Line Trainer**: Drill due White or Black lines with auto-playing opponent moves, hints, streak tracking, and interval scheduling.
- **Android Share Target & Glance Widget**: Receive `.pgn` files or PGN text directly from any app via the Android Share Sheet, plus a Jetpack Glance Home Screen Widget for 1-tap daily drills.
- **Pro Features (Google Play Billing v8)**:
  - Unlimited repertoire books and full variation accuracy heatmap & transposition matrix
  - **Gemini 2.5 Flash** (`com.google.firebase:firebase-ai`) strategic pawn-break & sideline trap annotator (with deterministic offline positional heuristic fallback)
  - Branded PDF Opening Study Booklet & multi-chapter PGN/CSV ZIP export
  - Optional multi-device cloud backup via Google Credential Manager + Tenant-scoped Firebase Auth + Named Cloud Firestore

## Build From Source
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```

## Privacy
Core repertoire editing, PGN parsing, and SM-2 spaced-repetition drilling run 100% offline on-device with zero ads and zero mandatory sign-in. See [PRIVACY_POLICY.md](PRIVACY_POLICY.md).
