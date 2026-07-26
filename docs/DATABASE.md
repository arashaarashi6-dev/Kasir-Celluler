# Dokumentasi Skema Database Room (Kasir Celluler) 🗄️

Kasir Celluler menggunakan **Room Database** (SQLite) berbasis Kotlin KSP untuk menyimpan seluruh data operasional toko secara lokal (*offline-first*).

---

## 📐 ERD & Ringkasan Tabel

Sistem terdiri dari **13 Tabel Utama**:

1. `users`: Mengelola akun pengguna (Owner, Admin, Kasir).
2. `products`: Menyimpan katalog barang, harga, IMEI, garansi, dan stok.
3. `categories`: Mengelompokkan jenis produk (Charger, Casing, Unit HP, dll).
4. `customers`: Data pelanggan terdaftar dan catatan piutang/utang.
5. `suppliers`: Data distributor/supplier barang aksesoris dan unit HP.
6. `transactions`: Header nota penjualan transaksi kasir.
7. `transaction_items`: Detail item barang dalam setiap nota transaksi.
8. `stock_logs`: Catatan riwayat masuk/keluar/penyesuaian stok.
9. `expenses`: Catatan biaya pengeluaran operasional toko.
10. `audit_logs`: Catatan jejak aktivitas keamanan dan tindakan user.
11. `backup_records`: Riwayat file cadangan database lokal dan cloud.
12. `store_profile`: Informasi profil toko, alamat, dan header/footer nota.
13. `sync_queue`: Antrean data yang belum tersinkronisasi ke server cloud.

---

## 📑 Spesifikasi Detail Tabel

### 1. Tabel `users`
- **Primary Key**: `id` (String / UUID)
- **Kolom**:
  - `username` (String, Unique)
  - `passwordHash` (String)
  - `fullName` (String)
  - `role` (String) - Enum: `OWNER`, `ADMIN`, `KASIR`
  - `isActive` (Boolean)
  - `createdAt` (Long)

### 2. Tabel `products`
- **Primary Key**: `id` (String / UUID)
- **Index**: `barcode`, `categoryId`
- **Kolom**:
  - `name` (String)
  - `barcode` (String, Unique)
  - `categoryId` (String, FK -> `categories.id`)
  - `buyPrice` (Double) - HPP / Modal
  - `sellPrice` (Double) - Harga Jual Konsumen
  - `stock` (Int) - Stok saat ini
  - `minStock` (Int) - Batas minimum peringatan stok nipis
  - `unit` (String) - Pcs, Box, Set, Unit
  - `description` (String)
  - `updatedAt` (Long)

### 3. Tabel `categories`
- **Primary Key**: `id` (String / UUID)
- **Kolom**:
  - `name` (String)
  - `iconName` (String)
  - `createdAt` (Long)

### 4. Tabel `customers`
- **Primary Key**: `id` (String / UUID)
- **Kolom**:
  - `name` (String)
  - `phone` (String)
  - `address` (String)
  - `debtAmount` (Double) - Total utang/piutang
  - `createdAt` (Long)

### 5. Tabel `suppliers`
- **Primary Key**: `id` (String / UUID)
- **Kolom**:
  - `name` (String)
  - `contactPerson` (String)
  - `phone` (String)
  - `address` (String)

### 6. Tabel `transactions`
- **Primary Key**: `id` (String / UUID)
- **Index**: `transactionNumber`, `cashierId`, `customerId`
- **Kolom**:
  - `transactionNumber` (String, Unique, e.g., `KC-20260724-001`)
  - `cashierId` (String)
  - `cashierName` (String)
  - `customerId` (String, Nullable)
  - `customerName` (String, Nullable)
  - `subtotal` (Double)
  - `discount` (Double)
  - `totalPrice` (Double)
  - `payAmount` (Double)
  - `changeAmount` (Double)
  - `paymentMethod` (String) - `TUNAI`, `QRIS`, `TRANSFER`, `UTANG`
  - `paymentStatus` (String) - `LUNAS`, `BELUM_LUNAS`
  - `timestamp` (Long)

### 7. Tabel `transaction_items`
- **Primary Key**: `id` (String / UUID)
- **Index**: `transactionId`, `productId`
- **Kolom**:
  - `transactionId` (String, FK -> `transactions.id`)
  - `productId` (String, FK -> `products.id`)
  - `productName` (String)
  - `quantity` (Int)
  - `buyPrice` (Double)
  - `sellPrice` (Double)
  - `discount` (Double)
  - `total` (Double)

### 8. Tabel `stock_logs`
- **Primary Key**: `id` (String / UUID)
- **Index**: `productId`
- **Kolom**:
  - `productId` (String)
  - `productName` (String)
  - `type` (String) - `IN`, `OUT`, `ADJUSTMENT`
  - `quantity` (Int)
  - `notes` (String)
  - `performedBy` (String)
  - `timestamp` (Long)

### 9. Tabel `expenses`
- **Primary Key**: `id` (String / UUID)
- **Kolom**:
  - `title` (String)
  - `category` (String) - `LISTRIK`, `GAJI`, `SEWA`, `LAINNYA`
  - `amount` (Double)
  - `notes` (String)
  - `timestamp` (Long)

### 10. Tabel `audit_logs`
- **Primary Key**: `id` (String / UUID)
- **Kolom**:
  - `userId` (String)
  - `userName` (String)
  - `action` (String)
  - `details` (String)
  - `timestamp` (Long)

### 11. Tabel `backup_records`
- **Primary Key**: `id` (String / UUID)
- **Kolom**:
  - `fileName` (String)
  - `filePath` (String)
  - `fileSizeBytes` (Long)
  - `isCloudSynced` (Boolean)
  - `timestamp` (Long)

### 12. Tabel `store_profile`
- **Primary Key**: `id` (Int, Single Row = 1)
- **Kolom**:
  - `storeName` (String)
  - `address` (String)
  - `phone` (String)
  - `receiptHeader` (String)
  - `receiptFooter` (String)

### 13. Tabel `sync_queue`
- **Primary Key**: `id` (String / UUID)
- **Kolom**:
  - `entityType` (String) - `PRODUCT`, `TRANSACTION`, `CUSTOMER`
  - `entityId` (String)
  - `action` (String) - `CREATE`, `UPDATE`, `DELETE`
  - `payloadJson` (String)
  - `createdAt` (Long)
