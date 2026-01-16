package com.example.toko_kita.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.toko_kita.data.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(product: ProductEntity): Long

    @Update
    suspend fun update(product: ProductEntity)

    @Delete
    suspend fun delete(product: ProductEntity)

    @Query("SELECT * FROM products ORDER BY name ASC")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE sku = :sku LIMIT 1")
    suspend fun getBySku(sku: String): ProductEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM products WHERE sku = :sku AND id != :excludeId)")
    suspend fun existsBySku(sku: String, excludeId: Long = 0): Boolean

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): ProductEntity?

    @Query("""
        SELECT * FROM products
        WHERE name LIKE '%' || :q || '%'
           OR sku LIKE '%' || :q || '%'
        ORDER BY name ASC
    """)
    fun observeSearch(q: String): Flow<List<ProductEntity>>

    @Query("""
        SELECT * FROM products
        WHERE stock <= lowStockThreshold
        ORDER BY stock ASC, name ASC
    """)
    fun observeLowStock(): Flow<List<ProductEntity>>

    /**
     * ✅ Tambah/Kurang stok (delta bisa + atau -).
     * updatedAt dikirim dari repo/viewmodel agar tidak ada default value di DAO.
     * Return: jumlah row yang ke-update (0 = gagal / id tidak ada)
     */
    @Query("""
        UPDATE products
        SET stock = stock + :delta,
            updatedAt = :updatedAt
        WHERE id = :productId
    """)
    suspend fun addStock(productId: Long, delta: Int, updatedAt: Long): Int

    /**
     * ✅ Aman untuk stok keluar: hanya mengurangi stok jika stok cukup.
     * Return 1 jika sukses, 0 jika stok tidak cukup / id tidak ada.
     */
    @Query("""
        UPDATE products
        SET stock = stock - :qty,
            updatedAt = :updatedAt
        WHERE id = :productId
          AND stock >= :qty
    """)
    suspend fun reduceStockIfEnough(productId: Long, qty: Int, updatedAt: Long): Int
}
