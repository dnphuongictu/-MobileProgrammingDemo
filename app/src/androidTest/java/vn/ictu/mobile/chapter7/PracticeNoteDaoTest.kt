package vn.ictu.mobile.chapter7

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PracticeNoteDaoTest {
    private lateinit var database: Chapter7Database
    private lateinit var dao: PracticeNoteDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            Chapter7Database::class.java
        ).allowMainThreadQueries().build()
        dao = database.practiceNoteDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertAndQuery_ordersNewestFirstAndFiltersDone() = runBlocking {
        dao.insert(note(id = 1, done = true, updatedAt = 100))
        dao.insert(note(id = 2, done = false, updatedAt = 300))
        dao.insert(note(id = 3, done = true, updatedAt = 200))

        assertEquals(listOf(2, 3, 1), dao.getAll().map { it.id })
        assertEquals(listOf(3, 1), dao.getByDone(true).map { it.id })
        assertEquals(listOf(2), dao.getByDone(false).map { it.id })
    }

    @Test
    fun updateAndDelete_areVisibleWhenReadingAgain() = runBlocking {
        val original = note(id = 47, done = false, updatedAt = 100)
        dao.insert(original)

        dao.update(original.copy(done = true, updatedAt = 400))
        val updated = dao.getById(47)
        assertEquals(true, updated?.done)
        assertEquals(400L, updated?.updatedAt)

        dao.delete(updated!!)
        assertNull(dao.getById(47))
        assertTrue(dao.getAll().isEmpty())
    }

    private fun note(
        id: Int,
        done: Boolean,
        updatedAt: Long
    ) = PracticeNoteEntity(
        id = id,
        title = "Ghi chú $id",
        category = "Room",
        done = done,
        updatedAt = updatedAt
    )
}
