package com.example.ui.screens.backup

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.BackupRecordEntity
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.KasirViewModel
import com.example.utils.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(
    kasirViewModel: KasirViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isAutoBackupEnabled by kasirViewModel.isAutoBackupEnabled.collectAsState()
    val lastAutoBackupTime by kasirViewModel.lastAutoBackupTime.collectAsState()
    val backupHistory by kasirViewModel.backupHistory.collectAsState()

    var isProcessingBackup by remember { mutableStateOf(false) }
    var selectedRestoreRecord by remember { mutableStateOf<BackupRecordEntity?>(null) }
    var selectedDeleteRecord by remember { mutableStateOf<BackupRecordEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Backup & Restore Database",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Cadangkan ke Cloud, Pulihkan Data & Backup Harian",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Cloud & Local Backup Action Banner
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Buat Cadangan Baru",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Simpan seluruh data produk, transaksi, pelanggan, supplier, dan profil toko ke dalam cadangan terenkripsi.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        isProcessingBackup = true
                                        kasirViewModel.createCloudBackup { success ->
                                            isProcessingBackup = false
                                            if (success) {
                                                Toast.makeText(context, "Backup Database ke Cloud Berhasil!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Gagal membuat backup cloud", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    enabled = !isProcessingBackup,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    if (isProcessingBackup) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Backup Cloud")
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        isProcessingBackup = true
                                        kasirViewModel.createLocalBackup { success ->
                                            isProcessingBackup = false
                                            if (success) {
                                                Toast.makeText(context, "Backup File Lokal Berhasil Disimpan!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Gagal membuat backup lokal", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    enabled = !isProcessingBackup,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.FolderZip, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryBlue)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Backup Lokal")
                                }
                            }
                        }
                    }
                }

                // Automatic Daily Backup Settings Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = PrimaryBlue,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Backup Otomatis Harian",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "Jadwal otomatis setiap 24 jam sekali",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Switch(
                                    checked = isAutoBackupEnabled,
                                    onCheckedChange = { kasirViewModel.toggleAutoBackup(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = PrimaryBlue
                                    )
                                )
                            }

                            if (isAutoBackupEnabled && lastAutoBackupTime > 0) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    color = Color(0xFFE8F5E9),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.CloudDone, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Backup Otomatis Terakhir: ${CurrencyFormatter.formatDate(lastAutoBackupTime)}",
                                            style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF2E7D32))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Backup History Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.History, contentDescription = null, tint = PrimaryBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Riwayat Backup (${backupHistory.size})",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }

                if (backupHistory.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Backup,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .padding(bottom = 8.dp)
                                )
                                Text(
                                    text = "Belum Ada Riwayat Backup",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Klik 'Backup Cloud' untuk membuat cadangan pertama Anda.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(backupHistory, key = { it.id }) { record ->
                        BackupRecordCard(
                            record = record,
                            onRestoreClick = { selectedRestoreRecord = record },
                            onDeleteClick = { selectedDeleteRecord = record }
                        )
                    }
                }
            }
        }
    }

    // Restore Confirmation Dialog
    if (selectedRestoreRecord != null) {
        val record = selectedRestoreRecord!!
        AlertDialog(
            onDismissRequest = { selectedRestoreRecord = null },
            icon = { Icon(Icons.Default.Restore, contentDescription = null, tint = PrimaryBlue) },
            title = { Text("Konfirmasi Pulihkan Data?") },
            text = {
                Text("Anda akan memulihkan data dari file '${record.fileName}'. Seluruh data produk, transaksi, dan kontak akan disinkronkan sesuai data cadangan ini. Lanjutkan?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = record
                        selectedRestoreRecord = null
                        kasirViewModel.restoreBackup(target) { success ->
                            if (success) {
                                Toast.makeText(context, "Data Berhasil Dipulihkan!", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "Gagal memulihkan data", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Ya, Pulihkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedRestoreRecord = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (selectedDeleteRecord != null) {
        val record = selectedDeleteRecord!!
        AlertDialog(
            onDismissRequest = { selectedDeleteRecord = null },
            icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Hapus File Cadangan?") },
            text = {
                Text("Apakah Anda yakin ingin menghapus cadangan '${record.fileName}' dari riwayat?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        kasirViewModel.deleteBackupRecord(record)
                        selectedDeleteRecord = null
                        Toast.makeText(context, "File cadangan dihapus", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedDeleteRecord = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun BackupRecordCard(
    record: BackupRecordEntity,
    onRestoreClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val (typeBg, typeFg, typeLabel) = when (record.backupType) {
        "CLOUD" -> Triple(Color(0xFFE3F2FD), Color(0xFF1565C0), "☁️ Cloud Backup")
        "AUTO_DAILY" -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "⏰ Auto Daily")
        else -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "📁 Local Backup")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = typeBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = typeLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = typeFg
                        )
                    )
                }

                if (record.status == "RESTORED") {
                    Surface(
                        color = Color(0xFFF3E5F5),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "✓ Dipulihkan",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7B1FA2)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = record.fileName,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${CurrencyFormatter.formatDate(record.timestamp)} • ${record.itemCount} item data • ${String.format("%.1f", record.fileSizeKb)} KB",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Button(
                    onClick = onRestoreClick,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pulihkan Data")
                }
            }
        }
    }
}
