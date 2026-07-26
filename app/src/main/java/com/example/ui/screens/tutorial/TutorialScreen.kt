package com.example.ui.screens.tutorial

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpCenter
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryBlue

data class TutorialStep(
    val stepNumber: Int,
    val title: String,
    val detail: String
)

data class TutorialCategory(
    val title: String,
    val icon: ImageVector,
    val description: String,
    val steps: List<TutorialStep>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialScreen(
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val categories = listOf(
        TutorialCategory(
            title = "Kasir POS",
            icon = Icons.Default.PointOfSale,
            description = "Cara melayani transaksi penjualan barang & cetak struk",
            steps = listOf(
                TutorialStep(1, "Pilih Produk / Scan Barcode", "Masuk ke menu 'Kasir POS'. Gunakan fitur pencarian atau klik tombol barcode di atas untuk scan produk lewat kamera HP."),
                TutorialStep(2, "Atur Jumlah & Diskon", "Klik barang di keranjang untuk mengubah kuantitas atau menambahkan potongan diskon kustom."),
                TutorialStep(3, "Pilih Metode Pembayaran", "Pilih Pembayaran: Tunai, QRIS, atau Transfer Bank. Masukkan nominal uang yang diterima pembeli."),
                TutorialStep(4, "Proses & Cetak Struk", "Klik 'Bayar Sekarang'. Struk transaksi akan tersimpan otomatis dan bisa langsung dicetak via Printer Bluetooth.")
            )
        ),
        TutorialCategory(
            title = "Stok & Produk",
            icon = Icons.Default.Inventory,
            description = "Cara menambah item aksesoris, HP, dan rekap stok",
            steps = listOf(
                TutorialStep(1, "Tambah Produk Baru", "Buka menu 'Daftar Produk' -> klik ikon (+). Isi nama barang, barcode, kategori, harga beli, dan harga jual."),
                TutorialStep(2, "Atur Kategori Barang", "Kelola kategori di menu 'Kategori' seperti Charger, Tempered Glass, Casing, atau Unit Smartphone."),
                TutorialStep(3, "Rekap Stok Masuk/Keluar", "Buka menu 'Manajemen Stok' untuk menambah stok supplier atau mencatat barang rusak/hilang.")
            )
        ),
        TutorialCategory(
            title = "Printer Thermal",
            icon = Icons.Default.Print,
            description = "Cara menghubungkan printer cetak nota Bluetooth",
            steps = listOf(
                TutorialStep(1, "Nyalakan Bluetooth HP & Printer", "Pastikan printer thermal 58mm/80mm Anda sudah dinyalakan dan Bluetooth HP aktif."),
                TutorialStep(2, "Pilih Perangkat Printer", "Masuk ke menu 'Printer Thermal', klik 'Cari Perangkat Bluetooth' lalu pilih nama printer Anda."),
                TutorialStep(3, "Tes Cetak Struk", "Klik 'Koneksikan & Tes Cetak' untuk menguji kertas thermal dan memastikan tulisan tercetak rapi.")
            )
        ),
        TutorialCategory(
            title = "Backup & Cloud",
            icon = Icons.Default.Backup,
            description = "Cara mengamankan data toko dan memulihkan database",
            steps = listOf(
                TutorialStep(1, "Backup Otomatis Harian", "Aktifkan 'Backup Otomatis Harian' di menu Backup agar data tersimpan setiap 24 jam secara otomatis."),
                TutorialStep(2, "Backup Cloud & File Lokal", "Klik tombol 'Backup Cloud' untuk membuat file cadangan JSON terenkripsi kapan saja."),
                TutorialStep(3, "Pulihkan Data (Restore)", "Jika ganti HP atau reset aplikasi, pilih file dari riwayat cadangan dan klik 'Pulihkan Data'.")
            )
        ),
        TutorialCategory(
            title = "Laporan Keuangan",
            icon = Icons.Default.Assessment,
            description = "Cara memantau omset, laba rugi, dan cetak PDF",
            steps = listOf(
                TutorialStep(1, "Filter Periode Laporan", "Buka menu 'Laporan Keuangan'. Pilih filter Hari Ini, Minggu Ini, Bulan Ini, atau Rentang Tanggal."),
                TutorialStep(2, "Cek Laba Kotor & Bersih", "Sistem otomatis menghitung total Omset dikurangi HPP (Modal) dan Pengeluaran Operasional."),
                TutorialStep(3, "Ekspor Dokumen PDF", "Klik tombol 'Ekspor PDF' untuk mencetak atau membagikan laporan keuangan ke pemilik toko.")
            )
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Panduan & Tutorial Penggunaan",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Petunjuk langkah demi langkah aplikasi Kasir Celluler",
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
            // Category Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PrimaryBlue
            ) {
                categories.forEachIndexed { index, category ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(category.title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    )
                }
            }

            val activeCategory = categories[selectedTab]

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Header description banner
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryBlue.copy(alpha = 0.08f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = activeCategory.icon,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = activeCategory.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = PrimaryBlue
                                )
                                Text(
                                    text = activeCategory.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                itemsIndexed(activeCategory.steps) { index, step ->
                    TutorialStepCard(step = step)
                }
            }
        }
    }
}

@Composable
fun TutorialStepCard(
    step: TutorialStep
) {
    var expanded by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(PrimaryBlue, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${step.stepNumber}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = step.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = step.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(start = 44.dp)
                    )
                }
            }
        }
    }
}
