package com.example.toko_kita.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.toko_kita.data.entity.ProductEntity
import kotlin.math.max


@Composable
fun StockBarChart(
    products: List<ProductEntity>,
    modifier: Modifier = Modifier
) {
    if (products.isEmpty()) return

    val maxStock = remember(products) { max(1, products.maxOf { it.stock }) }

    Column(modifier = modifier) {
        Text("Grafik Stok (Top 5)", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val count = products.size
            val space = 12.dp.toPx()
            val totalSpace = space * (count + 1)
            val barWidth = ((size.width - totalSpace) / count).coerceAtLeast(8.dp.toPx())
            val chartHeight = size.height

            products.forEachIndexed { i, p ->
                val ratio = p.stock.toFloat() / maxStock.toFloat()
                val barHeight = ratio * chartHeight

                val x = space + i * (barWidth + space)
                val y = chartHeight - barHeight

                val isLow = p.stock <= p.lowStockThreshold

                drawRect(
                    color = if (isLow) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight)
                )
            }
        }
    }
}
