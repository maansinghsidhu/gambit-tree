# Kebijakan Privasi — GambitTree

**Tanggal Efektif:** 27 Desember 2026
**Pengembang:** Northfield Software LTD (Maani Singh)
**Email Dukungan:** maanindersinghsidhu@gmail.com
**Alamat:** 89 Queens Head Road, Birmingham, UK
**URL Kebijakan Publik:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree

## 1. Arsitektur Offline-First & Data Lokal
GambitTree menyimpan buku repertoar pembukaan catur, pohon langkah PGN, catatan kebaruan, dan statistik ulasan pengulangan berjarak SM-2 secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Anda dapat membangun, mengimpor, mengekspor, dan melatih repertoar pembukaan sepenuhnya secara offline tanpa membuat akun.

## 2. Sinkronisasi Awan Opsional & Masuk Google
Jika Anda memilih untuk masuk dengan Google di **Settings & Sync** untuk mencadangkan repertoar Pro Anda di berbagai perangkat, GambitTree menggunakan Google Credential Manager dan Firebase Authentication (terisolasi penyewa di bawah `fleet-03-maani` / `gambit-tree-bpjcv`) untuk mengotentikasi akun Anda dan menyimpan catatan repertoar terenkripsi dalam transit di jalur Cloud Firestore berlingkup pengguna Anda (`/users/{uid}/...`). Anda dapat menghapus atau menghentikan sinkronisasi kapan saja.

## 3. Logika AI Firebase (Gemini 2.5 Flash)
Saat Anda mengetuk **AI Opening Plan** (Pro), GambitTree hanya mengirimkan posisi FEN catur yang dipilih, langkah cabang PGN, dan perspektif sisi ke Gemini 2.5 Flash melalui Firebase AI Logic untuk menghasilkan rencana pembukaan, dobrak pion, dan peringatan jebakan. Tidak ada informasi identitas pribadi yang disertakan dalam prompt catur.

## 4. Pembelian Dalam Aplikasi (Google Play Billing)
Langganan dan pembukaan kunci seumur hidup diproses secara aman oleh Google Play Billing. Northfield Software LTD tidak mengumpulkan atau menyimpan detail kartu pembayaran.

## 5. Periklanan & Pelacak Pihak Ketiga
GambitTree berisi **nol iklan**, **nol SDK iklan**, dan **nol pelacak analitik perilaku**.

## 6. Izin
GambitTree meminta nol izin runtime sensitif (tidak ada lokasi, kamera, mikrofon, kontak, atau izin penyimpanan eksternal).

## 7. Penghapusan Data & Kontak
Untuk meminta penghapusan data cadangan awan opsional atau mengajukan pertanyaan privasi, email **maanindersinghsidhu@gmail.com**.
