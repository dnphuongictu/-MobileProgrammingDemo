package vn.ictu.mobile.capstone

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class MarketRepositoryTest {
    private lateinit var database: MarketDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MarketDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun refreshCreateAndSync_movesOneOrderAcrossRealRoomBoundaries() = runBlocking {
        val repository = MarketRepository(
            database = database,
            api = FakeMarketApi(),
            now = { 1_700_000_000L },
            orderId = { "local-fixed" }
        )
        repository.refreshProducts()
        repository.addToCart(1)
        repository.addToCart(1)
        val localId = repository.createLocalOrder()
        assertEquals("local-fixed", localId)
        assertEquals(840_000, repository.observeOrders().first().single().total)
        assertEquals(OrderSyncStatus.Pending, repository.observeOrders().first().single().status)
        assertEquals(emptyList<CartLine>(), repository.observeCart().first())
        val report = repository.syncPendingOrders()
        val synced = repository.observeOrders().first().single()
        assertEquals(SyncReport(1, 0), report)
        assertEquals(OrderSyncStatus.Synced, synced.status)
        assertEquals("ICTU-API-001", synced.remoteId)
    }
}

private class FakeMarketApi : MarketApi {
    override suspend fun getProducts(): List<MarketProductDto> = listOf(
        MarketProductDto(1, "kit", "Bộ kit Android", "Thiết bị", 420_000, 4.8, 12)
    )

    override suspend fun getProduct(id: Int): MarketProductDto = getProducts().first { it.id == id }

    override suspend fun createOrder(request: CreateOrderRequest): MarketOrderDto = MarketOrderDto(
        id = "ICTU-API-001",
        clientOrderId = request.clientOrderId,
        items = request.items.map {
            OrderLineDto(it.productId, "Bộ kit Android", it.quantity, 420_000, 420_000 * it.quantity)
        },
        total = request.items.sumOf { 420_000 * it.quantity },
        status = "Đã đồng bộ"
    )
}
