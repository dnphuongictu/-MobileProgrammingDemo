package vn.ictu.mobile.chapter7

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import vn.ictu.mobile.ui.components.DemoCard
import vn.ictu.mobile.ui.components.DemoHeader
import vn.ictu.mobile.ui.components.StatusKind
import vn.ictu.mobile.ui.components.StatusPanel
import vn.ictu.mobile.ui.theme.BrandBlueDark
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme
import vn.ictu.mobile.ui.theme.SuccessBackground
import vn.ictu.mobile.ui.theme.SuccessText
import vn.ictu.mobile.ui.theme.TextPrimary
import vn.ictu.mobile.ui.theme.TextSecondary
import vn.ictu.mobile.ui.theme.WarningBackground
import vn.ictu.mobile.ui.theme.WarningText

@Entity(tableName = "practice_notes")
data class PracticeNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val done: Boolean,
    val updatedAt: Long
)

@Dao
interface PracticeNoteDao {
    @Query("SELECT * FROM practice_notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<PracticeNoteEntity>>

    @Query("SELECT * FROM practice_notes ORDER BY updatedAt DESC")
    suspend fun getAll(): List<PracticeNoteEntity>

    @Query("SELECT * FROM practice_notes WHERE done = :done ORDER BY updatedAt DESC")
    suspend fun getByDone(done: Boolean): List<PracticeNoteEntity>

    @Query("SELECT * FROM practice_notes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): PracticeNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: PracticeNoteEntity): Long

    @Update
    suspend fun update(note: PracticeNoteEntity)

    @Delete
    suspend fun delete(note: PracticeNoteEntity)

    @Query("DELETE FROM practice_notes")
    suspend fun deleteAll()
}

@Database(
    entities = [PracticeNoteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class Chapter7Database : RoomDatabase() {
    abstract fun practiceNoteDao(): PracticeNoteDao

    companion object {
        @Volatile
        private var instance: Chapter7Database? = null

        fun getInstance(context: Context): Chapter7Database =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    Chapter7Database::class.java,
                    "chapter7-room-demo.db"
                ).build().also { instance = it }
            }
    }
}

enum class RoomScenario(val value: String, val label: String) {
    List("list", "Danh sách"),
    Completed("completed", "Hoàn thành"),
    Pending("pending", "Chưa xong"),
    Insert("insert", "Thêm mới"),
    Update("update", "Cập nhật"),
    Delete("delete", "Xóa"),
    Empty("empty", "Rỗng"),
    Detail("detail", "Chi tiết"),
    Restart("restart", "Mở lại app"),
    Debug("debug", "SQLite/Room");

    companion object {
        fun fromValue(value: String?): RoomScenario =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: List
    }
}

data class RoomScreenState(
    val scenario: RoomScenario,
    val notes: List<PracticeNoteEntity> = emptyList(),
    val detail: PracticeNoteEntity? = null,
    val statusText: String = "Đang đọc dữ liệu từ Room...",
    val queryText: String = "",
    val statusKind: StatusKind = StatusKind.Info
)

val chapter7BaseNotes = listOf(
    PracticeNoteEntity(47, "Ôn Entity và DAO", "Room", true, 1_700_000_400),
    PracticeNoteEntity(48, "Viết truy vấn danh sách", "SQLite", false, 1_700_000_300),
    PracticeNoteEntity(49, "Kiểm tra update dữ liệu", "CRUD", false, 1_700_000_200),
    PracticeNoteEntity(50, "Chụp màn hình Room", "Giáo trình", true, 1_700_000_100)
)

class PracticeNoteRepository(
    private val database: Chapter7Database
) {
    private val dao = database.practiceNoteDao()

    fun observeAllNotes(): Flow<List<PracticeNoteEntity>> = dao.observeAll()

    suspend fun addNote(title: String, category: String): Long =
        dao.insert(
            PracticeNoteEntity(
                title = title,
                category = category,
                done = false,
                updatedAt = 1_700_000_500
            )
        )

    suspend fun markDone(note: PracticeNoteEntity) {
        dao.update(note.copy(done = true, updatedAt = 1_700_000_600))
    }

    suspend fun removeNote(note: PracticeNoteEntity) {
        dao.delete(note)
    }

    suspend fun prepareScenario(scenario: RoomScenario): RoomScreenState =
        withContext(Dispatchers.IO) {
            if (scenario != RoomScenario.Restart) resetBaseNotes()

            when (scenario) {
                RoomScenario.List -> screenState(
                    scenario,
                    dao.getAll(),
                    "Đã đọc toàn bộ ghi chú từ Room."
                )

                RoomScenario.Completed -> screenState(
                    scenario,
                    dao.getByDone(true),
                    "Truy vấn các ghi chú đã hoàn thành.",
                    "SELECT * FROM practice_notes WHERE done = 1"
                )

                RoomScenario.Pending -> screenState(
                    scenario,
                    dao.getByDone(false),
                    "Truy vấn các ghi chú chưa hoàn thành.",
                    "SELECT * FROM practice_notes WHERE done = 0"
                )

                RoomScenario.Insert -> {
                    val insertedId = addNote("Chụp ảnh minh họa Room", "Giáo trình")
                    screenState(
                        scenario,
                        dao.getAll(),
                        "Đã insert ghi chú mới với id=$insertedId."
                    )
                }

                RoomScenario.Update -> {
                    dao.getById(48)?.let { markDone(it) }
                    screenState(
                        scenario,
                        dao.getAll(),
                        "Đã update 'Viết truy vấn danh sách' thành hoàn thành."
                    )
                }

                RoomScenario.Delete -> {
                    dao.getById(47)?.let { removeNote(it) }
                    screenState(
                        scenario,
                        dao.getAll(),
                        "Đã delete ghi chú 'Ôn Entity và DAO'."
                    )
                }

                RoomScenario.Empty -> {
                    dao.deleteAll()
                    screenState(
                        scenario,
                        emptyList(),
                        "Bảng practice_notes chưa có bản ghi.",
                        "SELECT * FROM practice_notes  →  rows=0",
                        StatusKind.Warning
                    )
                }

                RoomScenario.Detail -> {
                    val note = dao.getById(47)
                    screenState(
                        scenario,
                        dao.getAll(),
                        "Đọc một bản ghi bằng khóa chính id=47.",
                        "SELECT * FROM practice_notes WHERE id = 47 LIMIT 1",
                        detail = note
                    )
                }

                RoomScenario.Restart -> screenState(
                    scenario,
                    dao.getAll(),
                    "Dữ liệu vẫn được đọc từ file chapter7-room-demo.db."
                )

                RoomScenario.Debug -> screenState(
                    scenario,
                    dao.getAll(),
                    "Entity, DAO và RoomDatabase đang cùng làm việc trên SQLite."
                )
            }
        }

    private suspend fun resetBaseNotes() {
        dao.deleteAll()
        chapter7BaseNotes.forEach { dao.insert(it) }
    }

    private fun screenState(
        scenario: RoomScenario,
        notes: List<PracticeNoteEntity>,
        statusText: String,
        queryText: String = "SELECT * FROM practice_notes ORDER BY updatedAt DESC",
        statusKind: StatusKind = StatusKind.Success,
        detail: PracticeNoteEntity? = null
    ) = RoomScreenState(
        scenario = scenario,
        notes = notes,
        detail = detail,
        statusText = statusText,
        queryText = queryText,
        statusKind = statusKind
    )
}

class Chapter7RoomActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = PracticeNoteRepository(Chapter7Database.getInstance(this))
        val scenario = RoomScenario.fromValue(intent.getStringExtra("demo_scenario"))
        setContent {
            MobileProgrammingDemoTheme {
                Chapter7RoomScreen(repository = repository, scenario = scenario)
            }
        }
    }
}

