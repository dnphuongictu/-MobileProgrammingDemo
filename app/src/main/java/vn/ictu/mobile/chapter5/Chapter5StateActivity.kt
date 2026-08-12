package vn.ictu.mobile.chapter5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.ictu.mobile.chapter3.ProfileValidationResult
import vn.ictu.mobile.chapter3.validateProfile
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme

enum class StudyMode(val label: String) {
    InPerson("Trực tiếp"),
    Online("Trực tuyến"),
    SelfStudy("Tự học");

    companion object {
        fun fromLabel(label: String?): StudyMode =
            entries.firstOrNull { it.label == label } ?: InPerson
    }
}

data class ProfileStateUi(
    val fullName: String,
    val studentId: String,
    val mode: StudyMode,
    val receiveUpdates: Boolean,
    val saveCount: Int,
    val statusText: String
) {
    val canSave: Boolean = fullName.isNotBlank() && studentId.isNotBlank()

    val summaryLine: String =
        "mode=${mode.label}; updates=${if (receiveUpdates) "on" else "off"}; saves=$saveCount"
}

class Chapter5StateActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val initialName = intent.getStringExtra("demo_name") ?: "Đoàn Ngọc Phương"
        val initialStudentId = intent.getStringExtra("demo_student_id") ?: "DTC225101234"
        val initialMode = StudyMode.fromLabel(intent.getStringExtra("demo_mode"))
        val initialReceiveUpdates = intent.getBooleanExtra("demo_updates", false)
        val initialSaveCount = intent.getIntExtra("demo_save_count", 0)
        val autoSave = intent.getBooleanExtra("demo_auto_save", false)

        setContent {
            MobileProgrammingDemoTheme {
                ProfileStateScreen(
                    initialName = initialName,
                    initialStudentId = initialStudentId,
                    initialMode = initialMode,
                    initialReceiveUpdates = initialReceiveUpdates,
                    initialSaveCount = initialSaveCount,
                    autoSave = autoSave
                )
            }
        }
    }
}

@Composable
fun ProfileStateScreen(
    initialName: String = "Đoàn Ngọc Phương",
    initialStudentId: String = "DTC225101234",
    initialMode: StudyMode = StudyMode.InPerson,
    initialReceiveUpdates: Boolean = false,
    initialSaveCount: Int = 0,
    autoSave: Boolean = false
) {
    val focusManager = LocalFocusManager.current
    var fullName by remember { mutableStateOf(initialName) }
    var studentId by remember { mutableStateOf(initialStudentId) }
    var studyMode by remember { mutableStateOf(initialMode) }
    var receiveUpdates by remember { mutableStateOf(initialReceiveUpdates) }
    var saveCount by remember { mutableStateOf(initialSaveCount) }
    var statusText by remember {
        mutableStateOf(
            if (autoSave) {
                profileStateStatusText(
                    result = validateProfile(initialName, initialStudentId),
                    mode = initialMode,
                    receiveUpdates = initialReceiveUpdates,
                    saveCount = initialSaveCount.coerceAtLeast(1)
                )
            } else {
                "Nhập dữ liệu, chọn hình thức học rồi bấm Lưu."
            }
        )
    }

    val uiState = ProfileStateUi(
        fullName = fullName,
        studentId = studentId,
        mode = studyMode,
        receiveUpdates = receiveUpdates,
        saveCount = saveCount,
        statusText = statusText
    )

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF5F7FA)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StateHeader()
            ProfileStateForm(
                uiState = uiState,
                onFullNameChange = { fullName = it },
                onStudentIdChange = { studentId = it },
                onModeChange = { studyMode = it },
                onReceiveUpdatesChange = { receiveUpdates = it },
                onSave = {
                    focusManager.clearFocus()
                    val result = validateProfile(fullName, studentId)
                    val nextSaveCount = if (result is ProfileValidationResult.Valid) {
                        saveCount + 1
                    } else {
                        saveCount
                    }
                    saveCount = nextSaveCount
                    statusText = profileStateStatusText(
                        result = result,
                        mode = studyMode,
                        receiveUpdates = receiveUpdates,
                        saveCount = nextSaveCount
                    )
                }
            )
            StateStatusCard(statusText)
            StateDebugPanel(uiState)
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun StateHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "State hồ sơ sinh viên",
            color = Color(0xFF102A43),
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "remember, event, callback và state hoisting",
            color = Color(0xFF5B6B78),
            fontSize = 16.sp,
            lineHeight = 22.sp
        )
    }
}

