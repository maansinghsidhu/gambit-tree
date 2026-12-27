# GambitTree (`gambit-tree`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #51 of 150 (Wave 2 · Position #21/30)
- **Package ID:** `com.northfield.gambittree`
- **Google Play Title (`<= 30` chars):** `GambitTree: Chess Repertoire`
- **Cluster & Pillar:** `C1` — STEM, Licensing Exams, Chess, Aviation & Deep-Skill Mastery Studios (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **95/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `gambit-tree-bpjcv`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `gambit-tree`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline PGN repertoire tree, SM-2 drill & novelty notebook
- **Competitor Gap Verified:** Leading chess repertoire apps trap players in steep recurring subscriptions just to store more than a shallow depth of lines, fail offline without server validation, and make annotating personal novelties inside imported PGN trees cumbersome.
- **Primary ASO Keyword:** `chess opening repertoire pgn`
- **Secondary ASO Keywords:** `spaced repetition chess lines`, `offline pgn move tree`, `chess novelty trainer`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Split-Pane Board & Collapsible Variation Tree**
- **Design Archetype:** Tournament Walnut & Slate
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F4F1EA` · Dark Surface: `#141619`
  - Primary Accent: `#B58863` · Secondary Accent: `#3D7A5A`
- **Typography Pairing:** Newsreader + JetBrains Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Drag-and-tap vector chess board with color-coded variation arrows and pinch-zoomable collapsible PGN move-tree graph
- **Native Android Superpower:** Android Share Target accepting .pgn files and PGN text straight into repertoire branches
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Pure Kotlin bitboard/FEN legal-move validator, streaming PGN parser/serializer supporting nested RAV variations and NAG glyphs, Zobrist-hashed transposition detector, and SM-2 spaced-repetition scheduler for drilling repertoire branches from either White or Black perspective.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline PGN repertoire builder & legal-move tree editor with zero login wall and zero ads
- Full SM-2 spaced-repetition line trainer for one complete White & one Black repertoire with unlimited move depth
- Interactive board with tactical arrow annotations, FEN copy, and transposition alerts
- Standard PGN file & text export/share of annotated lines

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`gambittree_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`gambittree_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`gambittree_pro_lifetime`): `$59.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) strategic pawn-structure & sideline novelty explainer per FEN node
- Multi-device repertoire & spaced-repetition schedule backup via Firebase Auth + Cloud Firestore
- Branded PDF opening repertoire study booklet & clean multi-chapter PGN batch ZIP export
- Unlimited repertoire books, accuracy-by-variation heatmap & transposition comparison matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  gemini-2.5-flash structured-JSON Opening Plan & Novelty Annotator that takes a FEN position + PGN branch and generates concise middlegame pawn-break plans, tactical motifs, and sideline trap warnings.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/repertoires`, `users/{uid}/pgn_nodes`, `users/{uid}/srs_review_stats`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-import-pgn-and-navigate-tree.yaml`
- `.maestro/02-complete-spaced-repetition-line-drill.yaml`
- `.maestro/03-add-novelty-note-and-export-pgn.yaml`
