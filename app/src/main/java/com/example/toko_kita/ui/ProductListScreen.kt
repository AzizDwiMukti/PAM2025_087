package com.example.toko_kita.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.toko_kita.data.db.DatabaseProvider
import com.example.toko_kita.data.entity.ProductEntity
import com.example.toko_kita.repository.StockHistoryRepository
import com.example.toko_kita.viewmodel.ProductFormState
import com.example.toko_kita.viewmodel.ProductViewModel
import com.example.toko_kita.viewmodel.StockHistoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    vm: ProductViewModel,
    onBack: () -> Unit,
    initialEditProduct: ProductEntity? = null
) {
    val query by vm.query.collectAsState()
    val products by vm.products.collectAsState()
    val form by vm.form.collectAsState()

    var showFormDialog by remember { mutableStateOf(false) }

    // ✅ untuk stok masuk/keluar
    var stockInProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var stockOutProduct by remember { mutableStateOf<ProductEntity?>(null) }

    // ✅ feedback saat stok keluar gagal
    var stockError by remember { mutableStateOf<String?>(null) }

    // ✅ buka riwayat per produk
    var historyProduct by remember { mutableStateOf<ProductEntity?>(null) }

    // ✅ AUTO OPEN EDIT dari dashboard low stock
    LaunchedEffect(initialEditProduct?.id) {
        if (initialEditProduct != null) {
            vm.setQuery(initialEditProduct.sku)
            vm.openEdit(initialEditProduct)
            showFormDialog = true
        }
    }

    // ✅ kalau lagi buka riwayat produk, tampilkan screen riwayat & return
    if (historyProduct != null) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val db = remember { DatabaseProvider.get(context) }
        val historyRepo = remember { StockHistoryRepository(db.stockHistoryDao()) }

        val historyVm: StockHistoryViewModel = viewModel(factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return StockHistoryViewModel(historyRepo) as T
            }
        })

        val rows by historyVm.historyByProduct(historyProduct!!.id).collectAsState()

        StockHistoryScreen(
            rows = rows,
            onBack = { historyProduct = null }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Produk") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = {
                    TextButton(onClick = {
                        vm.openAdd()
                        showFormDialog = true
                    }) { Text("Tambah") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = vm::setQuery,
                label = { Text("Cari nama / SKU") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            if (stockError != null) {
                Text(
                    text = stockError!!,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
            }

            if (products.isEmpty()) {
                Text("Belum ada produk. Klik 'Tambah' untuk menambahkan.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(products, key = { it.id }) { p ->
                        ProductRow(
                            product = p,
                            onEdit = {
                                vm.openEdit(p)
                                showFormDialog = true
                            },
                            onDelete = { vm.delete(p) },
                            onStockIn = {
                                stockError = null
                                stockInProduct = p
                            },
                            onStockOut = {
                                stockError = null
                                stockOutProduct = p
                            },
                            onHistory = {
                                historyProduct = p
                            }
                        )
                    }
                }
            }
        }
    }

    // ---------- Dialog Add/Edit Produk ----------
    if (showFormDialog) {
        ProductFormDialog(
            title = if (form.id == 0L) "Tambah Produk" else "Edit Produk",
            form = form,
            onDismiss = { showFormDialog = false },
            onSkuChange = vm::setSku,
            onBarcodeChange = vm::setBarcode,
            onNameChange = vm::setName,
            onCategoryChange = vm::setCategory,
            onPriceChange = vm::setPriceText,
            onStockChange = vm::setStockText,
            onLowStockChange = vm::setLowStockText,
            onSave = { vm.save { showFormDialog = false } }
        )
    }

    // ---------- Dialog Stok Masuk ----------
    if (stockInProduct != null) {
        StockTransactionDialog(
            title = "Stok Masuk",
            onDismiss = { stockInProduct = null },
            onConfirm = { qty: Int ->
                val p = stockInProduct!!
                vm.addStock(p, qty) { ok: Boolean ->
                    if (!ok) stockError = "Gagal menambah stok."
                    stockInProduct = null
                }
            }
        )
    }

    // ---------- Dialog Stok Keluar ----------
    if (stockOutProduct != null) {
        StockTransactionDialog(
            title = "Stok Keluar",
            onDismiss = { stockOutProduct = null },
            onConfirm = { qty: Int ->
                val p = stockOutProduct!!
                vm.reduceStock(p, qty) { ok: Boolean ->
                    if (!ok) stockError = "Stok tidak cukup atau gagal mengurangi stok."
                    stockOutProduct = null
                }
            }
        )
    }
}

@Composable
private fun ProductRow(
    product: ProductEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStockIn: () -> Unit,
    onStockOut: () -> Unit,
    onHistory: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text("SKU: ${product.sku}")
            Text("Stok: ${product.stock} • Harga: Rp${product.price}")

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onStockIn, modifier = Modifier.weight(1f)) {
                    Text("+ Stok")
                }
                OutlinedButton(onClick = onStockOut, modifier = Modifier.weight(1f)) {
                    Text("- Stok")
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onHistory) { Text("Riwayat") }
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun ProductFormDialog(
    title: String,
    form: ProductFormState,
    onDismiss: () -> Unit,
    onSkuChange: (String) -> Unit,
    onBarcodeChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onStockChange: (String) -> Unit,
    onLowStockChange: (String) -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = form.sku,
                    onValueChange = onSkuChange,
                    label = { Text("SKU*") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.barcode,
                    onValueChange = onBarcodeChange,
                    label = { Text("Barcode") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.name,
                    onValueChange = onNameChange,
                    label = { Text("Nama*") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.category,
                    onValueChange = onCategoryChange,
                    label = { Text("Kategori") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.priceText,
                    onValueChange = onPriceChange,
                    label = { Text("Harga (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.stockText,
                    onValueChange = onStockChange,
                    label = { Text("Stok") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.lowStockText,
                    onValueChange = onLowStockChange,
                    label = { Text("Batas stok rendah") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (form.error != null) {
                    Text(form.error, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = !form.isSaving) {
                Text(if (form.isSaving) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
