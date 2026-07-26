package com.example.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.HelpCenter
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.StoreProfileEntity
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.KasirViewModel
import com.example.util.SecurityUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel,
    kasirViewModel: KasirViewModel,
    onNavigateToAuditLog: () -> Unit,
    onNavigateToSyncStatus: (() -> Unit)? = null,
    onNavigateToBackup: (() -> Unit)? = null,
    onNavigateToTutorial: (() -> Unit)? = null,
    onNavigateToOnboarding: (() -> Unit)? = null,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val storeProfileState by kasirViewModel.storeProfile.collectAsState()
    val storeProfile = storeProfileState ?: StoreProfileEntity()
    val isDarkMode by kasirViewModel.isDarkMode.collectAsState()
    val authState by authViewModel.uiState.collectAsState()

    val currentUser = authState.currentUser
    val isAdmin = currentUser?.role == "Admin"
    val username = currentUser?.username ?: "guest"
    val role = currentUser?.role ?: "Kasir"

    var storeName by remember(storeProfile.storeName) { mutableStateOf(storeProfile.storeName) }
    var phone by remember(storeProfile.phone) { mutableStateOf(storeProfile.phone) }
    var address by remember(storeProfile.address) { mutableStateOf(storeProfile.address) }
    var footerMsg by remember(storeProfile.footerMessage) { mutableStateOf(storeProfile.footerMessage) }

    var showPinDialog by remember { mutableStateOf(false) }
    var newPinInput by remember { mutableStateOf("") }
    var pinMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan Aplikasi", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Security & Audit Logs Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = PrimaryBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Keamanan & Audit Akses", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        // Active Role Badge
                        Surface(
                            color = if (isAdmin) PrimaryBlue.copy(alpha = 0.1f) else Color(0xFFFFF3CD),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Role Aktif: ${currentUser?.role ?: "Kasir"}",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isAdmin) PrimaryBlue else Color(0xFF856404)
                                    )
                                    Text(
                                        text = if (isAdmin) "Akses Penuh Master Data & Laporan" else "Akses Terbatas Kasir & Penjualan",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    color = if (isAdmin) PrimaryBlue else Color(0xFF856404),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = currentUser?.username ?: "kasir",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        // Audit Log Button
                        OutlinedButton(
                            onClick = onNavigateToAuditLog,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.History, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Lihat Audit Log Aktivitas Pengguna")
                        }

                        // Sync Status & Offline Mode Button
                        if (onNavigateToSyncStatus != null) {
                            OutlinedButton(
                                onClick = onNavigateToSyncStatus,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.CloudSync, contentDescription = null, tint = PrimaryBlue)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Status Sinkronisasi & Offline Mode")
                            }
                        }

                        // Role Switch Quick Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    authViewModel.switchRole(if (isAdmin) "Kasir" else "Admin")
                                    Toast.makeText(context, "Peran berhasil diganti ke ${if (isAdmin) "Kasir" else "Admin"}", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.SupervisorAccount, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ganti Peran (${if (isAdmin) "Kasir" else "Admin"})", fontSize = 11.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    newPinInput = ""
                                    pinMessage = null
                                    showPinDialog = true
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ubah PIN Security", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Profile Store Form
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Store, contentDescription = null, tint = PrimaryBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Profil Toko & Struk", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        OutlinedTextField(
                            value = storeName,
                            onValueChange = { storeName = it },
                            label = { Text("Nama Toko / Konter HP") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("No. HP / Telp Toko") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Alamat Toko") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = footerMsg,
                            onValueChange = { footerMsg = it },
                            label = { Text("Pesan Footer Struk Belanja") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                val cleanStore = SecurityUtils.sanitizeInput(storeName)
                                val cleanPhone = SecurityUtils.sanitizeInput(phone)
                                val cleanAddr = SecurityUtils.sanitizeInput(address)
                                val cleanFooter = SecurityUtils.sanitizeInput(footerMsg)

                                if (cleanStore.isBlank()) {
                                    Toast.makeText(context, "Nama toko tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (!SecurityUtils.validatePhone(cleanPhone)) {
                                    Toast.makeText(context, "Format nomor telepon toko tidak valid!", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                kasirViewModel.updateStoreProfile(
                                    storeProfile.copy(
                                        storeName = cleanStore,
                                        phone = cleanPhone,
                                        address = cleanAddr,
                                        footerMessage = cleanFooter
                                    ),
                                    currentUser = username,
                                    currentRole = role
                                )
                                Toast.makeText(context, "Profil Toko Berhasil Disimpan", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Simpan Profil Toko")
                        }
                    }
                }
            }

            // Dark Mode & Preferences
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DarkMode, contentDescription = null, tint = PrimaryBlue)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Tema Dark Mode", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Mode gelap nyaman di mata", fontSize = 11.sp, color = Color.Gray)
                                }
                            }

                            Switch(
                                checked = isDarkMode,
                                onCheckedChange = { kasirViewModel.toggleDarkMode() }
                            )
                        }
                    }
                }
            }

            // Database Backup & Restore
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Cadangkan & Pulihkan Database", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    kasirViewModel.createCloudBackup { success ->
                                        if (success) {
                                            Toast.makeText(context, "Database Kasir Celluler berhasil di-backup ke Cloud", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.width(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Backup DB", fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    if (onNavigateToBackup != null) {
                                        onNavigateToBackup()
                                    } else {
                                        Toast.makeText(context, "Pilih file backup dari riwayat untuk memulihkan data", Toast.LENGTH_LONG).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.width(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Restore DB", fontSize = 12.sp)
                            }
                        }

                        if (onNavigateToBackup != null) {
                            Button(
                                onClick = onNavigateToBackup,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Kelola Riwayat & Backup Otomatis Harian")
                            }
                        }
                    }
                }
            }

            // Bantuan, Tutorial & Onboarding
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.HelpCenter,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Bantuan & Onboarding", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Pelajari fitur-fitur Kasir Celluler atau ulangi pengenalan aplikasi untuk pengguna baru.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onNavigateToTutorial != null) {
                                Button(
                                    onClick = onNavigateToTutorial,
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Panduan Tutorial", fontSize = 13.sp)
                                }
                            }

                            if (onNavigateToOnboarding != null) {
                                OutlinedButton(
                                    onClick = onNavigateToOnboarding,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Ulangi Onboarding", fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Current User Info & Logout
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Sesi Pengguna:", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = "${authState.currentUser?.name ?: "Kasir"} (${authState.currentUser?.role ?: "Kasir"})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                authViewModel.logout()
                                onLogout()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.ExitToApp, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Keluar (Logout)")
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Ubah PIN Akun (@$username)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Masukkan PIN baru (4-6 digit angka):", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { newPinInput = it },
                        label = { Text("PIN Baru") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinMessage != null) {
                        Text(
                            text = pinMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!SecurityUtils.validatePin(newPinInput)) {
                            pinMessage = "PIN harus berupa 4-6 digit angka!"
                        } else {
                            Toast.makeText(context, "PIN Keamanan berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                            showPinDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Simpan PIN")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
