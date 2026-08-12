package vn.ictu.mobile.chapter6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import vn.ictu.mobile.ui.components.DemoHeader
import vn.ictu.mobile.ui.components.StatusKind
import vn.ictu.mobile.ui.components.StatusPanel
import vn.ictu.mobile.ui.theme.BrandTeal
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme
import vn.ictu.mobile.ui.theme.ScreenBackground
import vn.ictu.mobile.ui.theme.TextSecondary

enum class StudyFilter(val label: String) {
    All("Tất cả"),
    OnCampus("Trực tiếp"),
    Online("Trực tuyến"),
    SelfStudy("Tự học");

    companion object {
        fun fromValue(value: String?): StudyFilter =
            entries.firstOrNull { it.name == value || it.label == value } ?: All
    }
}

data class CourseProfile(
    val id: String,
    val fullName: String,
    val mode: StudyFilter,
    val lessonCount: Int,
    val progress: Int
)

val chapter6Profiles = listOf(
    CourseProfile("DTC225101234", "Đoàn Ngọc Phương", StudyFilter.OnCampus, 4, 80),
    CourseProfile("DTC225101111", "Nguyễn Thị Dung", StudyFilter.Online, 3, 65),
    CourseProfile("DTC225101999", "Nguyễn Thu Phương", StudyFilter.SelfStudy, 5, 92),
    CourseProfile("DTC225101222", "Trần Minh Đức", StudyFilter.Online, 2, 55),
    CourseProfile("DTC225101333", "Lê Hoàng Anh", StudyFilter.OnCampus, 4, 75)
)

// Tên cũ được giữ lại để các bài kiểm thử hoặc bài tập đã tạo trước đó vẫn chạy.
val courseProfiles: List<CourseProfile> = chapter6Profiles

fun filterProfiles(
    profiles: List<CourseProfile>,
    filter: StudyFilter
): List<CourseProfile> =
    if (filter == StudyFilter.All) profiles else profiles.filter { it.mode == filter }

object Chapter6Route {
    const val List = "profiles"
    const val Detail = "profileDetail"
    const val Empty = "emptyProfiles"
    const val Loading = "loadingProfiles"
    const val Error = "errorProfiles"
}

class Chapter6ListNavigationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val startRoute = intent.getStringExtra("demo_route") ?: Chapter6Route.List
        val initialFilter = StudyFilter.fromValue(intent.getStringExtra("demo_filter"))

        setContent {
            MobileProgrammingDemoTheme {
                Chapter6App(startRoute = startRoute, initialFilter = initialFilter)
            }
        }
    }
}

