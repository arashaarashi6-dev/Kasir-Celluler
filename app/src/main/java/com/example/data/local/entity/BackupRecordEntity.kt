package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "backup_records")
data class BackupRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val backupType: String, // "CLOUD", "AUTO_DAILY", "MANUAL_LOCAL"
    val timestamp: Long = System.currentTimeMillis(),
    val fileSizeKb: Double,
    val itemCount: Int,
    val status: String = "SUCCESS", // "SUCCESS", "RESTORED", "FAILED"
    val backupDataJson: String
)
