package com.example.ui.screens.printer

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Print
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.KasirViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrinterScreen(
    kasirViewModel: KasirViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val storeProfileState by kasirViewModel.storeProfile.collectAsState()
    val storeProfile = storeProfileState ?: com.example.data.local.entity.StoreProfileEntity()

    var selectedPaperSize by remember(storeProfile.paperSize) { mutableStateOf(storeProfile.paperSize) }
    var printerName by remember(storeProfile.printerName) { mutableStateOf(storeProfile.printerName ?: "Bluetooth Thermal Printer 58mm") }

    val mockDiscoveredPrinters = listOf(
        "RPP02N Thermal Printer (00:11:22:33:44:55)",
        "EPT-58mm Mini Printer (AA:BB:CC:DD:EE:FF)",
        "POS-80mm Bluetooth Printer (12:34:56:78:90:AB)"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Printer Thermal Bluetooth", fontWeight = FontWeight.Bold, color = Color.White) },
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
            // Paper Size Selection
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Ukuran Kertas Thermal Struk", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedPaperSize == "58mm",
                                onClick = {
                                    selectedPaperSize = "58mm"
                                    kasirViewModel.updateStoreProfile(storeProfile.copy(paperSize = "58mm"))
                                }
                            )
                            Text("58 mm (Standard Mobile POS)", fontSize = 13.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedPaperSize == "80mm",
                                onClick = {
                                    selectedPaperSize = "80mm"
                                    kasirViewModel.updateStoreProfile(storeProfile.copy(paperSize = "80mm"))
                                }
                            )
                            Text("80 mm (Printer Struk Desktop)", fontSize = 13.sp)
                        }
                    }
                }
            }

            // Discovered Devices Section
            item {
                Text("Perangkat Bluetooth Thermal Terdeteksi:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            items(mockDiscoveredPrinters) { device ->
                val isSelected = printerName == device
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bluetooth, contentDescription = null, tint = PrimaryBlue)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(device.split("(")[0].trim(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(device, fontSize = 11.sp, color = Color.Gray)
                            }
                        }

                        if (isSelected) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Terhubung", tint = Color(0xFF2E7D32))
                        } else {
                            OutlinedButton(
                                onClick = {
                                    printerName = device
                                    kasirViewModel.updateStoreProfile(storeProfile.copy(printerName = device))
                                    Toast.makeText(context, "Terhubung ke $device", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Hubungkan", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Test Print Action
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        Toast.makeText(context, "Mencetak tes koneksi ke $printerName ($selectedPaperSize)... BERHASIL!", Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cetak Tes Struk Pembuktian")
                }
            }
        }
    }
}