@Composable
private fun ProfileStateForm(
    uiState: ProfileStateUi,
    onFullNameChange: (String) -> Unit,
    onStudentIdChange: (String) -> Unit,
    onModeChange: (StudyMode) -> Unit,
    onReceiveUpdatesChange: (Boolean) -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.fullName,
                onValueChange = onFullNameChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter5FullNameInput"),
                label = { Text("Họ và tên") },
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.studentId,
                onValueChange = onStudentIdChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter5StudentIdInput"),
                label = { Text("Mã sinh viên") },
                singleLine = true
            )
            StudyModeSelector(
                selectedMode = uiState.mode,
                onModeChange = onModeChange
            )
            ReceiveUpdatesRow(
                checked = uiState.receiveUpdates,
                onCheckedChange = onReceiveUpdatesChange
            )
            Button(
                onClick = onSave,
                enabled = uiState.canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Lưu hồ sơ", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StudyModeSelector(
    selectedMode: StudyMode,
    onModeChange: (StudyMode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Hình thức học", color = Color(0xFF334E68), fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudyMode.entries.forEach { mode ->
                FilterChip(
                    selected = selectedMode == mode,
                    onClick = { onModeChange(mode) },
                    label = { Text(mode.label) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ReceiveUpdatesRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF7F9FC), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag("receiveUpdatesCheckbox")
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Nhận thông báo bài thực hành",
                color = Color(0xFF243B53),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (checked) "Đã bật nhắc lịch" else "Chưa bật nhắc lịch",
                color = Color(0xFF6886A8),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun StateStatusCard(statusText: String) {
    val isError = statusText.startsWith("Chưa lưu được")
    val background = if (isError) Color(0xFFFDECEC) else Color(0xFFE7F5EA)
    val foreground = if (isError) Color(0xFFB3261E) else Color(0xFF176B36)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = background,
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = statusText,
            modifier = Modifier.padding(16.dp),
            color = foreground,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun StateDebugPanel(uiState: ProfileStateUi) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFE5F0FF),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "State đang điều khiển UI",
                color = Color(0xFF12549A),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            DebugLine("canSave", uiState.canSave.toString())
            DebugLine("studentId", uiState.studentId.ifBlank { "<empty>" })
            DebugLine("summary", uiState.summaryLine)
        }
    }
}

@Composable
private fun DebugLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            modifier = Modifier.weight(0.34f),
            color = Color(0xFF486581),
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            modifier = Modifier.weight(0.66f),
            color = Color(0xFF102A43),
            fontFamily = FontFamily.Monospace
        )
    }
}

private fun profileStateStatusText(
    result: ProfileValidationResult,
    mode: StudyMode,
    receiveUpdates: Boolean,
    saveCount: Int
): String = when (result) {
    is ProfileValidationResult.Valid -> {
        val notificationText = if (receiveUpdates) {
            "có nhận thông báo"
        } else {
            "không nhận thông báo"
        }
        "Đã lưu lần $saveCount: ${result.profile.displayLine()}. " +
            "Hình thức: ${mode.label}, $notificationText."
    }

    ProfileValidationResult.MissingName -> "Chưa lưu được: cần nhập họ và tên."
    ProfileValidationResult.MissingStudentId -> "Chưa lưu được: cần nhập mã sinh viên."
    is ProfileValidationResult.InvalidStudentId ->
        "Chưa lưu được: mã sinh viên '${result.rawValue}' chưa đúng định dạng."
}
