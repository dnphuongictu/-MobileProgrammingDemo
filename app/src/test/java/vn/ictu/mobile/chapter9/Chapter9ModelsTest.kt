package vn.ictu.mobile.chapter9

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Chapter9ModelsTest {
    @Test
    fun networkFixtures_matchTextbookContract() {
        assertEquals(5, chapter9SamplePosts.size)
        assertEquals(listOf(1, 2, 3, 4, 5), chapter9SamplePosts.map { it.id })
        assertTrue(chapter9SamplePosts.all { it.title.isNotBlank() && it.body.isNotBlank() })
    }

    @Test
    fun captureScenarios_parsePredictablyWithDashboardFallback() {
        assertEquals(NetworkScenario.Fallback, NetworkScenario.fromValue("fallback"))
        assertEquals(NetworkScenario.AiReview, NetworkScenario.fromValue("AIREVIEW"))
        assertEquals(NetworkScenario.Dashboard, NetworkScenario.fromValue("unknown"))
    }
}
