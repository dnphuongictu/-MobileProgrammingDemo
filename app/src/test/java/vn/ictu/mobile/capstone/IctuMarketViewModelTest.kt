package vn.ictu.mobile.capstone

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class IctuMarketViewModelTest {
    @get:Rule
    val mainDispatcherRule = MarketMainDispatcherRule()

    private lateinit var repository: FakeMarketRepository

    @Before
    fun setUp() {
        repository = FakeMarketRepository()
    }

    @Test
    fun initialRefresh_writesApiProductsThenExposesRoomState() = runTest {
        val viewModel = IctuMarketViewModel(repository)
        advanceUntilIdle()
        assertEquals(3, viewModel.uiState.value.products.size)
        assertEquals("API → Room", viewModel.uiState.value.sourceLabel)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun refreshFailure_keepsRoomCacheAndReportsOfflineState() = runTest {
        repository.products.value = sampleProducts()
        repository.refreshFailure = true
        val viewModel = IctuMarketViewModel(repository)
        advanceUntilIdle()
        assertEquals(3, viewModel.uiState.value.products.size)
        assertEquals("Room cache", viewModel.uiState.value.sourceLabel)
        assertEquals("Đang ngoại tuyến hoặc API không phản hồi", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun createThenSync_updatesOnlyPendingOrderThroughRepository() = runTest {
        val viewModel = IctuMarketViewModel(repository)
        advanceUntilIdle()
        repository.cart.value = listOf(CartLine(sampleProducts().first(), 1))
        viewModel.createOrder()
        advanceUntilIdle()
        viewModel.syncPendingOrders()
        advanceUntilIdle()
        assertEquals(1, repository.createCalls)
        assertEquals(1, repository.syncCalls)
        assertEquals(0, viewModel.uiState.value.pendingOrderCount)
        assertEquals(1, viewModel.uiState.value.orders.count { it.status == OrderSyncStatus.Synced })
    }
}

private fun sampleProducts() = listOf(
    MarketProduct(1, "kit", "Bộ kit Android", "Thiết bị", 420_000, 4.8, 12),
    MarketProduct(2, "book", "Giáo trình Compose", "Sách", 180_000, 4.7, 30),
    MarketProduct(3, "headset", "Tai nghe", "Phụ kiện", 350_000, 4.6, 8)
)

private class FakeMarketRepository : MarketRepositoryContract {
    val products = MutableStateFlow<List<MarketProduct>>(emptyList())
    val cart = MutableStateFlow<List<CartLine>>(emptyList())
    val orders = MutableStateFlow<List<MarketOrder>>(emptyList())
    var refreshFailure = false
    var createCalls = 0
    var syncCalls = 0

    override fun observeProducts(): Flow<List<MarketProduct>> = products
    override fun observeCart(): Flow<List<CartLine>> = cart
    override fun observeOrders(): Flow<List<MarketOrder>> = orders
    override suspend fun hasCachedProducts(): Boolean = products.value.isNotEmpty()

    override suspend fun refreshProducts() {
        if (refreshFailure) error("offline")
        products.value = sampleProducts()
    }

    override suspend fun addToCart(productId: Int) {
        cart.value = addProductToCart(cart.value, products.value.first { it.id == productId })
    }

    override suspend fun changeQuantity(productId: Int, delta: Int) {
        cart.value = changeCartQuantity(cart.value, productId, delta)
    }

    override suspend fun createLocalOrder(): String? {
        createCalls++
        if (cart.value.isEmpty()) return null
        val order = MarketOrder("local-test", null, cart.value.sumOf(CartLine::lineTotal), OrderSyncStatus.Pending, 1)
        orders.value = orders.value + order
        cart.value = emptyList()
        return order.localId
    }

    override suspend fun syncPendingOrders(): SyncReport {
        syncCalls++
        val pending = orders.value.count { it.status == OrderSyncStatus.Pending }
        orders.value = orders.value.map {
            if (it.status == OrderSyncStatus.Pending) it.copy(remoteId = "ICTU-API-001", status = OrderSyncStatus.Synced) else it
        }
        return SyncReport(pending, 0)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MarketMainDispatcherRule(
    private val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