@Composable
fun Chapter7RoomScreen(
    repository: PracticeNoteRepository,
    scenario: RoomScenario,
    modifier: Modifier = Modifier
) {
    var uiState by remember { mutableStateOf(RoomScreenState(scenario = scenario)) }

    LaunchedEffect(scenario) {
        uiState = repository.prepareScenario(scenario)
    }

    Chapter7RoomContent(uiState = uiState, modifier = modifier)
}

@Composable
private fun Chapter7RoomContent(
    uiState: RoomScreenState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DemoHeader(
            title = "Lưu trữ cục bộ với Room",
            subtitle = "SQLite, Entity, DAO, Database và CRUD",
            meta = "kịch bản: ${uiState.scenario.label}; bản ghi: ${uiState.notes.size}"
        )

        StatusPanel(
            text = listOf(uiState.statusText, uiState.queryText)
                .filter { it.isNotBlank() }
                .joinToString("\n"),
            kind = uiState.statusKind
        )

        uiState.detail?.let { PracticeNoteDetail(it) }

        if (uiState.notes.isEmpty()) {
            DemoCard {
                Text("Chưa có ghi chú", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(
                    "Không có dữ liệu phù hợp trong SQLite. Hãy thêm ghi chú hoặc chọn kịch bản khác.",
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.notes, key = { it.id }) { note ->
                    PracticeNoteCard(note)
                }
            }
        }
    }
}

@Composable
private fun PracticeNoteDetail(note: PracticeNoteEntity) {
    DemoCard {
        Text("Chi tiết bản ghi", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        DetailRow("id", note.id.toString())
        DetailRow("title", note.title)
        DetailRow("done", note.done.toString())
        DetailRow("category", note.category)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextSecondary)
        Text(value, color = TextPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PracticeNoteCard(note: PracticeNoteEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    note.title,
                    modifier = Modifier.weight(1f),
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    if (note.done) "DONE" else "TODO",
                    color = if (note.done) SuccessText else WarningText,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DataChip("id=${note.id}", note.done)
                DataChip(note.category, note.done)
                DataChip("updated=${note.updatedAt}", note.done)
            }
        }
    }
}

@Composable
private fun DataChip(text: String, completed: Boolean) {
    Surface(
        color = if (completed) SuccessBackground else WarningBackground,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            color = if (completed) SuccessText else BrandBlueDark,
            fontSize = 13.sp
        )
    }
}
