package com.example.toko_kita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kita.data.entity.StockHistoryEntity
import com.example.toko_kita.repository.StockHistoryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class StockHistoryViewModel(
    private val repo: StockHistoryRepository
) : ViewModel() {

    // ✅ Riwayat SEMUA produk (dashboard / menu riwayat)
    val history: StateFlow<List<StockHistoryEntity>> =
        repo.observeAll()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )

    // ✅ Riwayat PER PRODUK (dipakai di ProductListScreen)
    fun historyByProduct(productId: Long): StateFlow<List<StockHistoryEntity>> =
        repo.observeByProduct(productId)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )
}
