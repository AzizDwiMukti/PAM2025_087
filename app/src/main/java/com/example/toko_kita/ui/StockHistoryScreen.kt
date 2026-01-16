package com.example.toko_kita.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.toko_kita.data.entity.StockHistoryEntity
import com.example.toko_kita.ui.components.AppCard
import com.example.toko_kita.ui.components.AppTopBar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistoryFilter { ALL, IN, OUT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockHistoryScreen(
    rows: List<StockHistoryEntity>,
    onBack: () -> Unit
) {
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }

    val filtered = remember(rows, filter) {
        when (filter) {
            HistoryFilter.ALL -> rows
            HistoryFilter.IN -> rows.filter { it.type == "IN" }
            HistoryFilter.OUT -> rows.filter { it.type == "OUT" }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Riwayat Stok",
                onBack = onBack
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {

            // ✅ FILTER CHIPS
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = filter == HistoryFilter.ALL,
                    onClick = { filter = HistoryFilter.ALL },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = filter == HistoryFilter.IN,
                    onClick = { filter = HistoryFilter.IN },
                    label = { Text("Masuk") }
                )
                FilterChip(
                    selected = filter == HistoryFilter.OUT,
                    onClick = { filter = HistoryFilter.OUT },
                    label = { Text("Keluar") }
                )
            }

            Spacer(Modifier.height(12.dp))

            if (filtered.isEmpty()) {
                Text("Tidak ada data untuk filter ini.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { r ->
                        HistoryRow(r)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(r: StockHistoryEntity) {
    val sdf = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")) }
    val timeText = remember(r.createdAt) { sdf.format(Date(r.createdAt)) }

    val isIn = r.type == "IN"
    val typeText = if (isIn) "Masuk" else "Keluar"
    val sign = if (isIn) "+" else "-"

    AppCard {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = r.productName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text("SKU: ${r.productSku}")

            Spacer(Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { /* no-op */ },
                    label = { Text(typeText) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (isIn)
                            MaterialTheme.colorScheme.secondaryContainer
                        else
                            MaterialTheme.colorScheme.errorContainer,
                        labelColor = if (isIn)
                            MaterialTheme.colorScheme.onSecondaryContainer
                        else
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                )
                Text("Qty: $sign${r.qty}")
            }

            Spacer(Modifier.height(6.dp))
            Text("Waktu: $timeText")
        }
    }
}
