# Gizlilik Politikası — GambitTree

**Yürürlük Tarihi:** 27 Aralık 2026
**Geliştirici:** Northfield Software LTD (Maani Singh)
**Destek E-postası:** maanindersinghsidhu@gmail.com
**Adres:** 89 Queens Head Road, Birmingham, UK
**Genel Politika URL\'si:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree

## 1. Çevrimdışı Öncelikli Mimari & Yerel Veri
GambitTree, satranç açılış repertuar kitaplarınızı, PGN hamle ağaçlarınızı, yenilik notlarınızı ve SM-2 aralıklı tekrar inceleme istatistiklerinizi Android Room ve DataStore kullanarak cihazınızda yerel olarak saklar. Bir hesap oluşturmadan tamamen çevrimdışı olarak açılış repertuarları oluşturabilir, içe aktarabilir, dışa aktarabilir ve çalışabilirsiniz.

## 2. İsteğe Bağlı Bulut Senkronizasyonu & Google ile Giriş Yapma
Pro repertuarınızı cihazlar arasında yedeklemek için **Settings & Sync** bölümünde Google ile giriş yapmayı seçerseniz, GambitTree hesabınızın kimliğini doğrulamak için Google Credential Manager ve Firebase Authentication (`fleet-03-maani` / `gambit-tree-bpjcv` altında kiracı yalıtımlı) kullanır ve şifrelenmiş repertuar kayıtlarınızı kullanıcı kapsamlı Cloud Firestore yolunuzda (`/users/{uid}/...`) saklar. İstediğiniz zaman silebilir veya senkronizasyonu durdurabilirsiniz.

## 3. Firebase AI Mantığı (Gemini 2.5 Flash)
**AI Opening Plan** (Pro) öğesine dokunduğunuzda GambitTree, açılış planları, piyon sürümleri ve tuzak uyarıları oluşturmak için Firebase AI Logic aracılığıyla Gemini 2.5 Flash'a yalnızca seçilen satranç FEN pozisyonunu, PGN dal hamlelerini ve taraf perspektifini gönderir. Satranç komut istemine hiçbir kişisel kimlik bilgisi dahil edilmez.

## 4. Uygulama İçi Satın Alımlar (Google Play Faturalandırma)
Abonelikler ve ömür boyu kilitsiz özellikler Google Play Billing tarafından güvenli bir şekilde işlenir. Northfield Software LTD ödeme kartı bilgilerini toplamaz veya saklamaz.

## 5. Reklamlar & Üçüncü Taraf İzleyiciler
GambitTree **sıfır reklam**, **sıfır reklam SDK'sı** ve **sıfır davranışsal analitik izleyici** içerir.

## 6. İzinler
GambitTree sıfır hassas çalışma zamanı izni ister (konum, kamera, mikrofon, rehber veya harici depolama izni yoktur).

## 7. Veri Silme & İletişim
İsteğe bağlı bulut yedekleme verilerinin silinmesini talep etmek veya gizlilik soruları sormak için **maanindersinghsidhu@gmail.com** adresine e-posta gönderin.
