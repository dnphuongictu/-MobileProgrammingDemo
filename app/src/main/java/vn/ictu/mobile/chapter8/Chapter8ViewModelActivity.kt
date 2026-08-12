package vn.ictu.mobile.chapter8

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vn.ictu.mobile.ui.components.DemoCard
import vn.ictu.mobile.ui.components.DemoHeader
import vn.ictu.mobile.ui.components.StatusKind
import vn.ictu.mobile.ui.components.StatusPanel
import vn.ictu.mobile.ui.theme.BrandBlueDark
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme
import vn.ictu.mobile.ui.theme.TextPrimary
import vn.ictu.mobile.ui.theme.TextSecondary

enum class LifecycleScenario {
    Dashboard,
    Loading,
    Success,
    AddTask,
    ToggleTask,
    FilterDone,
    Empty,
    Error,
    Retry,
    LifecycleDebug;

    companion object {
        fun fromValue(value: String?): LifecycleScenario =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: Dashboard
    }
}

data class LearningTask(val id: Int, val title: String, val done: Boolean)

val chapter8BaseTasks = listOf(
    LearningTask(1, "Đọc Activity lifecycle", true),
    LearningTask(2, "Tách UI state khỏi Composable", false),
    LearningTask(3, "Gọi repository từ ViewModel", true),
    LearningTask(4, "UI state từ StateFlow", false)
)

data class Chapter8UiState(
    val scenario: LifecycleScenario = LifecycleScenario.Dashboard,
    val loading: Boolean = true,
    val errorMessage: String? = null,
    val tasks: List<LearningTask> = emptyList(),
    val filterDoneOnly: Boolean = false,
    val eventLog: List<String> = listOf("Activity onCreate -> tạo ViewModel"),
    val savedInput: String = "Viết test cho UI state"
) {
    val visibleTasks: List<LearningTask>
        get() = if (filterDoneOnly) tasks.filter { it.done } else tasks
}

sealed interface Chapter8Event {
    data object Refresh : Chapter8Event
    data object AddTask : Chapter8Event
    data class ToggleTask(val id: Int) : Chapter8Event
    data object ShowDoneOnly : Chapter8Event
    data object ClearFilter : Chapter8Event
    data object SimulateError : Chapter8Event
}

class LearningTaskRepository {
    suspend fun loadTasks(): List<LearningTask> {
        delay(350)
        return chapter8BaseTasks
    }

    suspend fun failLoading(): Nothing {
        delay(250)
        error("Không đọc được dữ liệu học tập")
    }
}

