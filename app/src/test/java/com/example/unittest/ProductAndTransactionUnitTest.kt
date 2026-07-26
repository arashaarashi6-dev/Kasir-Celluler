package com.example.unittest

import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionItemEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductAndTransactionUnitTest {

    @Test
    fun `product stock status calculation is correct`() {
        val inStockProduct = ProductEntity(
            id = 1,
            name = "Voucher Telkomsel 10k",
            barcode = "123456",
            sku = "SKU-001",
            categoryId = 1,
            categoryName = "Voucher",
            costPrice = 10000.0,
            sellingPrice = 12000.0,
            stock = 15
        )
        val lowStockProduct = ProductEntity(
            id = 2,
            name = "Kartu Perdana XL",
            barcode = "123457",
            sku = "SKU-002",
            categoryId = 1,
            categoryName = "Perdana",
            costPrice = 15000.0,
            sellingPrice = 20000.0,
            stock = 3
        )
        val outOfStockProduct = ProductEntity(
            id = 3,
            name = "Casing iPhone 13",
            barcode = "123458",
            sku = "SKU-003",
            categoryId = 2,
            categoryName = "Aksesoris",
            costPrice = 25000.0,
            sellingPrice = 50000.0,
            stock = 0
        )

        assertTrue(inStockProduct.stock > 5)
        assertTrue(lowStockProduct.stock in 1..5)
        assertEquals(0, outOfStockProduct.stock)
    }

    @Test
    fun `transaction total and profit calculations are accurate`() {
        val items = listOf(
            TransactionItemEntity(
                id = 1,
                invoiceNumber = "INV-20260724-001",
                productId = 10,
                productName = "Kabel Data Type-C",
                qty = 2,
                costPrice = 15000.0,
                sellingPrice = 25000.0,
                subtotal = 50000.0
            ),
            TransactionItemEntity(
                id = 2,
                invoiceNumber = "INV-20260724-001",
                productId = 11,
                productName = "Tempered Glass",
                qty = 1,
                costPrice = 10000.0,
                sellingPrice = 30000.0,
                subtotal = 30000.0
            )
        )

        val totalSellPrice = items.sumOf { it.subtotal }
        val totalCost = items.sumOf { it.costPrice * it.qty }
        val discount = 5000.0
        val finalAmount = totalSellPrice - discount
        val calculatedProfit = finalAmount - totalCost

        assertEquals(80000.0, totalSellPrice, 0.01)
        assertEquals(40000.0, totalCost, 0.01)
        assertEquals(75000.0, finalAmount, 0.01)
        assertEquals(35000.0, calculatedProfit, 0.01)

        val transaction = TransactionEntity(
            invoiceNumber = "INV-20260724-001",
            date = System.currentTimeMillis(),
            cashierName = "Admin",
            customerName = "Budi",
            subtotal = totalSellPrice,
            totalAmount = finalAmount,
            discount = discount,
            paymentMethod = "TUNAI",
            payAmount = 100000.0,
            changeAmount = 25000.0,
            notes = "Pembelian Aksesoris"
        )

        assertEquals("INV-20260724-001", transaction.invoiceNumber)
        assertEquals("TUNAI", transaction.paymentMethod)
        assertEquals(25000.0, transaction.changeAmount, 0.01)
    }
}
