package id.imani.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import id.imani.app.data.local.entity.ReflectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReflectionDao {
    @Query("SELECT * FROM reflections WHERE isDeleted = 0 ORDER BY entryDate DESC, updatedAt DESC")
    fun observeAll(): Flow<List<ReflectionEntity>>

    @Query("SELECT * FROM reflections WHERE id = :entryId LIMIT 1")
    suspend fun getById(entryId: String): ReflectionEntity?

    @Upsert
    suspend fun upsert(entry: ReflectionEntity)

    @Query("UPDATE reflections SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :entryId")
    suspend fun markDeleted(entryId: String, updatedAt: Long)
}
