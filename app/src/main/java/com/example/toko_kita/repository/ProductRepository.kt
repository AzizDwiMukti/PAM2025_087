package com.example.toko_kita.repository

import com.example.toko_kita.data.dao.ProductDao
import com.example.toko_kita.data.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

class ProductRepository(private val dao: ProductDao) {

    fun observeAll(): Flow<List<ProductEntity>> =
        dao.observeAll()

    fun observeSearch(q: String): Flow<List<ProductEntity>> =
        dao.observeSearch(q)

    suspend fun insert(product: ProductEntity): Long =
        dao.insert(product)

    suspend fun update(product: ProductEntity) =
        dao.update(product)

    suspend fun delete(product: ProductEntity) =
        dao.delete(product)

    suspend fun getById(id: Long): ProductEntity? =
        dao.getById(id)

    suspend fun getBySku(sku: String): ProductEntity? =
        dao.getBySku(sku)

    suspend fun existsBySku(sku: String, excludeId: Long = 0): Boolean =
        dao.existsBySku(sku, excludeId)

    // ✅ stok masuk/keluar (delta bisa + / -)
    suspend fun addStock(productId: Long, delta: Int, updatedAt: Long): Int =
        dao.addStock(productId, delta, updatedAt)

    // ✅ stok keluar aman (tidak bisa minus)
    suspend fun reduceStockIfEnough(productId: Long, qty: Int, updatedAt: Long): Int =
        dao.reduceStockIfEnough(productId, qty, updatedAt)

    // (opsional) dashboard stok menipis
    fun observeLowStock(): Flow<List<ProductEntity>> =
        dao.observeLowStock()
}
