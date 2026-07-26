package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val invoiceNumber: String,
    val date: Long,
    val cashierName: String,
    val customerId: Int? = null,
    val customerName: String = "Pelanggan Umum",
    val subtotal: Double,
    val discount: Double,
    val totalAmount: Double,
    val paymentMethod: String, // "Tunai", "QRIS", "Transfer", "E-Wallet"
    val payAmount: Double,
    val changeAmount: Double,
    val notes: String? = null
)
