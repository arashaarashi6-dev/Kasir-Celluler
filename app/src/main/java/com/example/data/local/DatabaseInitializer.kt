package com.example.data.local

import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.StoreProfileEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.UserEntity
import com.example.util.SecurityUtils
import kotlinx.coroutines.flow.firstOrNull

class DatabaseInitializer(private val database: AppDatabase) {

    suspend fun seedIfNeeded() {
        // Seed Users
        val existingUsers = database.userDao().getAllUsers().firstOrNull()
        if (existingUsers.isNullOrEmpty()) {
            database.userDao().insertUser(
                UserEntity(
                    username = "admin",
                    passwordPin = SecurityUtils.hashPin("123456"),
                    name = "Pemilik Toko (Admin)",
                    role = "Admin",
                    phone = "081234567890"
                )
            )
            database.userDao().insertUser(
                UserEntity(
                    username = "kasir",
                    passwordPin = SecurityUtils.hashPin("1234"),
                    name = "Kasir Konter",
                    role = "Kasir",
                    phone = "089876543210"
                )
            )
            database.auditLogDao().insertAuditLog(
                AuditLogEntity(
                    username = "system",
                    userRole = "Admin",
                    action = "INITIAL_SEED",
                    details = "Sistem dan akun pengguna awal berhasil diinisialisasi secara terenkripsi."
                )
            )
        }

        // Seed Store Profile
        val profile = database.storeProfileDao().getStoreProfileSync()
        if (profile == null) {
            database.storeProfileDao().insertOrUpdateProfile(
                StoreProfileEntity(
                    id = 1,
                    storeName = "Kasir Celluler",
                    phone = "0812-8888-9999",
                    address = "Jl. Raya Celluler No. 123, Jakarta",
                    footerMessage = "Garansi Service 30 Hari. Terima Kasih!",
                    paperSize = "58mm"
                )
            )
        }

        // Seed Categories
        val existingCategories = database.categoryDao().getAllCategories().firstOrNull()
        if (existingCategories.isNullOrEmpty()) {
            val catHpId = database.categoryDao().insertCategory(CategoryEntity(name = "Handphone", iconName = "PhoneAndroid")).toInt()
            val catAksesorisId = database.categoryDao().insertCategory(CategoryEntity(name = "Aksesoris", iconName = "Headphones")).toInt()
            val catPulsaId = database.categoryDao().insertCategory(CategoryEntity(name = "Pulsa", iconName = "AccountBalanceWallet")).toInt()
            val catPaketDataId = database.categoryDao().insertCategory(CategoryEntity(name = "Paket Data", iconName = "Wifi")).toInt()
            val catVoucherId = database.categoryDao().insertCategory(CategoryEntity(name = "Voucher Game", iconName = "SportsEsports")).toInt()
            val catServiceId = database.categoryDao().insertCategory(CategoryEntity(name = "Jasa Service", iconName = "Build")).toInt()

            // Seed Products
            val sampleProducts = listOf(
                ProductEntity(
                    name = "Samsung Galaxy A55 5G 8/256GB",
                    barcode = "880609123456",
                    sku = "HP-SAM-A55",
                    categoryId = catHpId,
                    categoryName = "Handphone",
                    costPrice = 5200000.0,
                    sellingPrice = 5799000.0,
                    stock = 8
                ),
                ProductEntity(
                    name = "Xiaomi Redmi Note 13 8/256GB",
                    barcode = "694181234567",
                    sku = "HP-XIA-RN13",
                    categoryId = catHpId,
                    categoryName = "Handphone",
                    costPrice = 2400000.0,
                    sellingPrice = 2799000.0,
                    stock = 12
                ),
                ProductEntity(
                    name = "Anker PowerPort 20W Fast Charger",
                    barcode = "848061012345",
                    sku = "AKS-ANK-20W",
                    categoryId = catAksesorisId,
                    categoryName = "Aksesoris",
                    costPrice = 110000.0,
                    sellingPrice = 165000.0,
                    stock = 25
                ),
                ProductEntity(
                    name = "Tempered Glass Curved iPhone 13/14",
                    barcode = "899100100101",
                    sku = "AKS-TG-IP13",
                    categoryId = catAksesorisId,
                    categoryName = "Aksesoris",
                    costPrice = 15000.0,
                    sellingPrice = 45000.0,
                    stock = 4
                ),
                ProductEntity(
                    name = "Kabel Data Type-C Fast Charge 1M",
                    barcode = "899100100102",
                    sku = "AKS-KBL-TYPEC",
                    categoryId = catAksesorisId,
                    categoryName = "Aksesoris",
                    costPrice = 12000.0,
                    sellingPrice = 35000.0,
                    stock = 30
                ),
                ProductEntity(
                    name = "Pulsa Telkomsel 50.000",
                    barcode = "PLS-TSEL-50",
                    sku = "PLS-TSEL-50K",
                    categoryId = catPulsaId,
                    categoryName = "Pulsa",
                    costPrice = 50200.0,
                    sellingPrice = 52000.0,
                    stock = 999
                ),
                ProductEntity(
                    name = "Paket Data Indosat Freedom 50GB",
                    barcode = "DATA-ISAT-50G",
                    sku = "DATA-ISAT-50G",
                    categoryId = catPaketDataId,
                    categoryName = "Paket Data",
                    costPrice = 72000.0,
                    sellingPrice = 78000.0,
                    stock = 999
                ),
                ProductEntity(
                    name = "Voucher Mobile Legends 250 Diamond",
                    barcode = "VOUCH-ML-250",
                    sku = "VCH-ML-250D",
                    categoryId = catVoucherId,
                    categoryName = "Voucher Game",
                    costPrice = 61000.0,
                    sellingPrice = 67000.0,
                    stock = 999
                ),
                ProductEntity(
                    name = "Jasa Ganti LCD iPhone 11 (OLED)",
                    barcode = "SVC-LCD-IP11",
                    sku = "SVC-LCD-IP11",
                    categoryId = catServiceId,
                    categoryName = "Jasa Service",
                    costPrice = 350000.0,
                    sellingPrice = 650000.0,
                    stock = 50
                ),
                ProductEntity(
                    name = "Jasa Service Baterai Kembung Android",
                    barcode = "SVC-BAT-ANDR",
                    sku = "SVC-BAT-ANDR",
                    categoryId = catServiceId,
                    categoryName = "Jasa Service",
                    costPrice = 80000.0,
                    sellingPrice = 175000.0,
                    stock = 50
                )
            )

            sampleProducts.forEach { product ->
                database.productDao().insertProduct(product)
            }
        }

        // Seed Customers
        val existingCustomers = database.customerDao().getAllCustomers().firstOrNull()
        if (existingCustomers.isNullOrEmpty()) {
            database.customerDao().insertCustomer(CustomerEntity(name = "Pelanggan Umum", phone = "-", address = "-"))
            database.customerDao().insertCustomer(CustomerEntity(name = "Budi Santoso", phone = "081299887766", address = "Jl. Mawar No. 12"))
            database.customerDao().insertCustomer(CustomerEntity(name = "Siti Rahma", phone = "085711223344", address = "Jl. Melati No. 45"))
        }

        // Seed Suppliers
        val existingSuppliers = database.supplierDao().getAllSuppliers().firstOrNull()
        if (existingSuppliers.isNullOrEmpty()) {
            database.supplierDao().insertSupplier(SupplierEntity(name = "PT Distributor Cellindo", phone = "021-5551234", address = "Kawasan Industri Pulo Gadung"))
            database.supplierDao().insertSupplier(SupplierEntity(name = "Aksesoris Nusantara Hub", phone = "081122334455", address = "ITC Roxy Mas Lt. 3"))
        }

        // Seed Expenses
        val existingExpenses = database.expenseDao().getAllExpenses().firstOrNull()
        if (existingExpenses.isNullOrEmpty()) {
            val now = System.currentTimeMillis()
            database.expenseDao().insertExpense(
                ExpenseEntity(
                    title = "Tagihan Wi-Fi Konter",
                    amount = 350000.0,
                    category = "Internet",
                    date = now - 86400000L * 2,
                    notes = "Tagihan Indihome Juli"
                )
            )
            database.expenseDao().insertExpense(
                ExpenseEntity(
                    title = "Listrik Toko Bulan Ini",
                    amount = 450000.0,
                    category = "Listrik",
                    date = now - 86400000L * 5,
                    notes = "PLN Token 450rb"
                )
            )
        }
    }
}
