package vn.ictu.mobile.chapter9

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.io.IOException
import java.util.concurrent.TimeUnit
import vn.ictu.mobile.ui.components.DemoCard
import vn.ictu.mobile.ui.components.DemoHeader
import vn.ictu.mobile.ui.components.StatusKind
import vn.ictu.mobile.ui.components.StatusPanel
import vn.ictu.mobile.ui.theme.BrandBlueDark
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme
import vn.ictu.mobile.ui.theme.TextPrimary
import vn.ictu.mobile.ui.theme.TextSecondary

data class PostDto(val userId: Int, val id: Int, val title: String, val body: String)

val chapter9SamplePosts = listOf(
    PostDto(1, 1, "Bắt đầu với Retrofit", "Khai báo API bằng interface và annotation."),
    PostDto(1, 2, "Ánh xạ JSON thành DTO", "Mỗi trường JSON cần có kiểu dữ liệu rõ ràng."),
    PostDto(2, 3, "Coroutine và dữ liệu mạng", "Tác vụ mạng không chạy trên luồng giao diện."),
    PostDto(2, 4, "Repository che giấu nguồn dữ liệu", "UI không gọi Retrofit trực tiếp."),
    PostDto(3, 5, "Loading, error và retry", "UI state biểu diễn đầy đủ các tình huống.")
)

val chapter9CachedPosts = listOf(
    PostDto(1, 1, "Compose + ViewModel", "Dữ liệu gần nhất đã lưu trong Room."),
    PostDto(1, 2, "Retrofit + JSON", "Repository dùng cache khi API chưa sẵn sàng."),
    PostDto(2, 3, "Retry khi mất mạng", "UI ghi rõ dữ liệu có thể chưa mới nhất.")
)

interface ClassroomApi {
    @GET("posts")
    suspend fun getPosts(): List<PostDto>

    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): PostDto
}

object ClassroomApiClient {
    val api: ClassroomApi by lazy {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder()
            .callTimeout(5, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8766/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClassroomApi::class.java)
    }
}

class NetworkLearningRepository(private val api: ClassroomApi) {
    suspend fun loadPosts(): List<PostDto> = api.getPosts().take(5)
    suspend fun loadPostDetail(id: Int): PostDto = api.getPost(id)
    suspend fun failRequest(): Nothing {
        delay(350)
        throw IOException("Không kết nối được API lớp học")
    }
}

enum class NetworkScenario {
    Dashboard, Loading, Success, Detail, Error, Retry, Fallback, Privacy, Empty, AiReview, Llm;

    companion object {
        fun fromValue(value: String?): NetworkScenario =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: Dashboard
    }
}

data class Chapter9UiState(
    val scenario: NetworkScenario = NetworkScenario.Dashboard,
    val loading: Boolean = true,
    val posts: List<PostDto> = emptyList(),
    val selected: PostDto? = null,
    val errorMessage: String? = null,
    val sourceLabel: String = "Retrofit API",
    val eventLog: List<String> = listOf("UI gửi event LoadPosts")
)

