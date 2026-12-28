package id.imani.app.data.repository

import id.imani.app.data.local.dao.ReflectionDao
import id.imani.app.data.local.entity.ReflectionEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.UUID

class ReflectionRepository(
    private val reflectionDao: ReflectionDao
) {
    fun observeAll(): Flow<List<ReflectionEntity>> = reflectionDao.observeAll()

    suspend fun createEntry(
        title: String?,
        content: String,
        entryDate: String = LocalDate.now().toString(),
        nowMillis: Long = System.currentTimeMillis()
    ): ReflectionEntity {
        val trimmedContent = content.trim()
        require(trimmedContent.isNotEmpty()) { "Isi jurnal tidak boleh kosong." }

        val entry = ReflectionEntity(
            id = UUID.randomUUID().toString(),
            entryDate = entryDate,
            title = title?.trim()?.takeIf { it.isNotEmpty() },
            content = trimmedContent,
            linkedLessonId = null,
            createdAt = nowMillis,
            updatedAt = nowMillis,
            isDeleted = false
        )
        reflectionDao.upsert(entry)
        return entry
    }

    suspend fun updateEntry(
        entryId: String,
        title: String?,
        content: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val trimmedContent = content.trim()
        require(trimmedContent.isNotEmpty()) { "Isi jurnal tidak boleh kosong." }

        val existing = reflectionDao.getById(entryId) ?: return
        if (existing.isDeleted) return

        reflectionDao.upsert(
            existing.copy(
                title = title?.trim()?.takeIf { it.isNotEmpty() },
                content = trimmedContent,
                updatedAt = nowMillis
            )
        )
    }

    suspend fun deleteEntry(
        entryId: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        reflectionDao.markDeleted(entryId, nowMillis)
    }
}
