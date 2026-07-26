package com.example.integration

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionItemEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DatabaseIntegrationTest {

    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndQueryCategories() = runBlocking {
        val categoryDao = db.categoryDao()
        val category1 = CategoryEntity(id = 1, name = "Paket Data", iconName = "Zap")
        val category2 = CategoryEntity(id = 2, name = "Aksesoris", iconName = "Headphones")

        categoryDao.insertCategory(category1)
        categoryDao.insertCategory(category2)

        val categories = categoryDao.getAllCategories().first()
        assertEquals(2, categories.size)
        assertEquals("Aksesoris", categories[0].name)
        assertEquals("Paket Data", categories[1].name)
    }

    @Test
    fun insertAndQueryProducts() = runBlocking {
        val productDao = db.productDao()
        val product = ProductEntity(
            id = 1,
            categoryId = 1,
            categoryName = "Paket Data",
            barcode = "899001122",
            sku = "SKU-899",
            name = "Voucher Indosat 10GB",
            costPrice = 25000.0,
            sellingPrice = 30000.0,
            stock = 50
        )

        productDao.insertProduct(product)

        val retrievedProduct = productDao.getProductById(1)
        assertNotNull(retrievedProduct)
        assertEquals("Voucher Indosat 10GB", retrievedProduct?.name)
        assertEquals(30000.0, retrievedProduct?.sellingPrice ?: 0.0, 0.01)

        val barcodeProduct = productDao.getProductByBarcode("899001122")
        assertNotNull(barcodeProduct)
        assertEquals("Voucher Indosat 10GB", barcodeProduct?.name)
    }

    @Test
    fun insertAndQueryTransactionWithItems() = runBlocking {
        val transactionDao = db.transactionDao()
        val invoiceNo = "INV-20260724-100"
        val transaction = TransactionEntity(
            invoiceNumber = invoiceNo,
            date = System.currentTimeMillis(),
            cashierName = "Kasir Test",
            customerName = "Pelanggan Umum",
            subtotal = 50000.0,
            discount = 0.0,
            totalAmount = 50000.0,
            paymentMethod = "TUNAI",
            payAmount = 50000.0,
            changeAmount = 0.0
        )

        val items = listOf(
            TransactionItemEntity(
                id = 1,
                invoiceNumber = invoiceNo,
                productId = 1,
                productName = "Voucher Telkomsel 5GB",
                qty = 2,
                costPrice = 20000.0,
                sellingPrice = 25000.0,
                subtotal = 50000.0
            )
        )

        transactionDao.insertFullTransaction(transaction, items)

        val fetchedTxs = transactionDao.getAllTransactions().first()
        assertEquals(1, fetchedTxs.size)
        assertEquals(invoiceNo, fetchedTxs[0].invoiceNumber)

        val fetchedItems = transactionDao.getTransactionItemsList(invoiceNo)
        assertEquals(1, fetchedItems.size)
        assertEquals("Voucher Telkomsel 5GB", fetchedItems[0].productName)
        assertEquals(2, fetchedItems[0].qty)
    }
}
