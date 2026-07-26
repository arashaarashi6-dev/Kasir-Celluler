package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.BackupRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BackupDao {
    @Query("SELECT * FROM backup_records ORDER BY timestamp DESC")
    fun getAllBackups(): Flow<List<BackupRecordEntity>>

    @Query("SELECT * FROM backup_records WHERE id = :id LIMIT 1")
    suspend fun getBackupById(id: Long): BackupRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackup(backup: BackupRecordEntity): Long

    @Update
    suspend fun updateBackup(backup: BackupRecordEntity)

    @Delete
    suspend fun deleteBackup(backup: BackupRecordEntity)

    @Query("DELETE FROM backup_records")
    suspend fun clearAllBackups()
}
