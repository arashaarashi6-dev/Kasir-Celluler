package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transaction_items WHERE invoiceNumber = :invoiceNumber")
    fun getTransactionItems(invoiceNumber: String): Flow<List<TransactionItemEntity>>

    @Query("SELECT * FROM transaction_items WHERE invoiceNumber = :invoiceNumber")
    suspend fun getTransactionItemsList(invoiceNumber: String): List<TransactionItemEntity>

    @Query("SELECT * FROM transactions WHERE date >= :startTime AND date <= :endTime ORDER BY date DESC")
    fun getTransactionsBetween(startTime: Long, endTime: Long): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactionItems(items: List<TransactionItemEntity>)

    @Transaction
    suspend fun insertFullTransaction(transaction: TransactionEntity, items: List<TransactionItemEntity>) {
        insertTransaction(transaction)
        insertTransactionItems(items)
    }
}
