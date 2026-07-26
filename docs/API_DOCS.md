# Dokumentasi API & Sync Engine (Kasir Celluler) 🔌

Dokumen ini mencakup arsitektur API sinkronisasi latar belakang (*Cloud Sync*) serta antarmuka *Data Access Object* (DAO) Room Database pada aplikasi **Kasir Celluler**.

---

## 🌐 1. Arsitektur Sync & Cloud Endpoints

Kasir Celluler menggunakan pola **Offline-First Data Replication**. Setiap mutasi data di HP kasir disimpan ke Room Database lokal terlebih dahulu, lalu antrean dikirim ke server melalui background worker.

### Base URL
`https://api.kasircelluler.com/v1/`

---

## 🛰️ 2. Endpoint REST API Server Cloud

### A. Auth & Profil Kasir
- **POST `/auth/login`**:
  - Request: `{ "username": "admin", "password": "xxx" }`
  - Response: `{ "token": "JWT_TOKEN", "user": { "id": "U01", "role": "OWNER" } }`

### B. Sinkronisasi Data Transaksi
- **POST `/sync/transactions`**:
  - Request Payload:
    ```json
    {
      "deviceId": "DEV-ANDROID-1234",
      "transactions": [
        {
          "id": "TX-20260724-001",
          "transactionNumber": "KC-20260724-001",
          "totalPrice": 150000.0,
          "cashierId": "U01",
          "paymentMethod": "TUNAI",
          "timestamp": 1753347600000,
          "items": [
            {
              "productId": "P01",
              "productName": "Tempered Glass iPhone 13",
              "quantity": 2,
              "sellPrice": 75000.0
            }
          ]
        }
      ]
    }
    ```
  - Response: `{ "status": "SUCCESS", "syncedCount": 1 }`

### C. Backup & Restore Cloud Database
- **POST `/backup/upload`**:
  - Encrypted JSON Database File Upload (Multipart Form Data).
- **GET `/backup/list`**:
  - Mengambil daftar riwayat file cadangan dari cloud.

---

## 💾 3. DAO (Data Access Object) Room Interfaces

### A. `ProductDao`
```kotlin
@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProduct(product: ProductEntity)

    @Query("UPDATE products SET stock = stock - :quantity WHERE id = :productId")
    suspend fun reduceStock(productId: String, quantity: Int)
}
```

### B. `TransactionDao`
```kotlin
@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactionItems(items: List<TransactionItemEntity>)
}
```

### C. `SyncQueueDao`
```kotlin
@Dao
interface SyncQueueDao {
    @Query("SELECT * FROM sync_queue ORDER BY createdAt ASC")
    suspend fun getPendingSyncItems(): List<SyncQueueEntity>

    @Query("DELETE FROM sync_queue WHERE id = :id")
    suspend fun deleteSyncQueueItem(id: String)
}
```
