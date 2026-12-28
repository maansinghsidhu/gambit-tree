# GambitTree — Çevrimdışı Satranç Repertuar Ağacı, SM-2 Çalışması & Yenilik Not Defteri

**GambitTree** (`com.northfield.gambittree`), yerel Kotlin, Jetpack Compose, Material 3, Room ve özel Compose `Canvas` grafikleriyle oluşturulmuş özel, çevrimdışı öncelikli bir Android satranç açılış repertuar stüdyosudur.

## Temel Özellikler
- **Bölünmüş Bölmeli Tahta & Daraltılabilir Varyasyon Ağacı**: Yakınlaştırılabilir daraltılabilir PGN hamle ağacı grafiği (`VariationTreeCanvas`) ile eşleştirilmiş interaktif sürükle-ve-bırak vektör satranç tahtası.
- **Saf Kotlin Satranç & PGN Motoru**: Tam yasal hamle doğrulaması, FEN ayrıştırma, iç içe RAV `( ... )` PGN içe/dışa aktarma, NAG ek açıklamaları (`!`, `?`, `!!`, `!?`), taktiksel ok çizimi ve deterministik 64 bit Zobrist transpozisyon tespiti.
- **SM-2 Aralıklandırılmış Tekrar Hat Çalıştırıcısı**: Otomatik oynatılan rakip hamleleri, ipuçları, seri takibi ve aralık planlaması ile vadesi gelen Beyaz veya Siyah hatları çalışın.
- **Android Paylaş Hedefi & Glance Widget**: Android Paylaş Ekranı aracılığıyla herhangi bir uygulamadan doğrudan `.pgn` dosyaları veya PGN metni alın, ayrıca 1 dokunuşla günlük çalışmalar için bir Jetpack Glance Ana Ekran Widget'ı.
- **Pro Özellikler (Google Play Billing v8)**:
  - Sınırsız repertuar kitapları ve tam varyasyon doğruluk ısı haritası ve transpozisyon matrisi
  - **Gemini 2.5 Flash** (`com.google.firebase:firebase-ai`) stratejik piyon sürüşü & yan hat tuzak açıklayıcısı (deterministik çevrimdışı pozisyonel sezgisel yedekleme ile)
  - Markalı PDF Açılış Çalışma Kitapçığı & çok bölümlü PGN/CSV ZIP dışa aktarımı
  - Google ile Giriş Yapma + Kiracı kapsamlı Firebase Authentication + Adlandırılmış Cloud Firestore aracılığıyla isteğe bağlı çoklu cihaz bulut yedeklemesi.

## Kaynak Koddan Derleyin
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```

## Gizlilik
Çekirdek repertuar düzenleme, PGN ayrıştırma ve SM-2 aralıklı tekrar çalışmaları, sıfır reklam ve sıfır zorunlu oturum açma ile cihazda %100 çevrimdışı çalışır. Bkz. [PRIVACY_POLICY.tr.md](PRIVACY_POLICY.tr.md).