class Chapter8ViewModel(
    private val scenario: LifecycleScenario,
    private val repository: LearningTaskRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(Chapter8UiState(scenario = scenario))
    val uiState: StateFlow<Chapter8UiState> = _uiState.asStateFlow()

    init {
        applyScenario(scenario)
    }

    fun onEvent(event: Chapter8Event) {
        when (event) {
            Chapter8Event.Refresh -> loadSuccess("Repository trả 4 task -> success")
            Chapter8Event.AddTask -> addTask()
            Chapter8Event.ShowDoneOnly -> _uiState.update {
                it.copy(
                    filterDoneOnly = true,
                    eventLog = it.eventLog + "ShowDoneOnly -> còn ${it.tasks.count { task -> task.done }} task"
                )
            }
            Chapter8Event.ClearFilter -> _uiState.update {
                it.copy(filterDoneOnly = false, eventLog = it.eventLog + "ClearFilter -> hiện tất cả")
            }
            is Chapter8Event.ToggleTask -> toggleTask(event.id)
            Chapter8Event.SimulateError -> loadError()
        }
    }

    private fun applyScenario(value: LifecycleScenario) {
        when (value) {
            LifecycleScenario.Dashboard,
            LifecycleScenario.Loading -> _uiState.update {
                it.copy(eventLog = it.eventLog + "ViewModel đặt loading=true")
            }
            LifecycleScenario.Success -> showSuccess()
            LifecycleScenario.AddTask -> showSuccess().also { addTask() }
            LifecycleScenario.ToggleTask -> showSuccess().also { toggleTask(2) }
            LifecycleScenario.FilterDone -> showSuccess().also {
                onEvent(Chapter8Event.ShowDoneOnly)
            }
            LifecycleScenario.Empty -> _uiState.update {
                it.copy(loading = false, eventLog = it.eventLog + "Repository trả danh sách rỗng")
            }
            LifecycleScenario.Error -> showError()
            LifecycleScenario.Retry -> _uiState.update {
                it.copy(
                    loading = false,
                    tasks = chapter8BaseTasks,
                    eventLog = it.eventLog + listOf(
                        "Repository báo lỗi",
                        "UI gửi event Refresh",
                        "Repository trả 4 task -> success"
                    )
                )
            }
            LifecycleScenario.LifecycleDebug -> _uiState.update {
                it.copy(
                    loading = false,
                    tasks = chapter8BaseTasks,
                    eventLog = it.eventLog + listOf(
                        "UI collect StateFlow theo lifecycle",
                        "Xoay màn hình -> Activity tạo lại",
                        "ViewModel giữ danh sách 4 task"
                    )
                )
            }
        }
    }

    private fun showSuccess() {
        _uiState.update {
            it.copy(
                loading = false,
                errorMessage = null,
                tasks = chapter8BaseTasks,
                eventLog = it.eventLog + "Repository trả 4 task -> success"
            )
        }
    }

    private fun showError() {
        _uiState.update {
            it.copy(
                loading = false,
                tasks = emptyList(),
                errorMessage = "Không đọc được dữ liệu học tập",
                eventLog = it.eventLog + "Repository báo lỗi"
            )
        }
    }

    private fun addTask() {
        _uiState.update {
            if (it.tasks.any { task -> task.title == it.savedInput }) it else it.copy(
                tasks = listOf(LearningTask(
                    id = (it.tasks.maxOfOrNull(LearningTask::id) ?: 0) + 1,
                    title = it.savedInput,
                    done = false
                )) + it.tasks,
                eventLog = it.eventLog + "AddTask -> thêm id=5"
            )
        }
    }

    private fun toggleTask(id: Int) {
        _uiState.update { state ->
            state.copy(
                tasks = state.tasks.map { task ->
                    if (task.id == id) task.copy(done = !task.done) else task
                },
                eventLog = state.eventLog + "ToggleTask(id=$id) -> đổi trạng thái"
            )
        }
    }

    private fun loadSuccess(message: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = true,
                    errorMessage = null,
                    eventLog = it.eventLog + "ViewModel đặt loading=true"
                )
            }
            val tasks = repository.loadTasks()
            _uiState.update {
                it.copy(
                    loading = false,
                    tasks = tasks,
                    errorMessage = null,
                    eventLog = it.eventLog + message
                )
            }
        }
    }

    private fun loadError() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(loading = true, errorMessage = null, eventLog = it.eventLog + "Mô phỏng lỗi")
            }
            runCatching { repository.failLoading() }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            tasks = emptyList(),
                            errorMessage = error.message,
                            eventLog = it.eventLog + "Repository báo lỗi"
                        )
                    }
                }
        }
    }
}

class Chapter8ViewModelFactory(
    private val scenario: LifecycleScenario,
    private val repository: LearningTaskRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return Chapter8ViewModel(scenario, repository) as T
    }
}

