package com.example.toko_kita.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.toko_kita.data.entity.StockHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockHistoryDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(row: StockHistoryEntity): Long

    @Query("SELECT * FROM stock_history ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<StockHistoryEntity>>

    @Query("SELECT * FROM stock_history WHERE productId = :productId ORDER BY createdAt DESC")
    fun observeByProduct(productId: Long): Flow<List<StockHistoryEntity>>
}
