package vn.ictu.mobile.capstone

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

data class SyncReport(val synced: Int, val failed: Int)

interface MarketRepositoryContract {
    fun observeProducts(): Flow<List<MarketProduct>>
    fun observeCart(): Flow<List<CartLine>>
    fun observeOrders(): Flow<List<MarketOrder>>
    suspend fun hasCachedProducts(): Boolean
    suspend fun refreshProducts()
    suspend fun addToCart(productId: Int)
    suspend fun changeQuantity(productId: Int, delta: Int)
    suspend fun createLocalOrder(): String?
    suspend fun syncPendingOrders(): SyncReport
}

class MarketRepository(
    private val database: MarketDatabase,
    private val api: MarketApi,
    private val now: () -> Long = System::currentTimeMillis,
    private val orderId: () -> String = { "local-${UUID.randomUUID()}" }
) : MarketRepositoryContract {
    private val dao = database.marketDao()

    override fun observeProducts(): Flow<List<MarketProduct>> =
        dao.observeProducts().map { products -> products.map(ProductEntity::toModel) }

    override fun observeCart(): Flow<List<CartLine>> =
        dao.observeCart().map { lines -> lines.map(CartLineRecord::toModel) }

    override fun observeOrders(): Flow<List<MarketOrder>> =
        dao.observeOrders().map { orders -> orders.map(OrderEntity::toModel) }

    override suspend fun hasCachedProducts(): Boolean = dao.getProducts().isNotEmpty()

    override suspend fun refreshProducts() {
        val products = api.getProducts().map(MarketProductDto::toEntity)
        dao.upsertProducts(products)
    }

    override suspend fun addToCart(productId: Int) {
        requireNotNull(dao.getProduct(productId)) { "Sản phẩm không tồn tại trong Room" }
        val current = dao.getCartLine(productId)
        dao.upsertCartLine(CartLineEntity(productId, (current?.quantity ?: 0) + 1))
    }

    override suspend fun changeQuantity(productId: Int, delta: Int) {
        val current = dao.getCartLine(productId) ?: return
        val quantity = current.quantity + delta
        if (quantity <= 0) dao.deleteCartLine(productId)
        else dao.upsertCartLine(current.copy(quantity = quantity))
    }

    override suspend fun createLocalOrder(): String? = database.withTransaction {
        val cart = dao.getCart()
        if (cart.isEmpty()) return@withTransaction null
        val localId = orderId()
        dao.insertOrder(
            OrderEntity(
                localId = localId,
                remoteId = null,
                total = cart.sumOf { it.price * it.quantity },
                status = OrderSyncStatus.Pending.name,
                createdAt = now()
            )
        )
        dao.insertOrderLines(
            cart.map {
                OrderLineEntity(
                    localOrderId = localId,
                    productId = it.productId,
                    productName = it.name,
                    quantity = it.quantity,
                    unitPrice = it.price
                )
            }
        )
        dao.clearCart()
        localId
    }

    override suspend fun syncPendingOrders(): SyncReport {
        var synced = 0
        var failed = 0
        dao.getOrdersByStatus(OrderSyncStatus.Pending.name).forEach { order ->
            val lines = dao.getOrderLines(order.localId)
            runCatching {
                api.createOrder(
                    CreateOrderRequest(
                        clientOrderId = order.localId,
                        items = lines.map { CreateOrderItemRequest(it.productId, it.quantity) }
                    )
                )
            }.onSuccess { remote ->
                val changed = dao.markOrderSynced(
                    localId = order.localId,
                    remoteId = remote.id,
                    status = OrderSyncStatus.Synced.name
                )
                if (changed == 1) synced++ else failed++
            }.onFailure {
                failed++
            }
        }
        return SyncReport(synced, failed)
    }
}

private fun ProductEntity.toModel() = MarketProduct(id, remoteId, name, category, price, rating, stock)
private fun CartLineRecord.toModel() = CartLine(
    MarketProduct(productId, remoteId, name, category, price, rating, stock),
    quantity
)
private fun OrderEntity.toModel() = MarketOrder(
    localId = localId,
    remoteId = remoteId,
    total = total,
    status = OrderSyncStatus.valueOf(status),
    createdAt = createdAt
)
private fun MarketProductDto.toEntity() = ProductEntity(id, remoteId, name, category, price, rating, stock)
