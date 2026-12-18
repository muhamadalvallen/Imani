package id.imani.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import id.imani.app.data.local.entity.LessonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons WHERE isPublished = 1 ORDER BY category, title")
    fun observePublishedLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId LIMIT 1")
    suspend fun getById(lessonId: String): LessonEntity?

    @Upsert
    suspend fun upsertAll(lessons: List<LessonEntity>)
}
