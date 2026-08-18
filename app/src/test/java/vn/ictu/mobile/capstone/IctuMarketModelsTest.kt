package vn.ictu.mobile.capstone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IctuMarketModelsTest {
    private val kit = MarketProduct(1, "kit", "Bộ kit Android", "Thiết bị", 420_000, 4.8, 12)
    private val book = MarketProduct(2, "book", "Giáo trình Compose", "Sách", 180_000, 4.7, 30)

    @Test
    fun addSameProduct_increasesQuantityWithoutCreatingAnotherLine() {
        val once = addProductToCart(emptyList(), kit)
        val twice = addProductToCart(once, kit)
        assertEquals(1, twice.size)
        assertEquals(2, twice.single().quantity)
        assertEquals(840_000, twice.single().lineTotal)
    }

    @Test
    fun changeQuantity_removesLineAtZeroAndKeepsOtherProducts() {
        val changed = changeCartQuantity(
            listOf(CartLine(kit, 1), CartLine(book, 2)),
            productId = 1,
            delta = -1
        )
        assertEquals(listOf(2), changed.map { it.product.id })
        assertEquals(360_000, changed.single().lineTotal)
    }

    @Test
    fun uiStateDerivesFilterTotalAndPendingCountFromSourceLists() {
        val state = MarketUiState(
            products = listOf(kit, book),
            cart = listOf(CartLine(kit, 2), CartLine(book, 1)),
            orders = listOf(
                MarketOrder("local-1", null, 100, OrderSyncStatus.Pending, 1),
                MarketOrder("local-2", "remote-2", 200, OrderSyncStatus.Synced, 2)
            ),
            selectedCategory = "Sách"
        )
        assertEquals(listOf("Tất cả", "Thiết bị", "Sách"), state.categories)
        assertEquals(listOf(2), state.filteredProducts.map { it.id })
        assertEquals(1_020_000, state.cartTotal)
        assertEquals(1, state.pendingOrderCount)
    }

    @Test
    fun captureScenariosAreParsedPredictably() {
        assertEquals(MarketScenario.SyncOffline, MarketScenario.fromValue("syncoffline"))
        assertEquals(MarketScenario.SyncDone, MarketScenario.fromValue("SYNCDONE"))
        assertEquals(MarketScenario.Home, MarketScenario.fromValue("unknown"))
        assertTrue(MarketDestination.detail(7).endsWith("/7"))
    }
}