class Chapter8ViewModelActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scenario = LifecycleScenario.fromValue(intent.getStringExtra("demo_state"))
        setContent {
            MobileProgrammingDemoTheme {
                val viewModel: Chapter8ViewModel = viewModel(
                    factory = Chapter8ViewModelFactory(scenario, LearningTaskRepository())
                )
                Chapter8ViewModelScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun Chapter8ViewModelScreen(viewModel: Chapter8ViewModel, modifier: Modifier = Modifier) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Chapter8ViewModelContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

@Composable
private fun Chapter8ViewModelContent(
    uiState: Chapter8UiState,
    onEvent: (Chapter8Event) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DemoHeader(
                title = "Vòng đời, MVVM và ViewModel",
                subtitle = "UI state từ StateFlow, thu thập theo lifecycle",
                meta = "kịch bản: ${scenarioLabel(uiState.scenario)}; item hiển thị: ${uiState.visibleTasks.size}"
            )
        }
        item {
            StatusPanel(
                "Activity tạo UI, ViewModel giữ trạng thái\n" +
                    "loading=${uiState.loading}; error=${uiState.errorMessage != null}; " +
                    "filterDoneOnly=${uiState.filterDoneOnly}\n" +
                    "savedInput=${uiState.savedInput}"
            )
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onEvent(Chapter8Event.AddTask) },
                    modifier = Modifier.weight(1f)
                ) { Text("Thêm") }
                OutlinedButton(
                    onClick = {
                        onEvent(
                            if (uiState.filterDoneOnly) Chapter8Event.ClearFilter
                            else Chapter8Event.ShowDoneOnly
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(if (uiState.filterDoneOnly) "TẤT CẢ" else "DONE") }
                OutlinedButton(
                    onClick = { onEvent(Chapter8Event.SimulateError) },
                    modifier = Modifier.weight(1f)
                ) { Text("Lỗi") }
            }
        }
        when {
            uiState.loading -> item { LoadingCard() }
            uiState.errorMessage != null -> {
                item {
                    StatusPanel(
                        "Không tải được dữ liệu\n${uiState.errorMessage}",
                        StatusKind.Error
                    )
                }
                item {
                    Button(
                        onClick = { onEvent(Chapter8Event.Refresh) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Thử lại") }
                }
            }
            uiState.visibleTasks.isEmpty() -> item {
                StatusPanel(
                    "Danh sách trống\nRepository đã hoàn tất nhưng chưa có task.",
                    StatusKind.Warning
                )
            }
            else -> items(uiState.visibleTasks, key = LearningTask::id) { task ->
                LearningTaskCard(task = task, onToggle = { onEvent(Chapter8Event.ToggleTask(task.id)) })
            }
        }
        item {
            StatusPanel(
                "Luồng sự kiện\n${uiState.eventLog.takeLast(4).joinToString("\n")}",
                StatusKind.Success
            )
        }
        item { Spacer(Modifier.height(4.dp)) }
    }
}

@Composable
private fun LoadingCard() {
    DemoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(32.dp), strokeWidth = 4.dp)
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Đang tải dữ liệu", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    "UI không tự gọi repository;\nViewModel phát loading state.",
                    color = TextSecondary,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun LearningTaskCard(task: LearningTask, onToggle: () -> Unit) {
    DemoCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = task.title,
                modifier = Modifier.weight(1f),
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(10.dp))
            OutlinedButton(onClick = onToggle) {
                Text(if (task.done) "DONE" else "TODO")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StateChip("id=${task.id}")
            StateChip("Chương 8")
            StateChip("state=${if (task.done) "done" else "todo"}")
        }
    }
}

@Composable
private fun StateChip(text: String) {
    Surface(color = Color(0xFFE5F0FF), shape = RoundedCornerShape(9.dp)) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            color = BrandBlueDark,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private fun scenarioLabel(value: LifecycleScenario): String = when (value) {
    LifecycleScenario.Dashboard -> "Khởi tạo"
    LifecycleScenario.Loading -> "Loading"
    LifecycleScenario.Success -> "Thành công"
    LifecycleScenario.AddTask -> "Thêm task"
    LifecycleScenario.ToggleTask -> "Toggle id=2"
    LifecycleScenario.FilterDone -> "Lọc DONE"
    LifecycleScenario.Empty -> "Danh sách trống"
    LifecycleScenario.Error -> "Lỗi repository"
    LifecycleScenario.Retry -> "Retry thành công"
    LifecycleScenario.LifecycleDebug -> "Lifecycle debug"
}
