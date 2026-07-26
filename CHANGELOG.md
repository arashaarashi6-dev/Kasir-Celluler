# Catatan Perubahan (Changelog) Kasir Celluler 📜

Dokumen ini mencatat seluruh pembaruan, peningkatan, dan perbaikan fitur dari Sprint 1 hingga Sprint 20.

---

## [v1.0.1] - Maintenance & Optimization (Sprint 20) - 2026-07-24

### 🛠️ Sprint 20 — Maintenance & Code Polish
- **Refactor Kode & Clean Code**: Pembersihan kode lawas, perbaikan `Locale` deprecation, dan penyetaraan penanganan migrasi database.
- **Optimasi Database Room**: Penyesuaian `fallbackToDestructiveMigration(dropAllTables = false)` dan penggunaan transaksi atomik `@Transaction` pada eksekusi Room DAO.
- **Pembersihan Dependency & Unused Imports**: Verifikasi seluruh pustaka Gradle dan penghapusan impor yang tidak terpakai.
- **Centralized Logging & Performance Monitoring**: Pembuatan modul `AppLogger` untuk kategorisasi log sistem, pengawasan kueri database, siklus POS, serta pengukuran waktu eksekusi operasi (*performance metrics*).

---

## [v1.0.0] - Release Production (Sprint 18 & 19) - 2026-07-24

### 🚀 Sprint 19 — Dokumentasi & Manual Rilis
- **README.md**: Dokumentasi utama proyek dengan deskripsi fitur, tech stack, dan instruksi build.
- **Panduan Pengguna (USER_GUIDE.md)**: Manual operasional aplikasi untuk kasir dan pemilik toko.
- **Panduan Instalasi (INSTALLATION.md)**: Petunjuk konfigurasi Android Studio, build APK/AAB, dan printer thermal.
- **Struktur Database (DATABASE.md)**: Skema lengkap 13 tabel Room Database beserta atribut dan relasinya.
- **Dokumentasi API (API_DOCS.md)**: Dokumentasi sinkronisasi cloud dan interface Room DAO.
- **CHANGELOG.md**: Catatan versi rilis resmi.

### 🎨 Sprint 18 — Rilis & Optimasi Build
- **Android App Bundle (.aab)**: Generasi paket R8 ProGuard terobfuskasi untuk Play Store.
- **Konfigurasi Ikon Adaptive**: Ikon aplikasi khusus berukuran resolusi tinggi.
- **Splash Screen**: Layar animasi pembuka dengan durasi halus dan pengecekan status onboarding.
- **Optimasi Ukuran**: Mengaktifkan `shrinkResources` dan `minifyEnabled`.

---

## [v0.9.0] - Beta Testing (Sprint 15 - 17) - 2026-07-15

### 💡 Sprint 17 — UX Polish & Onboarding
- Tambah layar **Onboarding Interaktif** 4 slide.
- Tambah layar **Panduan Tutorial** interaktif berbasis kategori.
- Komponen **Skeleton Loading Shimmer** saat memuat data.
- Komponen **Empty State View** dan **Error State Card** interaktif.

### 🔄 Sprint 16 — Backup, Restore & Offline Sync
- Pencatatan antrean sinkronisasi **Sync Queue**.
- Fitur **Backup JSON lokal terenkripsi** dan pencatatan riwayat backup.
- Pemulihan (*Restore*) database tanpa kehilangan relasi data.

### 📜 Sprint 15 — Audit Log Aktivitas & Keamanan
- Pencatatan log aktivitas kasir (*Audit Log*).
- Peringatan transaksi dibatalkan atau diedit.

---

## [v0.8.0] - POS & Printer Module (Sprint 10 - 14) - 2026-07-01

### 🖨️ Sprint 14 — Cetak Struk Thermal Bluetooth
- Integrasi koneksi Bluetooth Serial ke printer thermal 58mm & 80mm.
- Templat nota fisik dengan header/footer kustom toko.

### 🛒 Sprint 13 — POS Kasir Cepat & Scan Barcode
- Fitur keranjang kasir POS intuitif.
- Pemindai barcode fisik via kamera HP.
- Hitung otomatis kembalian tunai, QRIS, transfer bank, dan utang pelanggan.

### 📊 Sprint 12 — Laporan Keuangan & PDF
- Laporan omset, HPP, pengeluaran operasional, dan laba bersih.
- Ekspor laporan keuangan ke file PDF.

---

## [v0.5.0] - Core Database & Authentication (Sprint 1 - 9) - 2026-06-01

### 🗄️ Sprint 1 - 9 — Arsitektur Dasar & Room Entities
- Pembuatan 13 entity Room Database (Product, Category, Customer, Supplier, Transaction, Expense, User, dll).
- Otentikasi login multi-role (Owner, Admin, Kasir).
- Pilihan skema warna Material Design 3.
