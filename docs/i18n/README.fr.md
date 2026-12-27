# GambitTree — Arbre de répertoire d'échecs hors ligne, entraînement SM-2 et carnet de nouveautés

**GambitTree** (`com.northfield.gambittree`) est un studio de répertoire d'ouvertures d'échecs hors ligne, conçu avec Kotlin natif, Jetpack Compose, Material 3, Room et des graphiques `Canvas` personnalisés de Compose.

## Fonctionnalités clés
- **Échiquier et arbre de variations repliable à double volet** : Échiquier vectoriel interactif relié à un graphique d'arbre PGN repliable avec zoom par pincement (`VariationTreeCanvas`).
- **Moteur d'échecs et PGN en Kotlin pur** : Validation complète des coups légaux, analyse FEN, import/export PGN avec variations imbriquées RAV `( ... )`, annotations NAG (`!`, `?`, `!!`, `!?`), dessin de flèches tactiques et détection déterministe des transpositions Zobrist sur 64 bits.
- **Entraîneur de lignes par répétition espacée SM-2** : Entraînez les lignes de blancs ou de noirs dues avec des réponses automatiques de l'adversaire, des indices, un suivi des séries et une planification d'intervalles.
- **Android Share Target et widget Glance** : Recevez des fichiers `.pgn` ou du texte PGN directement depuis n'importe quelle application via la feuille de partage Android, ainsi qu'un widget d'écran d'accueil Jetpack Glance pour des entraînements quotidiens en un toque.
- **Fonctionnalités Pro (Google Play Billing v8)** :
  - Livres de répertoire illimités et matrice complète de transposition et carte thermique de précision par variation.
  - **Gemini 2.5 Flash** (`com.google.firebase:firebase-ai`) annotateur stratégique de ruptures de pions et alertes de pièges (avec secours heuristique positionnel hors ligne déterministe).
  - Livret d'étude d'ouvertures en PDF personnalisé et exportation ZIP multipage PGN/CSV.
  - Sauvegarde cloud optionnelle multiplateforme via Google Credential Manager + Firebase Auth avec portée de locataire + Cloud Firestore nommé.

## Compiler à partir du code source
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```

## Confidentialité
L'édition des répertoires, l'analyse PGN et l'entraînement SM-2 s'exécutent 100 % hors ligne sur l'appareil, sans publicité ni connexion obligatoire. Consultez [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md).
