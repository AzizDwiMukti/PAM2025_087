package com.example.toko_kita.repository

import com.example.toko_kita.data.dao.StockHistoryDao
import com.example.toko_kita.data.entity.StockHistoryEntity
import kotlinx.coroutines.flow.Flow

class StockHistoryRepository(private val dao: StockHistoryDao) {
    fun observeAll(): Flow<List<StockHistoryEntity>> = dao.observeAll()
    fun observeByProduct(productId: Long): Flow<List<StockHistoryEntity>> = dao.observeByProduct(productId)
    suspend fun insert(row: StockHistoryEntity): Long = dao.insert(row)
}