@Composable
fun Chapter6App(
    startRoute: String = Chapter6Route.List,
    initialFilter: StudyFilter = StudyFilter.All
) {
    val navController = rememberNavController()

    Surface(modifier = Modifier.fillMaxSize(), color = ScreenBackground) {
        NavHost(
            navController = navController,
            startDestination = startRoute,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Chapter6Route.List) {
                ProfileListScreen(
                    initialFilter = initialFilter,
                    onOpenDetail = { profileId ->
                        navController.navigate("${Chapter6Route.Detail}/$profileId")
                    },
                    onOpenState = navController::navigate
                )
            }
            composable(
                route = "${Chapter6Route.Detail}/{profileId}",
                arguments = listOf(
                    navArgument("profileId") { type = NavType.StringType }
                )
            ) { entry ->
                val profileId = entry.arguments?.getString("profileId").orEmpty()
                ProfileDetailScreen(
                    profileId = profileId,
                    profile = chapter6Profiles.firstOrNull { it.id == profileId },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Chapter6Route.Empty) {
                ProfileStateScreen(
                    route = Chapter6Route.Empty,
                    title = "Chưa có hồ sơ",
                    message = "Không có dữ liệu phù hợp với điều kiện đang chọn.",
                    kind = StatusKind.Warning,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Chapter6Route.Loading) {
                ProfileStateScreen(
                    route = Chapter6Route.Loading,
                    title = "Đang tải dữ liệu",
                    message = "Ứng dụng đang chờ danh sách hồ sơ sẵn sàng.",
                    loading = true,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Chapter6Route.Error) {
                ProfileStateScreen(
                    route = Chapter6Route.Error,
                    title = "Không thể tải danh sách",
                    message = "Đã xảy ra lỗi mô phỏng. Hãy quay lại và thử lại.",
                    kind = StatusKind.Error,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun ProfileListScreen(
    initialFilter: StudyFilter,
    onOpenDetail: (String) -> Unit,
    onOpenState: (String) -> Unit
) {
    var selectedFilterName by rememberSaveable { mutableStateOf(initialFilter.name) }
    val selectedFilter = StudyFilter.fromValue(selectedFilterName)
    val filteredProfiles = filterProfiles(chapter6Profiles, selectedFilter)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DemoHeader(
            title = "Danh sách và điều hướng",
            subtitle = "LazyColumn, LazyRow và Navigation Compose",
            meta = "route hiện tại: ${Chapter6Route.List}"
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(StudyFilter.entries, key = { it.label }) { filter ->
                FilterChipButton(
                    filter = filter,
                    selected = filter == selectedFilter,
                    onClick = { selectedFilterName = filter.name }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StateRouteButton("Rỗng", Modifier.weight(1f)) {
                onOpenState(Chapter6Route.Empty)
            }
            StateRouteButton("Loading", Modifier.weight(1f)) {
                onOpenState(Chapter6Route.Loading)
            }
            StateRouteButton("Lỗi", Modifier.weight(1f)) {
                onOpenState(Chapter6Route.Error)
            }
        }
        Text(
            text = "Hồ sơ theo dõi (${filteredProfiles.size})",
            color = Color(0xFF243B53),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(
                items = filteredProfiles,
                key = { profile -> profile.id }
            ) { profile ->
                ProfileListItem(
                    profile = profile,
                    onClick = { onOpenDetail(profile.id) }
                )
            }
        }
    }
}

@Composable
private fun FilterChipButton(
    filter: StudyFilter,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(filter.label, fontWeight = FontWeight.SemiBold) },
        modifier = Modifier
            .height(46.dp)
            .testTag("filter-${filter.name}")
    )
}

@Composable
private fun StateRouteButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF334E68))
    ) {
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProfileListItem(
    profile: CourseProfile,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = profile.fullName,
                    color = Color(0xFF102A43),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "${profile.progress}%",
                    color = BrandTeal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            Text(text = profile.id, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallTag(text = profile.mode.label)
                SmallTag(text = "${profile.lessonCount} bài")
            }
        }
    }
}

@Composable
private fun SmallTag(text: String) {
    AssistChip(onClick = {}, label = { Text(text) })
}

@Composable
private fun ProfileDetailScreen(
    profileId: String,
    profile: CourseProfile?,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DemoHeader(
            title = "Danh sách và điều hướng",
            subtitle = "LazyColumn, LazyRow và Navigation Compose",
            meta = "route hiện tại: ${Chapter6Route.Detail}/{profileId}"
        )
        OutlinedButton(onClick = onBack) {
            Text("← Quay lại danh sách", fontWeight = FontWeight.SemiBold)
        }

        if (profile == null) {
            StatusPanel(
                text = "Không tìm thấy hồ sơ có mã '$profileId'.",
                kind = StatusKind.Error
            )
        } else {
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
                    Text(
                        text = profile.fullName,
                        color = Color(0xFF102A43),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("${profile.id} - ${profile.fullName}", color = TextSecondary)
                    DetailLine("Hình thức học", profile.mode.label)
                    DetailLine("Số bài theo dõi", profile.lessonCount.toString())
                    DetailLine("Tiến độ", "${profile.progress}%")
                }
            }
        }

        StatusPanel(
            text = buildString {
                appendLine("Navigation state")
                appendLine("route=${Chapter6Route.Detail}/{profileId}")
                append("profileId=$profileId; result=${if (profile == null) "not-found" else "found"}")
            }
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary)
        Text(value, color = Color(0xFF102A43), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProfileStateScreen(
    route: String,
    title: String,
    message: String,
    kind: StatusKind = StatusKind.Info,
    loading: Boolean = false,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DemoHeader(
            title = "Danh sách và điều hướng",
            subtitle = "LazyColumn, LazyRow và Navigation Compose",
            meta = "route hiện tại: $route"
        )
        OutlinedButton(onClick = onBack) {
            Text("← Quay lại", fontWeight = FontWeight.SemiBold)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator()
                }
                Text(
                    text = title,
                    color = Color(0xFF102A43),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(text = message, color = TextSecondary, fontSize = 17.sp)
            }
        }
        StatusPanel(
            text = "Navigation state\nroute=$route\nstate-screen=true",
            kind = kind
        )
    }
}
