package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.StockLogEntity
import com.example.data.local.entity.StoreProfileEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionItemEntity
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class KasirRepository(private val db: AppDatabase) {

    // Users
    val users: Flow<List<UserEntity>> = db.userDao().getAllUsers()
    suspend fun getUserByUsername(username: String) = db.userDao().getUserByUsername(username)
    suspend fun insertUser(user: UserEntity) = db.userDao().insertUser(user)
    suspend fun updateUser(user: UserEntity) = db.userDao().updateUser(user)
    suspend fun deleteUser(user: UserEntity) = db.userDao().deleteUser(user)

    // Categories
    val categories: Flow<List<CategoryEntity>> = db.categoryDao().getAllCategories()
    suspend fun insertCategory(category: CategoryEntity) = db.categoryDao().insertCategory(category)
    suspend fun updateCategory(category: CategoryEntity) = db.categoryDao().updateCategory(category)
    suspend fun deleteCategory(category: CategoryEntity) = db.categoryDao().deleteCategory(category)

    // Products
    val products: Flow<List<ProductEntity>> = db.productDao().getAllProducts()
    val lowStockProducts: Flow<List<ProductEntity>> = db.productDao().getLowStockProducts()
    suspend fun getProductByBarcode(barcode: String) = db.productDao().getProductByBarcode(barcode)
    suspend fun getProductById(id: Int) = db.productDao().getProductById(id)
    suspend fun insertProduct(product: ProductEntity) = db.productDao().insertProduct(product)
    suspend fun updateProduct(product: ProductEntity) = db.productDao().updateProduct(product)
    suspend fun deleteProduct(product: ProductEntity) = db.productDao().deleteProduct(product)

    // Customers
    val customers: Flow<List<CustomerEntity>> = db.customerDao().getAllCustomers()
    suspend fun insertCustomer(customer: CustomerEntity) = db.customerDao().insertCustomer(customer)
    suspend fun updateCustomer(customer: CustomerEntity) = db.customerDao().updateCustomer(customer)
    suspend fun deleteCustomer(customer: CustomerEntity) = db.customerDao().deleteCustomer(customer)

    // Suppliers
    val suppliers: Flow<List<SupplierEntity>> = db.supplierDao().getAllSuppliers()
    suspend fun insertSupplier(supplier: SupplierEntity) = db.supplierDao().insertSupplier(supplier)
    suspend fun updateSupplier(supplier: SupplierEntity) = db.supplierDao().updateSupplier(supplier)
    suspend fun deleteSupplier(supplier: SupplierEntity) = db.supplierDao().deleteSupplier(supplier)

    // Transactions
    val transactions: Flow<List<TransactionEntity>> = db.transactionDao().getAllTransactions()
    fun getTransactionsBetween(start: Long, end: Long) = db.transactionDao().getTransactionsBetween(start, end)
    fun getTransactionItems(invoiceNumber: String) = db.transactionDao().getTransactionItems(invoiceNumber)
    suspend fun getTransactionItemsList(invoiceNumber: String) = db.transactionDao().getTransactionItemsList(invoiceNumber)

    suspend fun processSaleTransaction(
        transaction: TransactionEntity,
        items: List<TransactionItemEntity>
    ) {
        db.transactionDao().insertFullTransaction(transaction, items)
        items.forEach { item ->
            db.productDao().updateStock(item.productId, -item.qty)
            db.stockLogDao().insertStockLog(
                StockLogEntity(
                    productId = item.productId,
                    productName = item.productName,
                    type = "Keluar",
                    qty = item.qty,
                    date = transaction.date,
                    notes = "Penjualan INV ${transaction.invoiceNumber}"
                )
            )
        }
    }

    // Stock Management & Logs
    val stockLogs: Flow<List<StockLogEntity>> = db.stockLogDao().getAllStockLogs()
    suspend fun addStockLogAndAdjust(
        productId: Int,
        productName: String,
        type: String, // "Masuk", "Keluar", "Penyesuaian"
        qty: Int,
        notes: String
    ) {
        val qtyChange = when (type) {
            "Masuk" -> qty
            "Keluar" -> -qty
            else -> qty
        }
        val now = System.currentTimeMillis()
        if (type == "Penyesuaian") {
            val currentProduct = db.productDao().getProductById(productId)
            if (currentProduct != null) {
                val diff = qty - currentProduct.stock
                db.productDao().updateStock(productId, diff)
            }
        } else {
            db.productDao().updateStock(productId, qtyChange)
        }
        db.stockLogDao().insertStockLog(
            StockLogEntity(
                productId = productId,
                productName = productName,
                type = type,
                qty = qty,
                date = now,
                notes = notes
            )
        )
    }

    // Expenses
    val expenses: Flow<List<ExpenseEntity>> = db.expenseDao().getAllExpenses()
    fun getExpensesBetween(start: Long, end: Long) = db.expenseDao().getExpensesBetween(start, end)
    suspend fun insertExpense(expense: ExpenseEntity) = db.expenseDao().insertExpense(expense)
    suspend fun updateExpense(expense: ExpenseEntity) = db.expenseDao().updateExpense(expense)
    suspend fun deleteExpense(expense: ExpenseEntity) = db.expenseDao().deleteExpense(expense)

    // Audit Logs & Security Activity Tracking
    val auditLogs: Flow<List<AuditLogEntity>> = db.auditLogDao().getAllAuditLogs()

    suspend fun logActivity(
        username: String,
        role: String,
        action: String,
        details: String,
        status: String = "SUCCESS"
    ) {
        db.auditLogDao().insertAuditLog(
            AuditLogEntity(
                username = username.ifBlank { "system" },
                userRole = role.ifBlank { "Kasir" },
                action = action,
                details = details,
                status = status
            )
        )
    }

    suspend fun clearAuditLogs() = db.auditLogDao().clearAuditLogs()

    // Store Profile
    val storeProfile: Flow<StoreProfileEntity?> = db.storeProfileDao().getStoreProfile()
    suspend fun updateStoreProfile(profile: StoreProfileEntity) = db.storeProfileDao().insertOrUpdateProfile(profile)
}
