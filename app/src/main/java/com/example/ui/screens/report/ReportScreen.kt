package com.example.ui.screens.report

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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import com.example.utils.CurrencyFormatter
import com.example.utils.PdfExcelExporter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    kasirViewModel: KasirViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val transactions by kasirViewModel.transactions.collectAsState()
    val expenses by kasirViewModel.expenses.collectAsState()

    var periodIndex by remember { mutableStateOf(0) } // 0: Harian, 1: Mingguan, 2: Bulanan, 3: Tahunan
    val periods = listOf("Harian", "Mingguan", "Bulanan", "Tahunan")

    // Filter transactions and expenses based on period
    val now = System.currentTimeMillis()
    val cal = Calendar.getInstance()

    val startTime = when (periodIndex) {
        0 -> { // Today
            cal.apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0) }.timeInMillis
        }
        1 -> { // Past 7 days
            cal.apply { add(Calendar.DAY_OF_YEAR, -7); set(Calendar.HOUR_OF_DAY, 0) }.timeInMillis
        }
        2 -> { // This month
            cal.apply { set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0) }.timeInMillis
        }
        else -> { // This year
            cal.apply { set(Calendar.DAY_OF_YEAR, 1); set(Calendar.HOUR_OF_DAY, 0) }.timeInMillis
        }
    }

    val filteredTransactions = transactions.filter { it.date >= startTime }
    val filteredExpenses = expenses.filter { it.date >= startTime }

    val totalRevenue = filteredTransactions.sumOf { it.totalAmount }
    val totalExpense = filteredExpenses.sumOf { it.amount }
    val netProfit = totalRevenue - totalExpense

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan Keuangan", fontWeight = FontWeight.Bold, color = Color.White) },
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
            TabRow(selectedTabIndex = periodIndex) {
                periods.forEachIndexed { index, title ->
                    Tab(
                        selected = periodIndex == index,
                        onClick = { periodIndex = index }
                    ) {
                        Text(title, modifier = Modifier.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Export Actions Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val pdfFile = PdfExcelExporter.exportSalesReportPdf(
                                    context = context,
                                    periodName = periods[periodIndex],
                                    transactions = filteredTransactions,
                                    expenses = filteredExpenses
                                )
                                if (pdfFile != null) {
                                    PdfExcelExporter.shareFile(context, pdfFile, "application/pdf")
                                } else {
                                    Toast.makeText(context, "Gagal membuat PDF", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.width(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export PDF", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val csvFile = PdfExcelExporter.exportSalesReportCsv(
                                    context = context,
                                    periodName = periods[periodIndex],
                                    transactions = filteredTransactions
                                )
                                if (csvFile != null) {
                                    PdfExcelExporter.shareFile(context, csvFile, "text/csv")
                                } else {
                                    Toast.makeText(context, "Gagal membuat Excel/CSV", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.width(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export Excel", fontSize = 12.sp)
                        }
                    }
                }

                // Financial Cards Overview
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text("Total Penjualan (${periods[periodIndex]})", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                            Text(
                                text = CurrencyFormatter.formatRupiah(totalRevenue),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Pengeluaran", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                                    Text(CurrencyFormatter.formatRupiah(totalExpense), color = Color(0xFFFFCDD2), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Estimasi Laba Bersih", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                                    Text(CurrencyFormatter.formatRupiah(netProfit), color = Color(0xFFC8E6C9), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                // Transaction Breakdown Table Header
                item {
                    Text(
                        text = "Rincian Transaksi (${filteredTransactions.size} Transaksi)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                items(filteredTransactions) { tx ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(tx.invoiceNumber, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${CurrencyFormatter.formatDate(tx.date)} • ${tx.paymentMethod}", fontSize = 11.sp, color = Color.Gray)
                                Text("Pelanggan: ${tx.customerName}", fontSize = 11.sp, color = PrimaryBlue)
                            }

                            Text(
                                text = CurrencyFormatter.formatRupiah(tx.totalAmount),
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
