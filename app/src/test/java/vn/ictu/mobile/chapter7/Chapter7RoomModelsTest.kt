package vn.ictu.mobile.chapter7

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Chapter7RoomModelsTest {
    @Test
    fun textbookFixtures_haveStableIdsModesAndOrder() {
        assertEquals(listOf(47, 48, 49, 50), chapter7BaseNotes.map { it.id })
        assertEquals(2, chapter7BaseNotes.count { it.done })
        assertEquals(2, chapter7BaseNotes.count { !it.done })
        assertEquals("Room", chapter7BaseNotes.first().category)
        assertTrue(chapter7BaseNotes.zipWithNext().all { (first, second) ->
            first.updatedAt > second.updatedAt
        })
    }

    @Test
    fun scenarioValues_areUniqueAndHaveSafeFallback() {
        assertEquals(RoomScenario.Completed, RoomScenario.fromValue("completed"))
        assertEquals(RoomScenario.Restart, RoomScenario.fromValue("RESTART"))
        assertEquals(RoomScenario.List, RoomScenario.fromValue("unknown"))
        assertFalse(RoomScenario.entries.map { it.value }.hasDuplicates())
    }
}

private fun <T> List<T>.hasDuplicates(): Boolean = size != distinct().size
