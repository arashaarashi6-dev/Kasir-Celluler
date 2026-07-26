package com.example.ui.screens.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionItemEntity
import com.example.ui.screens.pos.ReceiptDialog
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.KasirViewModel
import com.example.utils.CurrencyFormatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    kasirViewModel: KasirViewModel,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val transactions by kasirViewModel.transactions.collectAsState()
    val storeProf by kasirViewModel.storeProfile.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTxForReceipt by remember { mutableStateOf<TransactionEntity?>(null) }
    var loadedItems by remember { mutableStateOf<List<TransactionItemEntity>>(emptyList()) }

    val filtered = transactions.filter {
        it.invoiceNumber.contains(searchQuery, ignoreCase = true) ||
        it.cashierName.contains(searchQuery, ignoreCase = true) ||
        it.customerName.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Transaksi", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari Invoice / Kasir / Pelanggan...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(12.dp)
            )

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered) { tx ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch {
                                    loadedItems = kasirViewModel.repository.getTransactionItemsList(tx.invoiceNumber)
                                    selectedTxForReceipt = tx
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.invoiceNumber, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${CurrencyFormatter.formatDate(tx.date)} • Kasir: ${tx.cashierName}", fontSize = 11.sp, color = Color.Gray)
                                Text("Pelanggan: ${tx.customerName} • ${tx.paymentMethod}", fontSize = 11.sp, color = PrimaryBlue)
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.formatRupiah(tx.totalAmount),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = PrimaryBlue
                                )
                                IconButton(onClick = {
                                    scope.launch {
                                        loadedItems = kasirViewModel.repository.getTransactionItemsList(tx.invoiceNumber)
                                        selectedTxForReceipt = tx
                                    }
                                }) {
                                    Icon(Icons.Default.Print, contentDescription = "Cetak Struk", tint = PrimaryBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedTxForReceipt != null) {
        ReceiptDialog(
            profile = storeProf ?: com.example.data.local.entity.StoreProfileEntity(),
            transaction = selectedTxForReceipt!!,
            items = loadedItems,
            onDismiss = { selectedTxForReceipt = null }
        )
    }
}
