package com.example.toko_kita.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.toko_kita.data.dao.ProductDao
import com.example.toko_kita.data.dao.StockHistoryDao
import com.example.toko_kita.data.dao.UserDao
import com.example.toko_kita.data.entity.ProductEntity
import com.example.toko_kita.data.entity.StockHistoryEntity
import com.example.toko_kita.data.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        ProductEntity::class,
        StockHistoryEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun stockHistoryDao(): StockHistoryDao
}