class Chapter9ViewModel(
    private val scenario: NetworkScenario,
    private val repository: NetworkLearningRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(Chapter9UiState(scenario = scenario))
    val state: StateFlow<Chapter9UiState> = _uiState.asStateFlow()

    init { applyScenario() }

    fun loadPosts() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = true,
                    errorMessage = null,
                    selected = null,
                    eventLog = it.eventLog + "ViewModel đặt loading=true"
                )
            }
            runCatching { repository.loadPosts() }
                .onSuccess { posts ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            posts = posts,
                            errorMessage = null,
                            eventLog = it.eventLog + "Retrofit nhận ${posts.size} DTO"
                        )
                    }
                }
                .onFailure {
                    _uiState.update { state ->
                        state.copy(
                            loading = false,
                            posts = emptyList(),
                            errorMessage = "Không kết nối được API lớp học",
                            eventLog = state.eventLog + "Repository chuẩn hóa lỗi kết nối"
                        )
                    }
                }
        }
    }

    fun open(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, errorMessage = null) }
            runCatching { repository.loadPostDetail(id) }
                .onSuccess { post ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            selected = post,
                            eventLog = it.eventLog + "GET /posts/$id -> PostDto"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(loading = false, errorMessage = error.message) }
                }
        }
    }

    fun simulateError() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, errorMessage = null) }
            runCatching { repository.failRequest() }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            posts = emptyList(),
                            errorMessage = error.message,
                            eventLog = it.eventLog + "Repository chuyển lỗi thành UI state"
                        )
                    }
                }
        }
    }

    private fun applyScenario() {
        when (scenario) {
            NetworkScenario.Dashboard -> loadPosts()
            NetworkScenario.Loading -> _uiState.update {
                it.copy(eventLog = it.eventLog + "Retrofit đang chờ phản hồi")
            }
            NetworkScenario.Success -> showPosts("Retrofit nhận 5 DTO từ GET /posts")
            NetworkScenario.Detail -> _uiState.update {
                it.copy(
                    loading = false,
                    posts = chapter9SamplePosts,
                    selected = chapter9SamplePosts.first(),
                    eventLog = it.eventLog + "GET /posts/1 -> PostDto"
                )
            }
            NetworkScenario.Error -> showError()
            NetworkScenario.Retry -> showPosts(
                "Retry: error -> loading -> success"
            )
            NetworkScenario.Fallback -> _uiState.update {
                it.copy(
                    loading = false,
                    posts = chapter9CachedPosts,
                    sourceLabel = "Room cache",
                    eventLog = it.eventLog + listOf(
                        "Network unavailable",
                        "Repository chuyển sang Room cache"
                    )
                )
            }
            NetworkScenario.Privacy -> _uiState.update {
                it.copy(loading = false, eventLog = it.eventLog + "Privacy review trước khi gửi request")
            }
            NetworkScenario.Empty -> _uiState.update {
                it.copy(loading = false, eventLog = it.eventLog + "API trả HTTP 200 với []")
            }
            NetworkScenario.AiReview -> _uiState.update {
                it.copy(loading = false, eventLog = it.eventLog + "Checklist gắn bằng chứng emulator")
            }
            NetworkScenario.Llm -> _uiState.update {
                it.copy(loading = false, eventLog = it.eventLog + "POST /llm/study-advice qua proxy")
            }
        }
    }

    private fun showPosts(message: String) {
        _uiState.update {
            it.copy(
                loading = false,
                posts = chapter9SamplePosts,
                errorMessage = null,
                eventLog = it.eventLog + message
            )
        }
    }

    private fun showError() {
        _uiState.update {
            it.copy(
                loading = false,
                posts = emptyList(),
                errorMessage = "Không kết nối được API lớp học",
                eventLog = it.eventLog + "Repository chuyển lỗi thành UI state"
            )
        }
    }
}

class Chapter9ViewModelFactory(
    private val scenario: NetworkScenario,
    private val repository: NetworkLearningRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return Chapter9ViewModel(scenario, repository) as T
    }
}

class Chapter9NetworkActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scenario = NetworkScenario.fromValue(intent.getStringExtra("demo_state"))
        setContent {
            MobileProgrammingDemoTheme {
                val vm: Chapter9ViewModel = viewModel(
                    factory = Chapter9ViewModelFactory(
                        scenario,
                        NetworkLearningRepository(ClassroomApiClient.api)
                    )
                )
                Chapter9Screen(vm)
            }
        }
    }
}

@Composable
private fun Chapter9Screen(vm: Chapter9ViewModel) {
    val ui by vm.state.collectAsStateWithLifecycle()
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DemoHeader(
                "Network, Retrofit và Mini Project",
                "JSON, coroutine, repository, loading/error/retry",
                "kịch bản: ${scenarioLabel(ui.scenario)}; posts=${ui.posts.size}"
            )
        }
        item { ApiContractPanel(ui) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(vm::loadPosts, Modifier.weight(1f)) { Text("Tải") }
                OutlinedButton(vm::simulateError, Modifier.weight(1f)) { Text("Lỗi") }
                OutlinedButton(vm::loadPosts, Modifier.weight(1f)) { Text("Retry") }
            }
        }
        when (ui.scenario) {
            NetworkScenario.Privacy -> item { PrivacyContent() }
            NetworkScenario.AiReview -> item { AiReviewContent() }
            NetworkScenario.Llm -> item { LlmContent() }
            else -> when {
                ui.loading -> item {
                    StatusPanel("Đang tải dữ liệu từ API lớp học…\nViewModel giữ loading state.")
                }
                ui.errorMessage != null -> {
                    item { StatusPanel(ui.errorMessage.orEmpty(), StatusKind.Error) }
                    item {
                        Button(vm::loadPosts, Modifier.fillMaxWidth()) { Text("Thử lại") }
                    }
                }
                ui.selected != null -> item { DetailContent(requireNotNull(ui.selected), vm::loadPosts) }
                ui.posts.isEmpty() -> item {
                    StatusPanel(
                        "API đã trả lời nhưng danh sách rỗng.\nHãy đổi bộ lọc hoặc thử lại sau.",
                        StatusKind.Warning
                    )
                }
                else -> items(ui.posts, key = PostDto::id) { post ->
                    PostCard(post, ui.sourceLabel) { vm.open(post.id) }
                }
            }
        }
        item {
            StatusPanel(
                "Luồng dữ liệu\n${ui.eventLog.takeLast(3).joinToString("\n")}",
                StatusKind.Success
            )
        }
        item { Spacer(Modifier.height(4.dp)) }
    }
}

