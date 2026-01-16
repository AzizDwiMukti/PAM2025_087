package com.example.toko_kita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kita.data.entity.ProductEntity
import com.example.toko_kita.data.entity.StockHistoryEntity
import com.example.toko_kita.repository.ProductRepository
import com.example.toko_kita.repository.StockHistoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProductFormState(
    val id: Long = 0,
    val sku: String = "",
    val barcode: String = "",
    val name: String = "",
    val category: String = "",
    val priceText: String = "0",
    val stockText: String = "0",
    val lowStockText: String = "5",
    val error: String? = null,
    val isSaving: Boolean = false
)

// ✅ Dashboard ringkasan
data class DashboardStats(
    val totalProducts: Int = 0,
    val totalStock: Int = 0
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class ProductViewModel(
    private val repo: ProductRepository,
    private val historyRepo: StockHistoryRepository
) : ViewModel() {

    // ---------- List + Search ----------
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val products: StateFlow<List<ProductEntity>> =
        _query
            .debounce(250)
            .distinctUntilChanged()
            .flatMapLatest { q ->
                if (q.isBlank()) repo.observeAll() else repo.observeSearch(q)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setQuery(v: String) { _query.value = v }

    // ✅ Dashboard: stok menipis
    val lowStock: StateFlow<List<ProductEntity>> =
        repo.observeLowStock()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ✅ Dashboard: total produk + total stok
    val dashboardStats: StateFlow<DashboardStats> =
        repo.observeAll()
            .map { list ->
                DashboardStats(
                    totalProducts = list.size,
                    totalStock = list.sumOf { it.stock }
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    // ---------- Form ----------
    private val _form = MutableStateFlow(ProductFormState())
    val form: StateFlow<ProductFormState> = _form.asStateFlow()

    fun openAdd() {
        _form.value = ProductFormState()
    }

    fun openEdit(p: ProductEntity) {
        _form.value = ProductFormState(
            id = p.id,
            sku = p.sku,
            barcode = p.barcode.orEmpty(),
            name = p.name,
            category = p.category.orEmpty(),
            priceText = p.price.toString(),
            stockText = p.stock.toString(),
            lowStockText = p.lowStockThreshold.toString()
        )
    }

    fun setSku(v: String) { _form.value = _form.value.copy(sku = v, error = null) }
    fun setBarcode(v: String) { _form.value = _form.value.copy(barcode = v, error = null) }
    fun setName(v: String) { _form.value = _form.value.copy(name = v, error = null) }
    fun setCategory(v: String) { _form.value = _form.value.copy(category = v, error = null) }
    fun setPriceText(v: String) { _form.value = _form.value.copy(priceText = v, error = null) }
    fun setStockText(v: String) { _form.value = _form.value.copy(stockText = v, error = null) }
    fun setLowStockText(v: String) { _form.value = _form.value.copy(lowStockText = v, error = null) }

    fun save(onSuccess: () -> Unit) {
        val s = form.value

        val sku = s.sku.trim()
        val name = s.name.trim()
        val barcode = s.barcode.trim().ifBlank { null }
        val category = s.category.trim().ifBlank { null }

        val price = s.priceText.toLongOrNull()
        val stock = s.stockText.toIntOrNull()
        val low = s.lowStockText.toIntOrNull()

        if (sku.isBlank()) {
            _form.value = s.copy(error = "SKU wajib diisi.")
            return
        }
        if (name.isBlank()) {
            _form.value = s.copy(error = "Nama produk wajib diisi.")
            return
        }
        if (price == null || price < 0) {
            _form.value = s.copy(error = "Harga harus angka >= 0.")
            return
        }
        if (stock == null || stock < 0) {
            _form.value = s.copy(error = "Stok harus angka >= 0.")
            return
        }
        if (low == null || low < 0) {
            _form.value = s.copy(error = "Batas stok rendah harus angka >= 0.")
            return
        }

        viewModelScope.launch {
            _form.value = s.copy(isSaving = true, error = null)

            val skuUsed = repo.existsBySku(sku, excludeId = s.id)
            if (skuUsed) {
                _form.value = _form.value.copy(
                    isSaving = false,
                    error = "SKU sudah dipakai produk lain."
                )
                return@launch
            }

            val now = System.currentTimeMillis()

            val existingById = if (s.id != 0L) repo.getById(s.id) else null
            val createdAt = existingById?.createdAt ?: now

            val entity = ProductEntity(
                id = s.id,
                sku = sku,
                barcode = barcode,
                name = name,
                category = category,
                price = price,
                stock = stock,
                lowStockThreshold = low,
                photoUri = null,
                createdAt = createdAt,
                updatedAt = now
            )

            if (s.id == 0L) repo.insert(entity) else repo.update(entity)

            _form.value = _form.value.copy(isSaving = false)
            onSuccess()
        }
    }

    fun delete(product: ProductEntity) {
        viewModelScope.launch { repo.delete(product) }
    }

    // ---------- Stock Transaction (dengan riwayat) ----------
    fun addStock(product: ProductEntity, qty: Int, onResult: (Boolean) -> Unit = {}) {
        if (qty <= 0) { onResult(false); return }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val rows = repo.addStock(
                productId = product.id,
                delta = qty,
                updatedAt = now
            )

            if (rows > 0) {
                historyRepo.insert(
                    StockHistoryEntity(
                        productId = product.id,
                        productSku = product.sku,
                        productName = product.name,
                        type = "IN",
                        qty = qty,
                        createdAt = now
                    )
                )
            }

            onResult(rows > 0)
        }
    }

    fun reduceStock(product: ProductEntity, qty: Int, onResult: (Boolean) -> Unit = {}) {
        if (qty <= 0) { onResult(false); return }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val rows = repo.reduceStockIfEnough(
                productId = product.id,
                qty = qty,
                updatedAt = now
            )

            if (rows > 0) {
                historyRepo.insert(
                    StockHistoryEntity(
                        productId = product.id,
                        productSku = product.sku,
                        productName = product.name,
                        type = "OUT",
                        qty = qty,
                        createdAt = now
                    )
                )
            }

            onResult(rows > 0)
        }
    }
}
