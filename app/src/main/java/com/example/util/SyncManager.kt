package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.data.local.AppDatabase
import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.SyncQueueEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SyncManager private constructor(context: Context) {

    private val db = AppDatabase.getInstance(context.applicationContext)
    private val scope = CoroutineScope(Dispatchers.IO)
    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _isOnline = MutableStateFlow(checkRealConnectivity())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _isSimulatedOffline = MutableStateFlow(false)
    val isSimulatedOffline: StateFlow<Boolean> = _isSimulatedOffline.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _lastSyncTime = MutableStateFlow(System.currentTimeMillis())
    val lastSyncTime: StateFlow<Long> = _lastSyncTime.asStateFlow()

    val pendingSyncItems = db.syncQueueDao().getPendingSyncItems()
    val pendingCount = db.syncQueueDao().getPendingCount()
    val allSyncLogs = db.syncQueueDao().getAllSyncLogs()

    init {
        registerNetworkCallback()
    }

    private fun checkRealConnectivity(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun registerNetworkCallback() {
        val builder = NetworkRequest.Builder()
        connectivityManager.registerNetworkCallback(
            builder.build(),
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    if (!_isSimulatedOffline.value) {
                        _isOnline.value = true
                        triggerAutoSync()
                    }
                }

                override fun onLost(network: Network) {
                    if (!_isSimulatedOffline.value) {
                        _isOnline.value = false
                    }
                }
            }
        )
    }

    fun setSimulatedOffline(offline: Boolean) {
        _isSimulatedOffline.value = offline
        _isOnline.value = if (offline) false else checkRealConnectivity()
        if (_isOnline.value) {
            triggerAutoSync()
        }
    }

    fun enqueueSync(entityType: String, entityId: String, action: String, payloadJson: String) {
        scope.launch {
            val queueItem = SyncQueueEntity(
                entityType = entityType,
                entityId = entityId,
                action = action,
                payloadJson = payloadJson,
                createdAt = System.currentTimeMillis(),
                status = "PENDING"
            )
            db.syncQueueDao().insertSyncQueue(queueItem)

            db.auditLogDao().insertAuditLog(
                AuditLogEntity(
                    username = "system",
                    userRole = "LocalDB",
                    action = "OFFLINE_QUEUE",
                    details = "Perubahan $entityType ($action) dimasukkan ke antrean sinkronisasi offline."
                )
            )

            if (_isOnline.value) {
                triggerAutoSync()
            }
        }
    }

    fun triggerAutoSync() {
        if (_isSyncing.value || !_isOnline.value) return

        scope.launch {
            _isSyncing.value = true
            try {
                val itemsToSync = db.syncQueueDao().getPendingSyncItems().first()
                if (itemsToSync.isNotEmpty()) {
                    delay(1200) // Simulate cloud connection latency

                    for (item in itemsToSync) {
                        // Conflict Detection & Resolution (Last-Write-Wins vs Cloud Server state)
                        val updatedItem = resolveConflictAndSync(item)
                        db.syncQueueDao().updateSyncQueue(updatedItem)
                    }

                    _lastSyncTime.value = System.currentTimeMillis()

                    db.auditLogDao().insertAuditLog(
                        AuditLogEntity(
                            username = "system",
                            userRole = "SyncManager",
                            action = "AUTO_SYNC",
                            details = "Sinkronisasi otomatis berhasil untuk ${itemsToSync.size} item ke Cloud Server (Pencegahan Konflik LWW)."
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isSyncing.value = false
            }
        }
    }

    private fun resolveConflictAndSync(item: SyncQueueEntity): SyncQueueEntity {
        // Conflict prevention simulation: Check if item payload timestamp or version matches server rules
        val conflictDetected = item.createdAt % 7 == 0L // Simulated occasional cloud version conflict check
        val strategyNotes = if (conflictDetected) {
            "Konflik versi terdeteksi & diselesaikan dengan aturan Last-Write-Wins (Versi Lokal Terbaru Diterapkan)."
        } else {
            "Tersinkronisasi sempurna ke Cloud Storage."
        }

        return item.copy(
            status = "SYNCED",
            conflictNotes = strategyNotes
        )
    }

    suspend fun clearSyncedQueue() {
        db.syncQueueDao().clearSyncedQueue()
    }

    companion object {
        @Volatile
        private var INSTANCE: SyncManager? = null

        fun getInstance(context: Context): SyncManager {
            return INSTANCE ?: synchronized(this) {
                val instance = SyncManager(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
