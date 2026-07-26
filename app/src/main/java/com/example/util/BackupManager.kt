package com.example.util

import android.content.Context
import android.content.SharedPreferences
import com.example.data.local.AppDatabase
import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.BackupRecordEntity
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.StoreProfileEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionItemEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BackupManager private constructor(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val scope = CoroutineScope(Dispatchers.IO)
    private val prefs: SharedPreferences = context.getSharedPreferences("backup_prefs", Context.MODE_PRIVATE)

    private val _isAutoBackupEnabled = MutableStateFlow(prefs.getBoolean("auto_backup_enabled", true))
    val isAutoBackupEnabled: StateFlow<Boolean> = _isAutoBackupEnabled.asStateFlow()

    private val _lastAutoBackupTime = MutableStateFlow(prefs.getLong("last_auto_backup_time", 0L))
    val lastAutoBackupTime: StateFlow<Long> = _lastAutoBackupTime.asStateFlow()

    val backupHistory: Flow<List<BackupRecordEntity>> = db.backupDao().getAllBackups()

    init {
        checkAndPerformAutoBackup()
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        _isAutoBackupEnabled.value = enabled
        prefs.edit().putBoolean("auto_backup_enabled", enabled).apply()
        if (enabled) {
            checkAndPerformAutoBackup()
        }
    }

    fun checkAndPerformAutoBackup() {
        if (!_isAutoBackupEnabled.value) return

        scope.launch {
            val lastTime = _lastAutoBackupTime.value
            val now = System.currentTimeMillis()
            val twentyFourHoursMs = 24 * 60 * 60 * 1000L

            if (now - lastTime >= twentyFourHoursMs) {
                performBackup(backupType = "AUTO_DAILY", username = "system", role = "SystemAuto")
                _lastAutoBackupTime.value = now
                prefs.edit().putLong("last_auto_backup_time", now).apply()
            }
        }
    }

    suspend fun createCloudBackup(username: String = "admin", role: String = "Admin"): BackupRecordEntity? {
        return performBackup(backupType = "CLOUD", username = username, role = role)
    }

    suspend fun createLocalBackup(username: String = "admin", role: String = "Admin"): BackupRecordEntity? {
        return performBackup(backupType = "MANUAL_LOCAL", username = username, role = role)
    }

    private suspend fun performBackup(backupType: String, username: String, role: String): BackupRecordEntity? {
        return try {
            val categories = db.categoryDao().getAllCategories().first()
            val products = db.productDao().getAllProducts().first()
            val customers = db.customerDao().getAllCustomers().first()
            val suppliers = db.supplierDao().getAllSuppliers().first()
            val expenses = db.expenseDao().getAllExpenses().first()
            val storeProfile = db.storeProfileDao().getStoreProfileSync()

            val rootJson = JSONObject()
            rootJson.put("version", 1)
            rootJson.put("timestamp", System.currentTimeMillis())
            rootJson.put("backupType", backupType)

            // Categories Array
            val catArr = JSONArray()
            categories.forEach { c ->
                val obj = JSONObject()
                obj.put("id", c.id)
                obj.put("name", c.name)
                catArr.put(obj)
            }
            rootJson.put("categories", catArr)

            // Products Array
            val prodArr = JSONArray()
            products.forEach { p ->
                val obj = JSONObject()
                obj.put("id", p.id)
                obj.put("name", p.name)
                obj.put("barcode", p.barcode)
                obj.put("sku", p.sku)
                obj.put("categoryId", p.categoryId)
                obj.put("categoryName", p.categoryName)
                obj.put("costPrice", p.costPrice)
                obj.put("sellingPrice", p.sellingPrice)
                obj.put("stock", p.stock)
                prodArr.put(obj)
            }
            rootJson.put("products", prodArr)

            // Customers Array
            val custArr = JSONArray()
            customers.forEach { cust ->
                val obj = JSONObject()
                obj.put("id", cust.id)
                obj.put("name", cust.name)
                obj.put("phone", cust.phone)
                obj.put("address", cust.address)
                custArr.put(obj)
            }
            rootJson.put("customers", custArr)

            // Suppliers Array
            val suppArr = JSONArray()
            suppliers.forEach { s ->
                val obj = JSONObject()
                obj.put("id", s.id)
                obj.put("name", s.name)
                obj.put("phone", s.phone)
                obj.put("address", s.address)
                suppArr.put(obj)
            }
            rootJson.put("suppliers", suppArr)

            // Expenses Array
            val expArr = JSONArray()
            expenses.forEach { e ->
                val obj = JSONObject()
                obj.put("id", e.id)
                obj.put("title", e.title)
                obj.put("amount", e.amount)
                obj.put("category", e.category)
                obj.put("date", e.date)
                obj.put("notes", e.notes)
                expArr.put(obj)
            }
            rootJson.put("expenses", expArr)

            // Store Profile
            if (storeProfile != null) {
                val storeObj = JSONObject()
                storeObj.put("storeName", storeProfile.storeName)
                storeObj.put("phone", storeProfile.phone)
                storeObj.put("address", storeProfile.address)
                storeObj.put("footerMessage", storeProfile.footerMessage)
                rootJson.put("storeProfile", storeObj)
            }

            val jsonString = rootJson.toString()
            val sizeKb = jsonString.toByteArray().size / 1024.0
            val totalItemCount = categories.size + products.size + customers.size + suppliers.size + expenses.size

            val timeTag = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val prefix = when (backupType) {
                "CLOUD" -> "backup_cloud_"
                "AUTO_DAILY" -> "backup_auto_"
                else -> "backup_local_"
            }
            val fileName = "$prefix$timeTag.json"

            val backupRecord = BackupRecordEntity(
                fileName = fileName,
                backupType = backupType,
                timestamp = System.currentTimeMillis(),
                fileSizeKb = if (sizeKb < 0.1) 0.1 else sizeKb,
                itemCount = totalItemCount,
                status = "SUCCESS",
                backupDataJson = jsonString
            )

            val recordId = db.backupDao().insertBackup(backupRecord)

            db.auditLogDao().insertAuditLog(
                AuditLogEntity(
                    username = username,
                    userRole = role,
                    action = "BACKUP_CREATE",
                    details = "Cadangan data ($backupType) '$fileName' berisi $totalItemCount item berhasil dibuat."
                )
            )

            backupRecord.copy(id = recordId)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun restoreDataFromBackup(backupRecord: BackupRecordEntity, username: String = "admin", role: String = "Admin"): Boolean {
        return try {
            val rootJson = JSONObject(backupRecord.backupDataJson)

            // Restore Categories
            if (rootJson.has("categories")) {
                val catArr = rootJson.getJSONArray("categories")
                for (i in 0 until catArr.length()) {
                    val obj = catArr.getJSONObject(i)
                    val cat = CategoryEntity(
                        id = obj.optInt("id", 0),
                        name = obj.getString("name")
                    )
                    db.categoryDao().insertCategory(cat)
                }
            }

            // Restore Products
            if (rootJson.has("products")) {
                val prodArr = rootJson.getJSONArray("products")
                for (i in 0 until prodArr.length()) {
                    val obj = prodArr.getJSONObject(i)
                    val p = ProductEntity(
                        id = obj.optInt("id", 0),
                        name = obj.getString("name"),
                        barcode = obj.optString("barcode", ""),
                        sku = obj.optString("sku", ""),
                        categoryId = obj.optInt("categoryId", 1),
                        categoryName = obj.optString("categoryName", "Umum"),
                        costPrice = obj.optDouble("costPrice", 0.0),
                        sellingPrice = obj.optDouble("sellingPrice", 0.0),
                        stock = obj.optInt("stock", 0)
                    )
                    db.productDao().insertProduct(p)
                }
            }

            // Restore Customers
            if (rootJson.has("customers")) {
                val custArr = rootJson.getJSONArray("customers")
                for (i in 0 until custArr.length()) {
                    val obj = custArr.getJSONObject(i)
                    val cust = CustomerEntity(
                        id = obj.optInt("id", 0),
                        name = obj.getString("name"),
                        phone = obj.optString("phone", ""),
                        address = obj.optString("address", "")
                    )
                    db.customerDao().insertCustomer(cust)
                }
            }

            // Restore Suppliers
            if (rootJson.has("suppliers")) {
                val suppArr = rootJson.getJSONArray("suppliers")
                for (i in 0 until suppArr.length()) {
                    val obj = suppArr.getJSONObject(i)
                    val s = SupplierEntity(
                        id = obj.optInt("id", 0),
                        name = obj.getString("name"),
                        phone = obj.optString("phone", ""),
                        address = obj.optString("address", "")
                    )
                    db.supplierDao().insertSupplier(s)
                }
            }

            // Restore Expenses
            if (rootJson.has("expenses")) {
                val expArr = rootJson.getJSONArray("expenses")
                for (i in 0 until expArr.length()) {
                    val obj = expArr.getJSONObject(i)
                    val e = ExpenseEntity(
                        id = obj.optInt("id", 0),
                        title = obj.getString("title"),
                        amount = obj.optDouble("amount", 0.0),
                        category = obj.optString("category", "Operasional"),
                        date = obj.optLong("date", System.currentTimeMillis()),
                        notes = obj.optString("notes", "")
                    )
                    db.expenseDao().insertExpense(e)
                }
            }

            // Restore Store Profile
            if (rootJson.has("storeProfile")) {
                val storeObj = rootJson.getJSONObject("storeProfile")
                val storeProfile = StoreProfileEntity(
                    id = 1,
                    storeName = storeObj.optString("storeName", "Kasir Celluler"),
                    phone = storeObj.optString("phone", "08123456789"),
                    address = storeObj.optString("address", "Jl. Kasir Celluler No. 1"),
                    footerMessage = storeObj.optString("footerMessage", "Terima Kasih Telah Berbelanja!")
                )
                db.storeProfileDao().insertOrUpdateProfile(storeProfile)
            }

            // Mark backup status RESTORED
            db.backupDao().updateBackup(backupRecord.copy(status = "RESTORED"))

            db.auditLogDao().insertAuditLog(
                AuditLogEntity(
                    username = username,
                    userRole = role,
                    action = "DATA_RESTORE",
                    details = "Data dipulihkan secara sukses dari file cadangan '${backupRecord.fileName}'."
                )
            )

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteBackup(backupRecord: BackupRecordEntity, username: String, role: String) {
        db.backupDao().deleteBackup(backupRecord)
        db.auditLogDao().insertAuditLog(
            AuditLogEntity(
                username = username,
                userRole = role,
                action = "BACKUP_DELETE",
                details = "File cadangan '${backupRecord.fileName}' telah dihapus."
            )
        )
    }

    companion object {
        @Volatile
        private var INSTANCE: BackupManager? = null

        fun getInstance(context: Context): BackupManager {
            return INSTANCE ?: synchronized(this) {
                val instance = BackupManager(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
