package vn.ictu.mobile.chapter4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.ictu.mobile.R
import vn.ictu.mobile.chapter3.ProfileValidationResult
import vn.ictu.mobile.chapter3.validateProfile
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme

class Chapter4ComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialName = intent.getStringExtra("demo_name") ?: "Đoàn Ngọc Phương"
        val initialStudentId = intent.getStringExtra("demo_student_id") ?: "DTC225101234"

        setContent {
            MobileProgrammingDemoTheme {
                StudentProfileComposeScreen(
                    initialName = initialName,
                    initialStudentId = initialStudentId,
                    autoSave = intent.getBooleanExtra("demo_auto_save", false)
                )
            }
        }
    }
}

@Composable
fun StudentProfileComposeScreen(
    initialName: String,
    initialStudentId: String,
    autoSave: Boolean,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var fullName by remember { mutableStateOf(initialName) }
    var studentId by remember { mutableStateOf(initialStudentId) }
    var statusText by remember {
        mutableStateOf(
            if (autoSave) {
                profileStatusText(validateProfile(initialName, initialStudentId))
            } else {
                "Chưa có dữ liệu. Hãy nhập thông tin và bấm Lưu hồ sơ."
            }
        )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color(0xFFF5F7FA)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileHeader()
            Spacer(modifier = Modifier.height(20.dp))
            ProfileFormCard(
                fullName = fullName,
                studentId = studentId,
                onFullNameChange = { fullName = it },
                onStudentIdChange = { studentId = it },
                onSave = {
                    focusManager.clearFocus()
                    statusText = profileStatusText(validateProfile(fullName, studentId))
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
            StatusMessage(statusText = statusText)
            Spacer(modifier = Modifier.height(12.dp))
            ComposeConceptRow()
        }
    }
}

@Composable
private fun ProfileHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(Color(0xFFE3F2FD)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_student_profile),
                contentDescription = "Biểu tượng hồ sơ sinh viên",
                modifier = Modifier.size(72.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Hồ sơ sinh viên",
            color = Color(0xFF1F2937),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Ví dụ Compose: UI là hàm của trạng thái",
            color = Color(0xFF6B7280),
            fontSize = 14.sp
        )
    }
}

@Composable
private fun ProfileFormCard(
    fullName: String,
    studentId: String,
    onFullNameChange: (String) -> Unit,
    onStudentIdChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = fullName,
                onValueChange = onFullNameChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fullNameInput"),
                label = { Text("Họ và tên") },
                singleLine = true
            )
            OutlinedTextField(
                value = studentId,
                onValueChange = onStudentIdChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studentIdInput"),
                label = { Text("Mã sinh viên") },
                singleLine = true
            )
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Lưu hồ sơ", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StatusMessage(statusText: String) {
    val isSuccess = statusText.startsWith("Đã lưu")
    val isError = statusText.startsWith("Cần nhập") || statusText.startsWith("Mã sinh viên không")
    val backgroundColor = when {
        isSuccess -> Color(0xFFE7F5EA)
        isError -> Color(0xFFFDEBEC)
        else -> Color(0xFFE5F0FF)
    }
    val textColor = when {
        isSuccess -> Color(0xFF176B36)
        isError -> Color(0xFFB3261E)
        else -> Color(0xFF12549A)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = backgroundColor,
        shape = MaterialTheme.shapes.medium
    ) {
        Text(
            text = statusText,
            modifier = Modifier.padding(14.dp),
            color = textColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ComposeConceptRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ConceptChip(text = "State", modifier = Modifier.weight(1f))
        ConceptChip(text = "Composable", modifier = Modifier.weight(1f))
        ConceptChip(text = "Modifier", modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ConceptChip(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(Color(0xFFE3F2FD))
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color(0xFF0B5CAD),
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun profileStatusText(result: ProfileValidationResult): String = when (result) {
    is ProfileValidationResult.Valid -> "Đã lưu hồ sơ: ${result.profile.displayLine()}"
    ProfileValidationResult.MissingName -> "Cần nhập họ tên"
    ProfileValidationResult.MissingStudentId -> "Cần nhập mã sinh viên"
    is ProfileValidationResult.InvalidStudentId ->
        "Mã sinh viên không hợp lệ: ${result.rawValue}"
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun StudentProfileComposeScreenPreview() {
    MobileProgrammingDemoTheme {
        StudentProfileComposeScreen(
            initialName = "Đoàn Ngọc Phương",
            initialStudentId = "DTC225101234",
            autoSave = false
        )
    }
}
