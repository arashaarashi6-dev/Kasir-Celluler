# Panduan Instalasi & Build Kasir Celluler 🛠️

Panduan ini berisi langkah-langkah lengkap untuk menginstal lingkungan pengembangan, melakukan kompilasi aplikasi, hingga menghasilkan file instalasi APK (*Android Package*) dan AAB (*Android App Bundle*) rilis untuk Google Play Store.

---

## 📋 Prasyarat Sistem

Sebelum memulai, pastikan perangkat komputer Anda memenuhi spesifikasi berikut:

- **Sistem Operasi**: Windows 10/11 (64-bit), macOS Monterey+, atau Linux (Ubuntu 22.04+)
- **RAM**: Minimal 8 GB (Direkomendasikan 16 GB+)
- **Ruang Penyimpanan**: Minimal 10 GB ruang kosong (SSD)
- **Java Development Kit**: Java OpenJDK 17 atau OpenJDK 21
- **Android Studio**: Android Studio Jellyfish (2024.1.1+) atau versi terbaru

---

## 📥 1. Kloning Repository Project

Buka terminal / Command Prompt dan jalankan perintah kloning:

```bash
git clone https://github.com/aistudio/kasir-celluler.git
cd kasir-celluler
```

---

## ⚙️ 2. Konfigurasi Environment & Secrets

Aplikasi menggunakan file `.env` untuk menyimpan konfigurasi API Key dan URL server sync:

1. Buat duplikat file `.env.example` menjadi `.env`:
   ```bash
   cp .env.example .env
   ```
2. Buka file `.env` dan sesuaikan nilainya:
   ```env
   BASE_URL=https://api.kasircelluler.com/v1/
   GEMINI_API_KEY=your_gemini_api_key_here
   ENABLE_OFFLINE_SYNC=true
   ```

---

## 🔨 3. Kompilasi Aplikasi (Build)

### A. Build Debug APK (Untuk Pengujian Local)
Untuk membuat APK versi pengujian internal:
```bash
./gradlew assembleDebug
```
File APK debug akan dihasilkan di direktori:
`app/build/outputs/apk/debug/app-debug.apk`

### B. Menjalankan Unit Test
Untuk menjalankan seluruh suite pengujian otomatis:
```bash
./gradlew testDebugUnitTest
```

---

## 📦 4. Penandatanganan & Build AAB Rilis (Google Play Store)

### A. Membuat Keystore Penandatanganan Rilis
Jika belum memiliki file keystore rilis, buat keystore baru dengan peritah `keytool`:
```bash
keytool -genkey -v -keystore my-upload-key.jks \
  -alias my-key-alias -keyalg RSA -keysize 2048 -validity 10000
```

### B. Konfigurasi Variables Lingkungan Penandatanganan
Atur variabel lingkungan di OS Anda atau tambahkan pada file `gradle.properties`:
```properties
KEYSTORE_PATH=/path/to/my-upload-key.jks
KEYSTORE_PASSWORD=your_keystore_password
KEY_ALIAS=my-key-alias
KEY_PASSWORD=your_key_password
```

### C. Generasi Android App Bundle (.aab)
Jalankan perintah Gradle untuk membuat paket AAB teroptimasi dengan R8 ProGuard:
```bash
./gradlew :app:bundleRelease
```
File bundle rilis akan tersimpan di:
`app/build/outputs/bundle/release/app-release.aab`

---

## 🖨️ 5. Pengaturan Printer Thermal Bluetooth

Untuk menggunakan fitur cetak nota kasir:
1. Nyalakan printer thermal (ukuran 58mm atau 80mm).
2. Aktifkan Bluetooth pada HP / Tablet Android.
3. Buka aplikasi **Kasir Celluler** -> masuk ke menu **Printer Thermal**.
4. Klik **Cari Perangkat Bluetooth** -> pilih printer Anda (contoh: *PT-210*, *RPP02N*).
5. Klik **Tes Cetak Struk** untuk menguji koneksi kertas.
