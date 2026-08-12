package vn.ictu.mobile.chapter8

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class Chapter8ViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun refresh_fromError_emitsLoadingThenSuccess() = runTest {
        val viewModel = Chapter8ViewModel(
            LifecycleScenario.Error,
            LearningTaskRepository()
        )
        assertEquals("Không đọc được dữ liệu học tập", viewModel.uiState.value.errorMessage)

        viewModel.onEvent(Chapter8Event.Refresh)
        runCurrent()
        assertTrue(viewModel.uiState.value.loading)
        assertNull(viewModel.uiState.value.errorMessage)

        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.loading)
        assertEquals(chapter8BaseTasks, viewModel.uiState.value.tasks)
    }

    @Test
    fun simulateError_fromSuccess_emitsLoadingThenError() = runTest {
        val viewModel = Chapter8ViewModel(
            LifecycleScenario.Success,
            LearningTaskRepository()
        )

        viewModel.onEvent(Chapter8Event.SimulateError)
        runCurrent()
        assertTrue(viewModel.uiState.value.loading)
        assertNull(viewModel.uiState.value.errorMessage)

        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.loading)
        assertTrue(viewModel.uiState.value.tasks.isEmpty())
        assertEquals("Không đọc được dữ liệu học tập", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun addToggleAndFilter_updatesPresentationState() {
        val viewModel = Chapter8ViewModel(
            LifecycleScenario.Success,
            LearningTaskRepository()
        )

        viewModel.onEvent(Chapter8Event.AddTask)
        viewModel.onEvent(Chapter8Event.ToggleTask(2))
        viewModel.onEvent(Chapter8Event.ShowDoneOnly)

        val state = viewModel.uiState.value
        assertEquals(5, state.tasks.size)
        assertEquals(true, state.tasks.single { it.id == 2 }.done)
        assertEquals(3, state.visibleTasks.size)
        assertTrue(state.visibleTasks.all { it.done })
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
