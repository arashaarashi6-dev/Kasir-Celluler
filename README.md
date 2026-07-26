# Kasir Celluler 📱⚡

**Kasir Celluler** adalah aplikasi Point of Sale (POS) modern, offline-first, dan serbaguna yang dirancang khusus untuk toko HP, konter pulsa, aksesoris, dan unit smartphone baru/bekas. Built with **100% Kotlin & Jetpack Compose (Material Design 3)**.

---

## 🌟 Fitur Utama

- **Offline-First POS Kasir**: Transaksi penjualan cepat, pencarian barang via barcode/kamera, kalkulasi kembalian otomatis, serta pencatatan diskon & utang/piutang.
- **Struk Thermal Bluetooth**: Cetak nota fisik instan mendukung printer thermal Bluetooth 58mm & 80mm dengan header/footer kustom toko.
- **Manajemen Inventaris & Stok**: Kelola ribuan aksesoris, tempered glass, casing, garansi, IMEI, serta riwayat stok masuk/keluar.
- **Laporan Keuangan & Laba/Rugi**: Analisis omset harian/bulanan, HPP (modal), pengeluaran operasional, rekap kasir, dan ekspor laporan ke format PDF.
- **Backup & Sync Cloud**: Sinkronisasi latar belakang otomatis dengan enkripsi JSON lokal dan backup cloud Firebase.
- **Onboarding & Tutorial Interaktif**: Pengenalan fitur interaktif dan panduan *step-by-step* penggunaan bagi kasir baru.

---

## 🏗️ Arsitektur & Tech Stack

- **UI Framework**: Jetpack Compose (Material Design 3)
- **Design Pattern**: MVVM (Model-View-ViewModel) + Clean Architecture
- **Local Database**: Room Database + Kotlin KSP
- **Async & Reactive**: Kotlin Coroutines & StateFlow / Flow
- **Navigation**: Jetpack Navigation Compose dengan type-safe routes
- **Image & UI Utilities**: Coil, Material Icons Extended, Shimmer Animations
- **Minification & Security**: R8 ProGuard Obfuscation + Resource Shrinking

---

## 📁 Struktur Dokumentasi Lengkap

1. 📖 **[Panduan Pengguna (User Guide)](docs/USER_GUIDE.md)**: Panduan langkah demi langkah cara mengoperasikan Kasir Celluler untuk pemilik toko dan kasir.
2. 🛠️ **[Panduan Instalasi (Installation Guide)](docs/INSTALLATION.md)**: Petunjuk *build*, kompilasi APK/AAB, dan penandatanganan aplikasi rilis.
3. 🗄️ **[Struktur Database (Database Schema)](docs/DATABASE.md)**: Skema lengkap 13 tabel Room Database beserta ERD dan relasinya.
4. 🔌 **[Dokumentasi API (API Documentation)](docs/API_DOCS.md)**: Spesifikasi endpoint REST/Firebase Cloud Sync dan arsitektur DAO.
5. 📜 **[Catatan Perubahan (Changelog)](CHANGELOG.md)**: Riwayat pembaruan dan rilis fitur dari Sprint 1 hingga Sprint 19.

---

## 🚀 Cara Menjalankan Project

### Prasyarat
- **Android Studio**: Ladybug / Jellyfish (2024.1+)
- **JDK**: OpenJDK 17 atau 21
- **Android SDK**: API Level 34 (Android 14)
- **Min SDK**: API Level 24 (Android 7.0)

### Langkah Kompilasi
```bash
# Clone repository
git clone https://github.com/aistudio/kasir-celluler.git
cd kasir-celluler

# Jalankan build debug
./gradlew assembleDebug

# Jalankan pengujian unit
./gradlew testDebugUnitTest

# Buat Android App Bundle (.aab) Rilis
./gradlew bundleRelease
```

---

## 📄 Lisensi

Hak Cipta © 2026 Kasir Celluler Indonesia. Hak cipta dilindungi undang-undang.
