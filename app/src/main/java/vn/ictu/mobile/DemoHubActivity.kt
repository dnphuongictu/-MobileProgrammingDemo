package vn.ictu.mobile

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.ictu.mobile.capstone.IctuMarketDemoActivity
import vn.ictu.mobile.chapter1.Chapter1FirstAppActivity
import vn.ictu.mobile.chapter3.Chapter3ProfileActivity
import vn.ictu.mobile.chapter4.Chapter4ComposeActivity
import vn.ictu.mobile.chapter5.Chapter5StateActivity
import vn.ictu.mobile.chapter6.Chapter6ListNavigationActivity
import vn.ictu.mobile.chapter7.Chapter7RoomActivity
import vn.ictu.mobile.chapter8.Chapter8ViewModelActivity
import vn.ictu.mobile.chapter9.Chapter9NetworkActivity
import vn.ictu.mobile.ui.components.DemoCard
import vn.ictu.mobile.ui.components.DemoHeader
import vn.ictu.mobile.ui.theme.*

data class ChapterDemo(val number: String, val title: String, val topic: String, val activity: Class<*>)

class DemoHubActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val demos = listOf(
            ChapterDemo("01", "Ứng dụng Android đầu tiên", "Project, Compose và Hello World", Chapter1FirstAppActivity::class.java),
            ChapterDemo("02", "Hồ sơ sinh viên", "XML, View và sự kiện cơ bản", MainActivity::class.java),
            ChapterDemo("03", "Kiểm tra hồ sơ", "Kotlin, mô hình dữ liệu và sealed state", Chapter3ProfileActivity::class.java),
            ChapterDemo("04", "Compose cơ bản", "Composable, Modifier và Preview", Chapter4ComposeActivity::class.java),
            ChapterDemo("05", "State và sự kiện", "remember, callback và state hoisting", Chapter5StateActivity::class.java),
            ChapterDemo("06", "Danh sách và điều hướng", "LazyColumn, bộ lọc và Navigation", Chapter6ListNavigationActivity::class.java),
            ChapterDemo("07", "Lưu trữ với Room", "Entity, DAO và CRUD", Chapter7RoomActivity::class.java),
            ChapterDemo("08", "MVVM và ViewModel", "StateFlow, lifecycle và repository", Chapter8ViewModelActivity::class.java),
            ChapterDemo("09", "Kết nối mạng", "Retrofit, JSON và retry", Chapter9NetworkActivity::class.java),
            ChapterDemo("Đồ án", "ICTU Market", "Mini project tổng hợp", IctuMarketDemoActivity::class.java)
        )
        setContent { MobileProgrammingDemoTheme { DemoHub(demos) { startActivity(Intent(this, it.activity)) } } }
    }
}

@Composable
private fun DemoHub(demos: List<ChapterDemo>, onOpen: (ChapterDemo) -> Unit) {
    Scaffold(containerColor = ScreenBackground) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp), contentPadding = PaddingValues(vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { DemoHeader("Mobile Programming Demo", "Project thực hành xuyên suốt giáo trình", "Chọn một chương để chạy kịch bản") }
            items(demos) { demo ->
                DemoCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("CHƯƠNG ${demo.number}", color = BrandBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(demo.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(demo.topic, color = TextSecondary)
                        }
                        IconButton(onClick = { onOpen(demo) }) { Icon(Icons.Default.ArrowForward, "Mở ${demo.title}", tint = BrandBlue) }
                    }
                }
            }
        }
    }
}
