package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val barcode: String,
    val sku: String,
    val categoryId: Int,
    val categoryName: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val stock: Int,
    val imageUrl: String? = null
)
