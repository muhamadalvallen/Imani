package id.imani.app.data.repository

import id.imani.app.data.local.dao.ReflectionDao
import id.imani.app.data.local.entity.ReflectionEntity
import id.imani.app.ui.screens.ValidationResult
import id.imani.app.ui.screens.validateReflectionInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReflectionRepositoryTest {

    private class FakeReflectionDao : ReflectionDao {
        private val items = MutableStateFlow<Map<String, ReflectionEntity>>(emptyMap())

        override fun observeAll(): Flow<List<ReflectionEntity>> =
            items.map { map ->
                map.values
                    .filter { !it.isDeleted }
                    .sortedWith(
                        compareByDescending<ReflectionEntity> { it.entryDate }
                            .thenByDescending { it.updatedAt }
                    )
            }

        override suspend fun getById(entryId: String): ReflectionEntity? =
            items.value[entryId]

        override suspend fun upsert(entry: ReflectionEntity) {
            items.value = items.value + (entry.id to entry)
        }

        override suspend fun markDeleted(entryId: String, updatedAt: Long) {
            val existing = items.value[entryId] ?: return
            items.value = items.value + (entryId to existing.copy(isDeleted = true, updatedAt = updatedAt))
        }
    }

    @Test
    fun createUpdateAndSoftDeleteReflection() = runBlocking {
        val dao = FakeReflectionDao()
        val repository = ReflectionRepository(dao)

        val created = repository.createEntry(
            title = "   ",
            content = "  Syukur atas nikmat hari ini  ",
            entryDate = "2026-12-28",
            nowMillis = 100L
        )
        assertNull(created.title)
        assertEquals("Syukur atas nikmat hari ini", created.content)
        assertEquals("2026-12-28", created.entryDate)
        assertNull(created.linkedLessonId)
        assertTrue(created.id.isNotBlank())
        assertEquals(1, repository.observeAll().first().size)

        repository.updateEntry(
            entryId = created.id,
            title = "  Muhasabah Malam  ",
            content = "  Perbaiki shalat tepat waktu  ",
            nowMillis = 200L
        )
        val updated = dao.getById(created.id)
        assertNotNull(updated)
        assertEquals("Muhasabah Malam", updated?.title)
        assertEquals("Perbaiki shalat tepat waktu", updated?.content)
        assertEquals(100L, updated?.createdAt)
        assertEquals(200L, updated?.updatedAt)

        repository.deleteEntry(created.id, nowMillis = 300L)
        assertTrue(repository.observeAll().first().isEmpty())
        val softDeleted = dao.getById(created.id)
        assertTrue(softDeleted?.isDeleted == true)
        assertEquals(300L, softDeleted?.updatedAt)
    }

    @Test
    fun observeAllOrdersNewestFirst() = runBlocking {
        val dao = FakeReflectionDao()
        val repository = ReflectionRepository(dao)

        val older = repository.createEntry(
            title = "Lama",
            content = "Catatan lama",
            entryDate = "2026-12-26",
            nowMillis = 100L
        )
        val sameDayEarlier = repository.createEntry(
            title = "Pagi",
            content = "Catatan pagi",
            entryDate = "2026-12-28",
            nowMillis = 200L
        )
        val sameDayLater = repository.createEntry(
            title = "Malam",
            content = "Catatan malam",
            entryDate = "2026-12-28",
            nowMillis = 300L
        )

        val list = repository.observeAll().first()
        assertEquals(listOf(sameDayLater.id, sameDayEarlier.id, older.id), list.map { it.id })
    }

    @Test
    fun createAndUpdateRejectBlankContent() = runBlocking {
        val dao = FakeReflectionDao()
        val repository = ReflectionRepository(dao)

        var createRejected = false
        try {
            repository.createEntry(title = "Judul", content = "   \n  ", entryDate = "2026-12-28")
        } catch (_: IllegalArgumentException) {
            createRejected = true
        }
        assertTrue(createRejected)
        assertTrue(repository.observeAll().first().isEmpty())

        val valid = repository.createEntry(title = "Judul", content = "Isi valid", entryDate = "2026-12-28")
        var updateRejected = false
        try {
            repository.updateEntry(entryId = valid.id, title = "Judul", content = "   ")
        } catch (_: IllegalArgumentException) {
            updateRejected = true
        }
        assertTrue(updateRejected)
        assertEquals("Isi valid", dao.getById(valid.id)?.content)
    }

    @Test
    fun validateReflectionInputHandlesTitleAndBlankContent() {
        val invalid = validateReflectionInput(title = "Judul", content = "   ")
        assertTrue(invalid is ValidationResult.Invalid)

        val validWithoutTitle = validateReflectionInput(title = "   ", content = "  Alhamdulillah  ")
        assertTrue(validWithoutTitle is ValidationResult.Valid)
        val valueNoTitle = (validWithoutTitle as ValidationResult.Valid).value
        assertNull(valueNoTitle.title)
        assertEquals("Alhamdulillah", valueNoTitle.content)

        val validWithTitle = validateReflectionInput(title = "  Syukur  ", content = "  Isi refleksi  ")
        assertTrue(validWithTitle is ValidationResult.Valid)
        val valueWithTitle = (validWithTitle as ValidationResult.Valid).value
        assertEquals("Syukur", valueWithTitle.title)
        assertEquals("Isi refleksi", valueWithTitle.content)
    }
}
