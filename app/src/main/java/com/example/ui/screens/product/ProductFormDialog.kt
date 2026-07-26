package com.example.ui.screens.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.ProductEntity
import com.example.ui.theme.PrimaryBlue
import com.example.util.SecurityUtils

@Composable
fun ProductFormDialog(
    initialProduct: ProductEntity?,
    categories: List<CategoryEntity>,
    onSave: (ProductEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var barcode by remember { mutableStateOf(initialProduct?.barcode ?: "") }
    var sku by remember { mutableStateOf(initialProduct?.sku ?: "") }
    var costPrice by remember { mutableStateOf(initialProduct?.costPrice?.toInt()?.toString() ?: "0") }
    var sellingPrice by remember { mutableStateOf(initialProduct?.sellingPrice?.toInt()?.toString() ?: "0") }
    var stock by remember { mutableStateOf(initialProduct?.stock?.toString() ?: "10") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var selectedCategory by remember {
        mutableStateOf(categories.find { it.id == initialProduct?.categoryId } ?: categories.firstOrNull())
    }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialProduct == null) "Tambah Produk Baru" else "Edit Produk")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Produk / Service") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = barcode,
                        onValueChange = { barcode = it },
                        label = { Text("Barcode") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { barcode = "899" + System.currentTimeMillis().toString().takeLast(9) },
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Auto Gen", tint = PrimaryBlue)
                    }
                }

                OutlinedTextField(
                    value = sku,
                    onValueChange = { sku = it },
                    label = { Text("SKU / Kode Barang") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { categoryDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Kategori: ${selectedCategory?.name ?: "Pilih Kategori"}")
                    }

                    DropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    selectedCategory = cat
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = costPrice,
                    onValueChange = { costPrice = it },
                    label = { Text("Harga Modal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = sellingPrice,
                    onValueChange = { sellingPrice = it },
                    label = { Text("Harga Jual (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = stock,
                    onValueChange = { stock = it },
                    label = { Text("Stok Awal") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = SecurityUtils.sanitizeInput(name)
                    val parsedCost = SecurityUtils.validateAmount(costPrice)
                    val parsedSell = SecurityUtils.validateAmount(sellingPrice)
                    val parsedStock = stock.trim().toIntOrNull()

                    if (cleanName.isBlank()) {
                        errorMessage = "Nama produk tidak boleh kosong!"
                        return@Button
                    }
                    if (selectedCategory == null) {
                        errorMessage = "Pilih kategori terlebih dahulu!"
                        return@Button
                    }
                    if (parsedCost == null) {
                        errorMessage = "Harga modal tidak valid (harus angka >= 0)!"
                        return@Button
                    }
                    if (parsedSell == null) {
                        errorMessage = "Harga jual tidak valid (harus angka >= 0)!"
                        return@Button
                    }
                    if (parsedStock == null || parsedStock < 0) {
                        errorMessage = "Jumlah stok tidak valid (harus angka >= 0)!"
                        return@Button
                    }

                    val product = ProductEntity(
                        id = initialProduct?.id ?: 0,
                        name = cleanName,
                        barcode = SecurityUtils.sanitizeInput(barcode).ifBlank { "899" + System.currentTimeMillis().toString().takeLast(9) },
                        sku = SecurityUtils.sanitizeInput(sku).ifBlank { "SKU-" + System.currentTimeMillis().toString().takeLast(6) },
                        categoryId = selectedCategory!!.id,
                        categoryName = selectedCategory!!.name,
                        costPrice = parsedCost,
                        sellingPrice = parsedSell,
                        stock = parsedStock
                    )
                    onSave(product)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
