package com.example.ui.screens.pos

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.ProductEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionItemEntity
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.KasirViewModel
import com.example.utils.CurrencyFormatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    authViewModel: AuthViewModel,
    kasirViewModel: KasirViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authState by authViewModel.uiState.collectAsState()
    val cashierName = authState.currentUser?.name ?: "Kasir"

    val products by kasirViewModel.products.collectAsState()
    val categories by kasirViewModel.categories.collectAsState()
    val cartItems by kasirViewModel.cartItems.collectAsState()
    val customers by kasirViewModel.customers.collectAsState()
    val selectedCustomer by kasirViewModel.selectedCustomer.collectAsState()
    val discount by kasirViewModel.discount.collectAsState()
    val paymentMethod by kasirViewModel.paymentMethod.collectAsState()
    val payAmount by kasirViewModel.payAmount.collectAsState()
    val cartSubtotal by kasirViewModel.cartSubtotal.collectAsState()
    val cartTotal by kasirViewModel.cartTotal.collectAsState()
    val cartChange by kasirViewModel.cartChange.collectAsState()
    val posNotes by kasirViewModel.posNotes.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var showCartSheet by remember { mutableStateOf(false) }
    var showBarcodeScannerDialog by remember { mutableStateOf(false) }

    // Transaction Completed Receipt State
    var completedTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var completedItems by remember { mutableStateOf<List<TransactionItemEntity>>(emptyList()) }

    val filteredProducts = products.filter { p ->
        val matchesCategory = selectedCategoryId == null || p.categoryId == selectedCategoryId
        val matchesQuery = searchQuery.isBlank() ||
                p.name.contains(searchQuery, ignoreCase = true) ||
                p.barcode.contains(searchQuery, ignoreCase = true) ||
                p.sku.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesQuery
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kasir POS", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    // Barcode Scanner Action
                    IconButton(onClick = { showBarcodeScannerDialog = true }) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Barcode", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue)
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(
                    color = PrimaryBlue,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${cartItems.sumOf { it.qty }} Item di Keranjang",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                            Text(
                                text = CurrencyFormatter.formatRupiah(cartTotal),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }

                        Button(
                            onClick = { showCartSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("open_cart_button")
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = PrimaryBlue)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bayar", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari produk, barcode, atau SKU...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pos_search_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { showBarcodeScannerDialog = true },
                    modifier = Modifier
                        .size(52.dp)
                        .background(PrimaryBlue.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan", tint = PrimaryBlue)
                }
            }

            // Categories Filter Scrollable Tabs
            ScrollableTabRow(
                selectedTabIndex = if (selectedCategoryId == null) 0 else (categories.indexOfFirst { it.id == selectedCategoryId } + 1).coerceAtLeast(0),
                edgePadding = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedCategoryId == null,
                    onClick = { selectedCategoryId = null }
                ) {
                    Text("Semua (${products.size})", modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                }
                categories.forEach { cat ->
                    val count = products.count { it.categoryId == cat.id }
                    Tab(
                        selected = selectedCategoryId == cat.id,
                        onClick = { selectedCategoryId = cat.id }
                    ) {
                        Text("${cat.name} ($count)", modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Products Grid
            if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada produk ditemukan",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredProducts, key = { it.id }) { product ->
                        ProductPosCard(
                            product = product,
                            onAddToCart = {
                                kasirViewModel.addToCart(product)
                                Toast.makeText(context, "${product.name} ditambah", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }
    }

    // Barcode Scanner Modal Dialog
    if (showBarcodeScannerDialog) {
        var manualBarcode by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showBarcodeScannerDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = PrimaryBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Scan / Input Barcode")
                }
            },
            text = {
                Column {
                    Text(
                        "Gunakan kamera atau masukkan kode barcode produk:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = manualBarcode,
                        onValueChange = { manualBarcode = it },
                        label = { Text("Kode Barcode / SKU") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Contoh Barcode Cepat Demo:",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(products.take(4)) { p ->
                            OutlinedButton(
                                onClick = { manualBarcode = p.barcode },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(p.name.take(12) + "...", fontSize = 11.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val matched = products.find { it.barcode.equals(manualBarcode.trim(), ignoreCase = true) }
                        if (matched != null) {
                            kasirViewModel.addToCart(matched)
                            Toast.makeText(context, "Ditambahkan: ${matched.name}", Toast.LENGTH_SHORT).show()
                            showBarcodeScannerDialog = false
                        } else {
                            Toast.makeText(context, "Barcode $manualBarcode tidak ditemukan!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Cari & Tambah")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showBarcodeScannerDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Shopping Cart Bottom Sheet Modal
    if (showCartSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var customerMenuExpanded by remember { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Keranjang Transaksi",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = { kasirViewModel.clearCart() }) {
                        Icon(Icons.Default.Delete, contentDescription = "Kosongkan", tint = Color.Red)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Customer Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { customerMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pelanggan: ${selectedCustomer?.name ?: "Pelanggan Umum"}",
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    DropdownMenu(
                        expanded = customerMenuExpanded,
                        onDismissRequest = { customerMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Pelanggan Umum") },
                            onClick = {
                                kasirViewModel.setSelectedCustomer(null)
                                customerMenuExpanded = false
                            }
                        )
                        customers.forEach { cust ->
                            DropdownMenuItem(
                                text = { Text("${cust.name} (${cust.phone})") },
                                onClick = {
                                    kasirViewModel.setSelectedCustomer(cust)
                                    customerMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Items List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    items(cartItems) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.product.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(
                                    text = "@ ${CurrencyFormatter.formatRupiah(item.product.sellingPrice)}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { kasirViewModel.updateCartQty(item.product.id, -1) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Kurang", tint = PrimaryBlue)
                                }

                                Text(
                                    text = "${item.qty}",
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )

                                IconButton(
                                    onClick = { kasirViewModel.updateCartQty(item.product.id, 1) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Tambah", tint = PrimaryBlue)
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = CurrencyFormatter.formatRupiah(item.subtotal),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Payment Method Selector Tabs
                Text("Metode Pembayaran:", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val methods = listOf("Tunai", "QRIS", "Transfer", "E-Wallet")
                    items(methods) { method ->
                        val isSel = paymentMethod == method
                        Button(
                            onClick = { kasirViewModel.setPaymentMethod(method) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSel) PrimaryBlue else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(method, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Cash Pay Amount & Quick Buttons
                if (paymentMethod == "Tunai") {
                    OutlinedTextField(
                        value = if (payAmount == 0.0) "" else payAmount.toInt().toString(),
                        onValueChange = { input ->
                            val parsed = input.toDoubleOrNull() ?: 0.0
                            kasirViewModel.setPayAmount(parsed)
                        },
                        label = { Text("Uang Bayar (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val quickAmounts = listOf(cartTotal, 50000.0, 100000.0, 200000.0, 500000.0)
                        items(quickAmounts) { amt ->
                            OutlinedButton(
                                onClick = { kasirViewModel.setPayAmount(amt) },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    if (amt == cartTotal) "Uang Pas" else CurrencyFormatter.formatRupiah(amt),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Summary Calculation Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal:", fontSize = 12.sp)
                            Text(CurrencyFormatter.formatRupiah(cartSubtotal), fontSize = 12.sp)
                        }
                        if (discount > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Diskon:", fontSize = 12.sp, color = Color.Red)
                                Text("-${CurrencyFormatter.formatRupiah(discount)}", fontSize = 12.sp, color = Color.Red)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Harus Dibayar:", fontWeight = FontWeight.Bold)
                            Text(CurrencyFormatter.formatRupiah(cartTotal), fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                        if (paymentMethod == "Tunai") {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Kembalian:", fontWeight = FontWeight.SemiBold)
                                Text(CurrencyFormatter.formatRupiah(cartChange), fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Checkout Submit Button
                Button(
                    onClick = {
                        kasirViewModel.processCheckout(
                            cashierName = cashierName,
                            onSuccess = { tx, items ->
                                completedTransaction = tx
                                completedItems = items
                                showCartSheet = false
                            },
                            onError = { err ->
                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_checkout_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Selesaikan Transaksi", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }

    // Completed Transaction Receipt Dialog
    if (completedTransaction != null) {
        val tx = completedTransaction!!
        val storeProf by kasirViewModel.storeProfile.collectAsState()

        ReceiptDialog(
            profile = storeProf ?: com.example.data.local.entity.StoreProfileEntity(),
            transaction = tx,
            items = completedItems,
            onDismiss = { completedTransaction = null }
        )
    }
}

@Composable
fun ProductPosCard(
    product: ProductEntity,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAddToCart() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Surface(
                color = PrimaryBlue.copy(alpha = 0.08f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = product.categoryName.take(3).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue,
                        fontSize = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 2
            )

            Text(
                text = "Stok: ${product.stock}",
                fontSize = 11.sp,
                color = if (product.stock <= 5) Color.Red else Color.Gray
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CurrencyFormatter.formatRupiah(product.sellingPrice),
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue,
                    fontSize = 12.sp
                )

                IconButton(
                    onClick = onAddToCart,
                    modifier = Modifier
                        .size(28.dp)
                        .background(PrimaryBlue, CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
