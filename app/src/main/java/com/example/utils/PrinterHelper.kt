package com.example.utils

import com.example.data.local.entity.StoreProfileEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionItemEntity

object PrinterHelper {

    fun buildReceiptText(
        profile: StoreProfileEntity,
        transaction: TransactionEntity,
        items: List<TransactionItemEntity>
    ): String {
        val width = if (profile.paperSize == "80mm") 48 else 32
        val sb = StringBuilder()

        // Center align store name
        sb.appendLine(centerText(profile.storeName.uppercase(), width))
        if (profile.address.isNotEmpty()) {
            sb.appendLine(centerText(profile.address, width))
        }
        if (profile.phone.isNotEmpty()) {
            sb.appendLine(centerText("Telp: ${profile.phone}", width))
        }
        sb.appendLine("=".repeat(width))

        sb.appendLine("No. Inv : ${transaction.invoiceNumber}")
        sb.appendLine("Tanggal : ${CurrencyFormatter.formatDate(transaction.date)}")
        sb.appendLine("Kasir   : ${transaction.cashierName}")
        sb.appendLine("Pelanggan: ${transaction.customerName}")
        sb.appendLine("-".repeat(width))

        for (item in items) {
            sb.appendLine(item.productName)
            val qtyPrice = "${item.qty} x ${CurrencyFormatter.formatRupiah(item.sellingPrice)}"
            val itemSubtotal = CurrencyFormatter.formatRupiah(item.subtotal)
            sb.appendLine(formatTwoColumns(qtyPrice, itemSubtotal, width))
        }

        sb.appendLine("-".repeat(width))
        sb.appendLine(formatTwoColumns("Subtotal:", CurrencyFormatter.formatRupiah(transaction.subtotal), width))
        if (transaction.discount > 0) {
            sb.appendLine(formatTwoColumns("Diskon:", "-${CurrencyFormatter.formatRupiah(transaction.discount)}", width))
        }
        sb.appendLine(formatTwoColumns("TOTAL:", CurrencyFormatter.formatRupiah(transaction.totalAmount), width))
        sb.appendLine("-".repeat(width))
        sb.appendLine(formatTwoColumns("Metode:", transaction.paymentMethod, width))
        sb.appendLine(formatTwoColumns("Bayar:", CurrencyFormatter.formatRupiah(transaction.payAmount), width))
        sb.appendLine(formatTwoColumns("Kembali:", CurrencyFormatter.formatRupiah(transaction.changeAmount), width))

        if (!transaction.notes.isNullOrEmpty()) {
            sb.appendLine("Ket: ${transaction.notes}")
        }

        sb.appendLine("=".repeat(width))
        if (profile.footerMessage.isNotEmpty()) {
            sb.appendLine(centerText(profile.footerMessage, width))
        }
        sb.appendLine(centerText("Powered by Kasir Celluler", width))
        sb.appendLine("\n\n")

        return sb.toString()
    }

    private fun centerText(text: String, width: Int): String {
        if (text.length >= width) return text.take(width)
        val padding = (width - text.length) / 2
        return " ".repeat(padding) + text
    }

    private fun formatTwoColumns(left: String, right: String, width: Int): String {
        val available = width - right.length
        if (left.length > available) {
            val truncatedLeft = left.take(available - 1)
            return truncatedLeft.padEnd(available) + right
        }
        return left.padEnd(available) + right
    }
}
