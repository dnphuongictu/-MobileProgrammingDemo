package vn.ictu.mobile.capstone

enum class MarketScenario {
    Home, Detail, Cart, Orders, SyncOffline, SyncDone;

    companion object {
        fun fromValue(value: String?): MarketScenario =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: Home
    }
}

data class MarketProduct(
    val id: Int,
    val remoteId: String,
    val name: String,
    val category: String,
    val price: Int,
    val rating: Double,
    val stock: Int
)

data class CartLine(
    val product: MarketProduct,
    val quantity: Int
) {
    val lineTotal: Int get() = product.price * quantity
}

enum class OrderSyncStatus(val label: String) {
    Pending("Chờ đồng bộ"),
    Synced("Đã đồng bộ")
}

data class MarketOrder(
    val localId: String,
    val remoteId: String?,
    val total: Int,
    val status: OrderSyncStatus,
    val createdAt: Long
)

data class MarketUiState(
    val loadingCatalog: Boolean = false,
    val syncingOrders: Boolean = false,
    val products: List<MarketProduct> = emptyList(),
    val cart: List<CartLine> = emptyList(),
    val orders: List<MarketOrder> = emptyList(),
    val selectedCategory: String = "Tất cả",
    val sourceLabel: String = "Room chưa có dữ liệu",
    val message: String = "Mở danh mục để tải dữ liệu",
    val errorMessage: String? = null
) {
    val categories: List<String>
        get() = listOf("Tất cả") + products.map { it.category }.distinct()

    val filteredProducts: List<MarketProduct>
        get() = if (selectedCategory == "Tất cả") products
        else products.filter { it.category == selectedCategory }

    val cartTotal: Int get() = cart.sumOf(CartLine::lineTotal)
    val pendingOrderCount: Int get() = orders.count { it.status == OrderSyncStatus.Pending }
}

fun addProductToCart(lines: List<CartLine>, product: MarketProduct): List<CartLine> {
    val current = lines.firstOrNull { it.product.id == product.id }
    if (current == null) return lines + CartLine(product, 1)
    return lines.map { line ->
        if (line.product.id == product.id) line.copy(quantity = line.quantity + 1) else line
    }
}

fun changeCartQuantity(lines: List<CartLine>, productId: Int, delta: Int): List<CartLine> =
    lines.mapNotNull { line ->
        if (line.product.id != productId) line
        else (line.quantity + delta).takeIf { it > 0 }?.let { line.copy(quantity = it) }
    }
