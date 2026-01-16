package com.example.toko_kita.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_history",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("productId"), Index("createdAt")]
)
data class StockHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productSku: String,
    val productName: String,
    val type: String,            // "IN" atau "OUT"
    val qty: Int,
    val note: String? = null,    // opsional
    val createdAt: Long = System.currentTimeMillis()
)
