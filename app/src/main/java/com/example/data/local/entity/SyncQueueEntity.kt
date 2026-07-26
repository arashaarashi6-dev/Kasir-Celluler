package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String, // "PRODUCT", "TRANSACTION", "EXPENSE", "CUSTOMER"
    val entityId: String,
    val action: String, // "CREATE", "UPDATE", "DELETE"
    val payloadJson: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "PENDING", // "PENDING", "SYNCING", "SYNCED", "CONFLICT_RESOLVED"
    val conflictNotes: String = ""
)
