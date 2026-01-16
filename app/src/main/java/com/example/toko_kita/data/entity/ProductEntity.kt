package com.example.toko_kita.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    indices = [
        Index(value = ["sku"], unique = true),
        Index(value = ["name"])
    ]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sku: String,                 // kode barang unik
    val barcode: String? = null,     // opsional
    val name: String,
    val category: String? = null,
    val price: Long = 0,             // simpan rupiah sebagai integer
    val stock: Int = 0,
    val lowStockThreshold: Int = 5,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
