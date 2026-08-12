package vn.ictu.mobile.chapter8

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Chapter8ViewModelModelsTest {
    @Test
    fun textbookFixtures_haveFourTasksAndTwoDoneItems() {
        assertEquals(listOf(1, 2, 3, 4), chapter8BaseTasks.map { it.id })
        assertEquals(4, chapter8BaseTasks.size)
        assertEquals(2, chapter8BaseTasks.count { it.done })
        assertEquals("Đọc Activity lifecycle", chapter8BaseTasks.first().title)
    }

    @Test
    fun visibleTasks_filtersOnlyPresentationState() {
        val unfiltered = Chapter8UiState(loading = false, tasks = chapter8BaseTasks)
        val filtered = unfiltered.copy(filterDoneOnly = true)

        assertEquals(4, unfiltered.visibleTasks.size)
        assertEquals(2, filtered.visibleTasks.size)
        assertTrue(filtered.visibleTasks.all { it.done })
        assertFalse(unfiltered.tasks === filtered.visibleTasks)
    }

    @Test
    fun captureScenarios_parsePredictablyWithDashboardFallback() {
        assertEquals(LifecycleScenario.FilterDone, LifecycleScenario.fromValue("filterdone"))
        assertEquals(LifecycleScenario.LifecycleDebug, LifecycleScenario.fromValue("LIFECYCLEDEBUG"))
        assertEquals(LifecycleScenario.Dashboard, LifecycleScenario.fromValue("unknown"))
    }
}
