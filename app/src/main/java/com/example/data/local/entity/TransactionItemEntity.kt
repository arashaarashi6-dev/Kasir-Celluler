package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transaction_items")
data class TransactionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String,
    val productId: Int,
    val productName: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val qty: Int,
    val subtotal: Double
)
