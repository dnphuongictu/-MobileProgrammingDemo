package vn.ictu.mobile.capstone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IctuMarketModelsTest {
    @Test
    fun marketFixturesKeepStableIdsAndPrices() {
        assertEquals(listOf(1, 2, 3), chapter9MarketProducts.map { it.id })
        assertEquals(420_000, chapter9MarketProducts.first().price)
        assertEquals("ICTU-001", chapter9MarketOrders.single().id)
        assertTrue(chapter9MarketProducts.map { it.remoteId }.distinct().size == 3)
    }

    @Test
    fun captureScenariosAreParsedPredictably() {
        assertEquals(MarketScenario.SyncOffline, MarketScenario.fromValue("syncoffline"))
        assertEquals(MarketScenario.SyncDone, MarketScenario.fromValue("SYNCDONE"))
        assertEquals(MarketScenario.Home, MarketScenario.fromValue("unknown"))
    }
}
