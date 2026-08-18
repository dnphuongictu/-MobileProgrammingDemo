package vn.ictu.mobile.capstone

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class MarketDaoTest {
    private lateinit var database: MarketDatabase
    private lateinit var dao: MarketDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MarketDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.marketDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun productsAndCart_areReadBackFromRoomAndCanBeRemoved() = runBlocking {
        dao.upsertProducts(listOf(product(1), product(2)))
        dao.upsertCartLine(CartLineEntity(1, 2))
        val cart = dao.observeCart().first()
        assertEquals(1, cart.size)
        assertEquals(2, cart.single().quantity)
        assertEquals("Sản phẩm 1", cart.single().name)
        dao.deleteCartLine(1)
        assertEquals(emptyList<CartLineRecord>(), dao.observeCart().first())
    }

    @Test
    fun markOrderSynced_updatesExactlyTheRequestedPendingOrder() = runBlocking {
        dao.insertOrder(OrderEntity("local-1", null, 420_000, OrderSyncStatus.Pending.name, 1))
        dao.insertOrder(OrderEntity("local-2", null, 180_000, OrderSyncStatus.Pending.name, 2))
        val changed = dao.markOrderSynced("local-1", "ICTU-API-001", OrderSyncStatus.Synced.name)
        val orders = dao.observeOrders().first().associateBy { it.localId }
        assertEquals(1, changed)
        assertEquals(OrderSyncStatus.Synced.name, orders.getValue("local-1").status)
        assertEquals("ICTU-API-001", orders.getValue("local-1").remoteId)
        assertEquals(OrderSyncStatus.Pending.name, orders.getValue("local-2").status)
        assertNull(orders.getValue("local-2").remoteId)
    }

    private fun product(id: Int) = ProductEntity(
        id = id,
        remoteId = "remote-$id",
        name = "Sản phẩm $id",
        category = "Nhóm",
        price = id * 100_000,
        rating = 4.5,
        stock = 10
    )
}
