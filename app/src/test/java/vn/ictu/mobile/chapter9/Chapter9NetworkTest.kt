package vn.ictu.mobile.chapter9

import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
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
class Chapter9NetworkTest {
    @get:Rule
    val mainDispatcherRule = Chapter9MainDispatcherRule()

    @Test
    fun repository_limitsListAndForwardsDetailId() = runTest {
        val sevenPosts = (1..7).map { id ->
            PostDto(1, id, "Tiêu đề $id", "Nội dung $id")
        }
        val api = FakeClassroomApi(postsResult = Result.success(sevenPosts))
        val repository = NetworkLearningRepository(api)

        assertEquals(listOf(1, 2, 3, 4, 5), repository.loadPosts().map { it.id })
        assertEquals(4, repository.loadPostDetail(4).id)
        assertEquals(4, api.requestedDetailId)
    }

    @Test
    fun loadPosts_emitsLoadingThenSuccess() = runTest {
        val repository = NetworkLearningRepository(FakeClassroomApi())
        val viewModel = Chapter9ViewModel(NetworkScenario.Error, repository)

        viewModel.loadPosts()
        runCurrent()
        assertTrue(viewModel.state.value.loading)
        assertNull(viewModel.state.value.errorMessage)

        advanceUntilIdle()
        assertFalse(viewModel.state.value.loading)
        assertEquals(chapter9SamplePosts, viewModel.state.value.posts)
    }

    @Test
    fun loadPosts_failureClearsOldPostsAndUsesSafeMessage() = runTest {
        val api = FakeClassroomApi(
            postsResult = Result.failure(IOException("Chi tiết nội bộ của server"))
        )
        val viewModel = Chapter9ViewModel(
            NetworkScenario.Success,
            NetworkLearningRepository(api)
        )

        viewModel.loadPosts()
        runCurrent()
        assertTrue(viewModel.state.value.loading)
        assertNull(viewModel.state.value.errorMessage)

        advanceUntilIdle()
        val state = viewModel.state.value
        assertFalse(state.loading)
        assertTrue(state.posts.isEmpty())
        assertEquals("Không kết nối được API lớp học", state.errorMessage)
        assertTrue(state.eventLog.last().contains("chuẩn hóa lỗi"))
    }

    @Test
    fun openPost_loadsSelectedDetailById() = runTest {
        val api = FakeClassroomApi()
        val viewModel = Chapter9ViewModel(
            NetworkScenario.Success,
            NetworkLearningRepository(api)
        )

        viewModel.open(4)
        runCurrent()
        assertTrue(viewModel.state.value.loading)

        advanceUntilIdle()
        assertEquals(4, viewModel.state.value.selected?.id)
        assertEquals(4, api.requestedDetailId)
    }
}

private class FakeClassroomApi(
    private val postsResult: Result<List<PostDto>> = Result.success(chapter9SamplePosts),
    private val delayMillis: Long = 100
) : ClassroomApi {
    var requestedDetailId: Int? = null

    override suspend fun getPosts(): List<PostDto> {
        delay(delayMillis)
        return postsResult.getOrThrow()
    }

    override suspend fun getPost(id: Int): PostDto {
        delay(delayMillis)
        requestedDetailId = id
        return chapter9SamplePosts.first { it.id == id }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class Chapter9MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
