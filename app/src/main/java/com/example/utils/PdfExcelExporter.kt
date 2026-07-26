package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.TransactionEntity
import java.io.File
import java.io.FileOutputStream

object PdfExcelExporter {

    fun exportSalesReportPdf(
        context: Context,
        periodName: String,
        transactions: List<TransactionEntity>,
        expenses: List<ExpenseEntity>
    ): File? {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.parseColor("#1565C0")
                textSize = 20f
                isFakeBoldText = true
            }

            val headerPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 12f
                isFakeBoldText = true
            }

            val textPaint = Paint().apply {
                color = Color.BLACK
                textSize = 10f
            }

            val linePaint = Paint().apply {
                color = Color.LTGRAY
                strokeWidth = 1f
            }

            var y = 40f
            canvas.drawText("Laporan Penjualan & Keuangan - Kasir Celluler", 40f, y, titlePaint)
            y += 25f
            canvas.drawText("Periode: $periodName", 40f, y, headerPaint)
            y += 20f
            canvas.drawLine(40f, y, 555f, y, linePaint)
            y += 20f

            val totalRevenue = transactions.sumOf { it.totalAmount }
            val totalExpense = expenses.sumOf { it.amount }
            val netProfit = totalRevenue - totalExpense

            canvas.drawText("Total Penjualan: ${CurrencyFormatter.formatRupiah(totalRevenue)} (${transactions.size} Transaksi)", 40f, y, headerPaint)
            y += 18f
            canvas.drawText("Total Pengeluaran: ${CurrencyFormatter.formatRupiah(totalExpense)} (${expenses.size} Item)", 40f, y, headerPaint)
            y += 18f
            canvas.drawText("Laba Bersih Tentatif: ${CurrencyFormatter.formatRupiah(netProfit)}", 40f, y, titlePaint.apply { textSize = 14f })
            y += 25f
            canvas.drawLine(40f, y, 555f, y, linePaint)
            y += 25f

            // Table header
            canvas.drawText("No. Inv", 40f, y, headerPaint)
            canvas.drawText("Tanggal", 160f, y, headerPaint)
            canvas.drawText("Kasir", 290f, y, headerPaint)
            canvas.drawText("Metode", 390f, y, headerPaint)
            canvas.drawText("Total", 480f, y, headerPaint)
            y += 15f
            canvas.drawLine(40f, y, 555f, y, linePaint)
            y += 15f

            for (tx in transactions.take(30)) {
                canvas.drawText(tx.invoiceNumber, 40f, y, textPaint)
                canvas.drawText(CurrencyFormatter.formatDate(tx.date), 160f, y, textPaint)
                canvas.drawText(tx.cashierName, 290f, y, textPaint)
                canvas.drawText(tx.paymentMethod, 390f, y, textPaint)
                canvas.drawText(CurrencyFormatter.formatRupiah(tx.totalAmount), 480f, y, textPaint)
                y += 18f
                if (y > 780f) break
            }

            pdfDocument.finishPage(page)

            val file = File(context.cacheDir, "Laporan_KasirCelluler_${System.currentTimeMillis()}.pdf")
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun exportSalesReportCsv(
        context: Context,
        periodName: String,
        transactions: List<TransactionEntity>
    ): File? {
        try {
            val file = File(context.cacheDir, "Laporan_Penjualan_${System.currentTimeMillis()}.csv")
            val writer = file.bufferedWriter()

            writer.write("Invoice,Tanggal,Kasir,Pelanggan,Metode Pembayaran,Subtotal,Diskon,Total Amount\n")
            for (tx in transactions) {
                writer.write("${tx.invoiceNumber},${CurrencyFormatter.formatDate(tx.date)},${tx.cashierName},${tx.customerName},${tx.paymentMethod},${tx.subtotal},${tx.discount},${tx.totalAmount}\n")
            }
            writer.flush()
            writer.close()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan Laporan"))
    }
}
