package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "store_profile")
data class StoreProfileEntity(
    @PrimaryKey val id: Int = 1,
    val storeName: String = "Kasir Celluler",
    val phone: String = "0812-3456-7890",
    val address: String = "Jl. Merdeka No. 88, Cell City",
    val footerMessage: String = "Terima Kasih Atas Kunjungan Anda!",
    val printerName: String? = "Bluetooth Thermal Printer",
    val printerAddress: String? = "00:11:22:33:44:55",
    val paperSize: String = "58mm" // "58mm" or "80mm"
)
