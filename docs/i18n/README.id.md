# GambitTree — Pohon Repertoar Catur Offline, Latihan SM-2 & Catatan Kebaruan

**GambitTree** (`com.northfield.gambittree`) adalah studio pembukaan catur Android offline-first yang dirancang khusus dengan Kotlin asli, Jetpack Compose, Material 3, Room, dan grafik `Canvas` Compose kustom.

## Fitur Utama
- **Papan Layar Terpisah & Pohon Variasi Terlipat**: Papan catur vektor seret-dan-ketuk interaktif yang dipasangkan dengan grafik pohon langkah PGN yang dapat dicubit dan dilipat (`VariationTreeCanvas`).
- **Mesin Catur & PGN Kotlin Murni**: Validasi langkah sah penuh, penguraian FEN, impor/ekspor PGN RAV bersarang `( ... )`, anotasi NAG (`!`, `?`, `!!`, `!?`), penggambaran panah taktis, dan deteksi transposisi Zobrist 64-bit deterministik.
- **Pelatih Baris Pengulangan Berjarak SM-2**: Latih baris Putih atau Hitam yang tertunda dengan pemutaran otomatis langkah lawan, petunjuk, pelacakan rentetan, dan penjadwalan interval.
- **Target Berbagi Android & Widget Glance**: Terima file `.pgn` atau teks PGN langsung dari aplikasi mana pun melalui Android Share Sheet, ditambah Widget Layar Utama Jetpack Glance untuk latihan harian 1 ketukan.
- **Fitur Pro (Google Play Billing v8)**:
  - Buku repertoar tak terbatas dan matriks transposisi serta peta panas keakuratan variasi penuh
  - Anotator perangkap & dobrak pion strategis **Gemini 2.5 Flash** (`com.google.firebase:firebase-ai`) (dengan cadangan heuristik posisional offline deterministik)
  - Buku Studi Pembukaan PDF bermerek & ekspor ZIP arsip PGN/CSV multi-bab
  - Cadangan awan multi-perangkat opsional via Google Credential Manager + Firebase Auth berlingkup Penyewa + Cloud Firestore Bernama.

## Bangun Dari Sumber
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```

## Privasi
Pengeditan repertoar inti, penguraian PGN, dan latihan pengulangan berjarak SM-2 berjalan 100% offline di perangkat dengan nol iklan dan nol masuk wajib. Lihat [PRIVACY_POLICY.id.md](PRIVACY_POLICY.id.md).
