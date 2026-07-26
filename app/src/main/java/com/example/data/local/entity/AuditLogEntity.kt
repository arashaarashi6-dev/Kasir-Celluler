package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val username: String,
    val userRole: String,
    val action: String, // e.g. LOGIN, LOGOUT, PRODUCT_ADD, PRODUCT_EDIT, PRODUCT_DELETE, PRICE_CHANGE, TRANSACTION_CREATE, STOCK_ADJUSTMENT, EXPENSE_ADD, SETTINGS_UPDATE
    val details: String,
    val status: String = "SUCCESS" // SUCCESS, DENIED, FAILED
)