@Composable
private fun ApiContractPanel(ui: Chapter9UiState) {
    val endpoint = when (ui.scenario) {
        NetworkScenario.Detail -> "GET /posts/1"
        NetworkScenario.Llm -> "POST /llm/study-advice"
        NetworkScenario.Fallback -> "Network → Room cache"
        else -> "GET /posts"
    }
    StatusPanel("API contract\n$endpoint\nbaseUrl=http://10.0.2.2:8766/")
}

@Composable
private fun PostCard(post: PostDto, source: String, onOpen: () -> Unit) {
    DemoCard(Modifier.clickable(onClick = onOpen)) {
        Text(post.title, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoChip("id=${post.id}")
            InfoChip("user=${post.userId}")
            InfoChip(if (source == "Room cache") "cache" else "JSON DTO")
        }
        if (source == "Room cache") Text("$source • ${if (post.id == 1) "synced" else "pending"}", color = TextSecondary)
    }
}

@Composable
private fun DetailContent(post: PostDto, onBack: () -> Unit) {
    DemoCard {
        Text("Bài viết #${post.id}", color = BrandBlueDark, fontWeight = FontWeight.Bold)
        Text(post.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(post.body, color = TextSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoChip("userId=${post.userId}")
            InfoChip("PostDto")
        }
        TextButton(onClick = onBack) { Text("Quay lại danh sách") }
    }
}

@Composable
private fun PrivacyContent() {
    DemoCard {
        Text("Privacy trước khi gửi request", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        listOf(
            "Chỉ gửi dữ liệu cần thiết",
            "Không hard-code API key trong APK",
            "Thông báo dữ liệu nào rời thiết bị",
            "Dùng HTTPS và kiểm soát log"
        ).forEachIndexed { index, text -> Text("${index + 1}. $text", color = TextSecondary) }
        StatusPanel("Không ghi token, prompt nhạy cảm hoặc response đầy đủ vào Logcat.", StatusKind.Warning)
    }
}

@Composable
private fun AiReviewContent() {
    DemoCard {
        Text("Checklist rà soát mini project", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        listOf(
            "API contract ↔ Retrofit interface",
            "JSON mẫu ↔ DTO và mapper",
            "loading • success • empty • error • retry",
            "Room cache và trạng thái pending",
            "Privacy, API key và network log",
            "Build, cài APK và kiểm chứng emulator"
        ).forEach { Text("✓  $it", color = TextSecondary) }
    }
}

@Composable
private fun LlmContent() {
    DemoCard {
        Text("Gợi ý học tập từ LLM", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        InfoChip("Classroom LLM proxy / demo-smart-tutor")
        Text(
            "Hãy học theo luồng dữ liệu: Retrofit lấy JSON, repository chuẩn hóa kết quả, " +
                "ViewModel chuyển thành UI state, Compose chỉ hiển thị state.",
            color = TextSecondary
        )
        Text("Việc cần làm tiếp", color = BrandBlueDark, fontWeight = FontWeight.Bold)
        Text("1. Vẽ đường đi từ Button LLM tới Retrofit và ViewModel.", color = TextSecondary)
        Text("2. Tắt proxy để kiểm tra error state.", color = TextSecondary)
        Text("3. Ghi rõ dữ liệu nào được gửi và dữ liệu nào phải ẩn.", color = TextSecondary)
        StatusPanel("Không đưa API key LLM vào mã nguồn Android.", StatusKind.Warning)
    }
}

@Composable
private fun InfoChip(text: String) {
    Surface(color = Color(0xFFE5F0FF), shape = RoundedCornerShape(9.dp)) {
        Text(text, Modifier.padding(horizontal = 10.dp, vertical = 7.dp), color = BrandBlueDark)
    }
}

private fun scenarioLabel(value: NetworkScenario): String = when (value) {
    NetworkScenario.Dashboard -> "API thật"
    NetworkScenario.Loading -> "Loading"
    NetworkScenario.Success -> "Danh sách API"
    NetworkScenario.Detail -> "Chi tiết DTO"
    NetworkScenario.Error -> "Lỗi kết nối"
    NetworkScenario.Retry -> "Retry thành công"
    NetworkScenario.Fallback -> "Offline fallback"
    NetworkScenario.Privacy -> "Privacy review"
    NetworkScenario.Empty -> "Empty state"
    NetworkScenario.AiReview -> "AI review"
    NetworkScenario.Llm -> "LLM assistant"
}
