package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_logs")
data class StockLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val productName: String,
    val type: String, // "Masuk", "Keluar", "Penyesuaian"
    val qty: Int,
    val date: Long,
    val notes: String = ""
)
