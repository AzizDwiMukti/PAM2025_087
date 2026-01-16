package com.example.toko_kita.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.toko_kita.data.db.DatabaseProvider
import com.example.toko_kita.data.entity.ProductEntity
import com.example.toko_kita.repository.ProductRepository
import com.example.toko_kita.repository.StockHistoryRepository
import com.example.toko_kita.ui.components.AppCard
import com.example.toko_kita.ui.components.PrimaryButton
import com.example.toko_kita.ui.components.SecondaryButton
import com.example.toko_kita.ui.components.StatCard
import com.example.toko_kita.ui.components.StockBarChart
import com.example.toko_kita.viewmodel.LoginViewModel
import com.example.toko_kita.viewmodel.ProductViewModel
import com.example.toko_kita.viewmodel.StockHistoryViewModel

@Composable
fun HomeScreen(loginVm: LoginViewModel) {
    var showProducts by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    // produk yang mau langsung diedit dari dashboard (klik low stock)
    var initialEditProduct by remember { mutableStateOf<ProductEntity?>(null) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val db = remember { DatabaseProvider.get(context) }

    val productRepo = remember { ProductRepository(db.productDao()) }
    val historyRepo = remember { StockHistoryRepository(db.stockHistoryDao()) }

    val productVm: ProductViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return ProductViewModel(productRepo, historyRepo) as T
            }
        }
    )

    // ---- Layar Riwayat ----
    if (showHistory) {
        val historyVm: StockHistoryViewModel = viewModel(
            factory = object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return StockHistoryViewModel(historyRepo) as T
                }
            }
        )

        val rows by historyVm.history.collectAsState()

        StockHistoryScreen(
            rows = rows,
            onBack = { showHistory = false }
        )
        return
    }

    // ---- Layar Produk ----
    if (showProducts) {
        ProductListScreen(
            vm = productVm,
            onBack = {
                showProducts = false
                showHistory = false
                initialEditProduct = null
            },
            initialEditProduct = initialEditProduct
        )
        return
    }

    // ---- Dashboard ----
    val lowStock by productVm.lowStock.collectAsState()
    val stats by productVm.dashboardStats.collectAsState()

    // ambil data produk untuk grafik (products stateflow = hasil search)
    // karena query default "", maka isinya semua produk
    val allProducts by productVm.products.collectAsState()
    val chartProducts = remember(allProducts) {
        allProducts.sortedByDescending { it.stock }.take(5)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text("Dashboard", style = MaterialTheme.typography.headlineSmall)

        Spacer(Modifier.height(16.dp))

        PrimaryButton(
            text = "Kelola Produk",
            onClick = {
                initialEditProduct = null
                showProducts = true
                showHistory = false
            }
        )

        Spacer(Modifier.height(10.dp))

        SecondaryButton(
            text = "Riwayat Stok",
            onClick = {
                showHistory = true
                showProducts = false
                initialEditProduct = null
            }
        )

        Spacer(Modifier.height(14.dp))

        // Ringkasan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                title = "Total Produk",
                value = stats.totalProducts.toString(),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Total Stok",
                value = stats.totalStock.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        // Grafik
        if (chartProducts.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            StockBarChart(
                products = chartProducts,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(16.dp))

        // Header stok menipis
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Stok Menipis", style = MaterialTheme.typography.titleMedium)

            if (lowStock.isNotEmpty()) {
                AssistChip(
                    onClick = { /* no-op */ },
                    label = { Text("${lowStock.size}") }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (lowStock.isEmpty()) {
            Text("✅ Semua stok aman.")
            Spacer(Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(lowStock, key = { it.id }) { p ->
                    LowStockCard(
                        p = p,
                        onClick = {
                            initialEditProduct = p
                            showProducts = true
                            showHistory = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        SecondaryButton(
            text = "Logout",
            onClick = loginVm::logout
        )
    }
}

@Composable
private fun LowStockCard(
    p: ProductEntity,
    onClick: () -> Unit
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = p.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text("SKU: ${p.sku}")
                Text("Stok: ${p.stock} (batas: ${p.lowStockThreshold})")
            }

            Spacer(Modifier.width(10.dp))

            AssistChip(
                onClick = { /* no-op */ },
                label = { Text("LOW") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Low Stock"
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    labelColor = MaterialTheme.colorScheme.onErrorContainer,
                    leadingIconContentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            )
        }
    }
}
