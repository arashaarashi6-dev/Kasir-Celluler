package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.StockLogEntity
import com.example.data.local.entity.StoreProfileEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionItemEntity
import com.example.data.repository.KasirRepository
import com.example.util.BackupManager
import com.example.data.local.entity.BackupRecordEntity
import com.example.util.SyncManager
import com.example.utils.CurrencyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartItem(
    val product: ProductEntity,
    val qty: Int = 1,
    val itemNotes: String = ""
) {
    val subtotal: Double get() = product.sellingPrice * qty
}

class KasirViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    val repository = KasirRepository(database)
    val syncManager = SyncManager.getInstance(application)
    val backupManager = BackupManager.getInstance(application)

    // Sync & Connectivity Flows
    val isOnline = syncManager.isOnline
    val isSimulatedOffline = syncManager.isSimulatedOffline
    val isSyncing = syncManager.isSyncing
    val pendingSyncCount = syncManager.pendingCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val lastSyncTime = syncManager.lastSyncTime
    val pendingSyncItems = syncManager.pendingSyncItems.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allSyncLogs = syncManager.allSyncLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Backup & Restore Flows
    val isAutoBackupEnabled = backupManager.isAutoBackupEnabled
    val lastAutoBackupTime = backupManager.lastAutoBackupTime
    val backupHistory = backupManager.backupHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleAutoBackup(enabled: Boolean) {
        backupManager.setAutoBackupEnabled(enabled)
    }

    fun createCloudBackup(username: String = "admin", role: String = "Admin", onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = backupManager.createCloudBackup(username = username, role = role)
            onResult(result != null)
        }
    }

    fun createLocalBackup(username: String = "admin", role: String = "Admin", onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = backupManager.createLocalBackup(username = username, role = role)
            onResult(result != null)
        }
    }

    fun restoreBackup(record: BackupRecordEntity, username: String = "admin", role: String = "Admin", onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = backupManager.restoreDataFromBackup(record, username = username, role = role)
            onResult(success)
        }
    }

    fun deleteBackupRecord(record: BackupRecordEntity, username: String = "admin", role: String = "Admin") {
        viewModelScope.launch {
            backupManager.deleteBackup(record, username = username, role = role)
        }
    }

    fun setSimulatedOffline(offline: Boolean) {
        syncManager.setSimulatedOffline(offline)
    }

    fun triggerManualSync() {
        syncManager.triggerAutoSync()
    }

    fun clearSyncedLogs() {
        viewModelScope.launch {
            syncManager.clearSyncedQueue()
        }
    }

    // Flows from repository
    val products = repository.products.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val categories = repository.categories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val customers = repository.customers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val suppliers = repository.suppliers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val transactions = repository.transactions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expenses = repository.expenses.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val stockLogs = repository.stockLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val lowStockProducts = repository.lowStockProducts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val auditLogs = repository.auditLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val storeProfile = repository.storeProfile.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        StoreProfileEntity()
    )

    // Dark Mode state
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    // POS State
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _selectedCustomer = MutableStateFlow<CustomerEntity?>(null)
    val selectedCustomer: StateFlow<CustomerEntity?> = _selectedCustomer.asStateFlow()

    private val _discount = MutableStateFlow(0.0)
    val discount: StateFlow<Double> = _discount.asStateFlow()

    private val _paymentMethod = MutableStateFlow("Tunai")
    val paymentMethod: StateFlow<String> = _paymentMethod.asStateFlow()

    private val _payAmount = MutableStateFlow(0.0)
    val payAmount: StateFlow<Double> = _payAmount.asStateFlow()

    private val _posNotes = MutableStateFlow("")
    val posNotes: StateFlow<String> = _posNotes.asStateFlow()

    // Calculated Cart Totals
    val cartSubtotal: StateFlow<Double> = combine(_cartItems) { itemsList ->
        itemsList[0].sumOf { it.subtotal }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartTotal: StateFlow<Double> = combine(cartSubtotal, _discount) { sub, disc ->
        (sub - disc).coerceAtLeast(0.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartChange: StateFlow<Double> = combine(cartTotal, _payAmount) { total, pay ->
        (pay - total).coerceAtLeast(0.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Cart Actions
    fun addToCart(product: ProductEntity) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index >= 0) {
            val item = current[index]
            current[index] = item.copy(qty = item.qty + 1)
        } else {
            current.add(CartItem(product = product, qty = 1))
        }
        _cartItems.value = current
    }

    fun updateCartQty(productId: Int, delta: Int) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == productId }
        if (index >= 0) {
            val item = current[index]
            val newQty = item.qty + delta
            if (newQty <= 0) {
                current.removeAt(index)
            } else {
                current[index] = item.copy(qty = newQty)
            }
            _cartItems.value = current
        }
    }

    fun removeFromCart(productId: Int) {
        _cartItems.value = _cartItems.value.filter { it.product.id != productId }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _discount.value = 0.0
        _payAmount.value = 0.0
        _posNotes.value = ""
        _selectedCustomer.value = null
    }

    fun setDiscount(amount: Double) {
        _discount.value = amount
    }

    fun setSelectedCustomer(customer: CustomerEntity?) {
        _selectedCustomer.value = customer
    }

    fun setPaymentMethod(method: String) {
        _paymentMethod.value = method
    }

    fun setPayAmount(amount: Double) {
        _payAmount.value = amount
    }

    fun setPosNotes(notes: String) {
        _posNotes.value = notes
    }

    fun processCheckout(
        cashierName: String,
        onSuccess: (TransactionEntity, List<TransactionItemEntity>) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val items = _cartItems.value
            if (items.isEmpty()) {
                onError("Keranjang belanja masih kosong!")
                return@launch
            }

            val subtotalVal = items.sumOf { it.subtotal }
            val discVal = _discount.value
            val totalVal = (subtotalVal - discVal).coerceAtLeast(0.0)
            val payVal = _payAmount.value

            if (_paymentMethod.value == "Tunai" && payVal < totalVal) {
                onError("Jumlah uang bayar kurang dari total belanja!")
                return@launch
            }

            val invoice = CurrencyFormatter.generateInvoiceNumber()
            val customer = _selectedCustomer.value
            val changeVal = if (_paymentMethod.value == "Tunai") (payVal - totalVal).coerceAtLeast(0.0) else 0.0

            val transaction = TransactionEntity(
                invoiceNumber = invoice,
                date = System.currentTimeMillis(),
                cashierName = cashierName,
                customerId = customer?.id,
                customerName = customer?.name ?: "Pelanggan Umum",
                subtotal = subtotalVal,
                discount = discVal,
                totalAmount = totalVal,
                paymentMethod = _paymentMethod.value,
                payAmount = if (_paymentMethod.value == "Tunai") payVal else totalVal,
                changeAmount = changeVal,
                notes = _posNotes.value.ifBlank { null }
            )

            val txItems = items.map { item ->
                TransactionItemEntity(
                    invoiceNumber = invoice,
                    productId = item.product.id,
                    productName = item.product.name,
                    costPrice = item.product.costPrice,
                    sellingPrice = item.product.sellingPrice,
                    qty = item.qty,
                    subtotal = item.subtotal
                )
            }

            repository.processSaleTransaction(transaction, txItems)
            syncManager.enqueueSync(
                entityType = "TRANSACTION",
                entityId = invoice,
                action = "CREATE",
                payloadJson = "{\"invoice\":\"$invoice\",\"total\":$totalVal,\"itemsCount\":${items.size}}"
            )
            repository.logActivity(
                username = cashierName,
                role = "Kasir",
                action = "TRANSACTION_CREATE",
                details = "Transaksi INV $invoice sebesar ${CurrencyFormatter.formatRupiah(totalVal)} oleh $cashierName."
            )
            onSuccess(transaction, txItems)
            clearCart()
        }
    }

    // Product CRUD
    fun saveProduct(product: ProductEntity, currentUser: String = "admin", currentRole: String = "Admin") {
        viewModelScope.launch {
            if (product.id == 0) {
                repository.insertProduct(product)
                syncManager.enqueueSync("PRODUCT", product.sku, "CREATE", "{\"name\":\"${product.name}\",\"price\":${product.sellingPrice}}")
                repository.logActivity(
                    username = currentUser,
                    role = currentRole,
                    action = "PRODUCT_ADD",
                    details = "Menambahkan produk baru: ${product.name} (Harga: ${CurrencyFormatter.formatRupiah(product.sellingPrice)})."
                )
            } else {
                val oldProduct = repository.getProductById(product.id)
                repository.updateProduct(product)
                syncManager.enqueueSync("PRODUCT", product.sku, "UPDATE", "{\"name\":\"${product.name}\",\"price\":${product.sellingPrice}}")
                val priceChangeNote = if (oldProduct != null && oldProduct.sellingPrice != product.sellingPrice) {
                    " (Perubahan harga dari ${CurrencyFormatter.formatRupiah(oldProduct.sellingPrice)} ke ${CurrencyFormatter.formatRupiah(product.sellingPrice)})"
                } else ""
                repository.logActivity(
                    username = currentUser,
                    role = currentRole,
                    action = if (priceChangeNote.isNotBlank()) "PRICE_CHANGE" else "PRODUCT_EDIT",
                    details = "Memperbarui produk: ${product.name}$priceChangeNote."
                )
            }
        }
    }

    fun deleteProduct(product: ProductEntity, currentUser: String = "admin", currentRole: String = "Admin", onResult: ((Boolean, String) -> Unit)? = null) {
        viewModelScope.launch {
            if (currentRole != "Admin") {
                repository.logActivity(
                    username = currentUser,
                    role = currentRole,
                    action = "PRODUCT_DELETE_ATTEMPT",
                    details = "Percobaan menghapus produk '${product.name}' ditolak. Akses khusus Admin.",
                    status = "DENIED"
                )
                onResult?.invoke(false, "Akses ditolak! Hanya Admin yang dapat menghapus produk.")
                return@launch
            }
            repository.deleteProduct(product)
            repository.logActivity(
                username = currentUser,
                role = currentRole,
                action = "PRODUCT_DELETE",
                details = "Menghapus produk: ${product.name} (SKU: ${product.sku})."
            )
            onResult?.invoke(true, "Produk berhasil dihapus.")
        }
    }

    // Category CRUD
    fun saveCategory(category: CategoryEntity, currentUser: String = "admin", currentRole: String = "Admin") {
        viewModelScope.launch {
            if (category.id == 0) {
                repository.insertCategory(category)
                repository.logActivity(currentUser, currentRole, "CATEGORY_ADD", "Menambah kategori: ${category.name}")
            } else {
                repository.updateCategory(category)
                repository.logActivity(currentUser, currentRole, "CATEGORY_EDIT", "Memperbarui kategori: ${category.name}")
            }
        }
    }

    fun deleteCategory(category: CategoryEntity, currentUser: String = "admin", currentRole: String = "Admin") {
        viewModelScope.launch {
            repository.deleteCategory(category)
            repository.logActivity(currentUser, currentRole, "CATEGORY_DELETE", "Menghapus kategori: ${category.name}")
        }
    }

    // Customer CRUD
    fun saveCustomer(customer: CustomerEntity, currentUser: String = "admin", currentRole: String = "Admin") {
        viewModelScope.launch {
            if (customer.id == 0) {
                repository.insertCustomer(customer)
            } else {
                repository.updateCustomer(customer)
            }
        }
    }

    fun deleteCustomer(customer: CustomerEntity, currentUser: String = "admin", currentRole: String = "Admin") {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
        }
    }

    // Supplier CRUD
    fun saveSupplier(supplier: SupplierEntity, currentUser: String = "admin", currentRole: String = "Admin") {
        viewModelScope.launch {
            if (supplier.id == 0) {
                repository.insertSupplier(supplier)
            } else {
                repository.updateSupplier(supplier)
            }
        }
    }

    fun deleteSupplier(supplier: SupplierEntity, currentUser: String = "admin", currentRole: String = "Admin") {
        viewModelScope.launch {
            repository.deleteSupplier(supplier)
        }
    }

    // Stock Management
    fun adjustStock(
        productId: Int,
        productName: String,
        type: String, // "Masuk", "Keluar", "Penyesuaian"
        qty: Int,
        notes: String,
        currentUser: String = "admin",
        currentRole: String = "Admin"
    ) {
        viewModelScope.launch {
            repository.addStockLogAndAdjust(productId, productName, type, qty, notes)
            repository.logActivity(
                username = currentUser,
                role = currentRole,
                action = "STOCK_ADJUSTMENT",
                details = "Penyesuaian stok $productName: Jenis $type, Qty $qty ($notes)."
            )
        }
    }

    // Expense CRUD
    fun saveExpense(expense: ExpenseEntity, currentUser: String = "admin", currentRole: String = "Admin") {
        viewModelScope.launch {
            if (expense.id == 0) {
                repository.insertExpense(expense)
                repository.logActivity(currentUser, currentRole, "EXPENSE_ADD", "Menambah pengeluaran: ${expense.title} sebesar ${CurrencyFormatter.formatRupiah(expense.amount)}")
            } else {
                repository.updateExpense(expense)
                repository.logActivity(currentUser, currentRole, "EXPENSE_EDIT", "Memperbarui pengeluaran: ${expense.title}")
            }
        }
    }

    fun deleteExpense(expense: ExpenseEntity, currentUser: String = "admin", currentRole: String = "Admin") {
        viewModelScope.launch {
            repository.deleteExpense(expense)
            repository.logActivity(currentUser, currentRole, "EXPENSE_DELETE", "Menghapus pengeluaran: ${expense.title}")
        }
    }

    // Store Profile
    fun updateStoreProfile(profile: StoreProfileEntity, currentUser: String = "admin", currentRole: String = "Admin") {
        viewModelScope.launch {
            repository.updateStoreProfile(profile)
            repository.logActivity(currentUser, currentRole, "SETTINGS_UPDATE", "Memperbarui profil toko: ${profile.storeName}")
        }
    }

    fun clearAuditLogs(currentUser: String, currentRole: String) {
        viewModelScope.launch {
            if (currentRole == "Admin") {
                repository.clearAuditLogs()
                repository.logActivity(currentUser, currentRole, "AUDIT_CLEAR", "Log aktivitas pengguna telah dibersihkan oleh Admin.")
            }
        }
    }
}
