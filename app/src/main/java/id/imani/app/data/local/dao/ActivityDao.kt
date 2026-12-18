package id.imani.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import id.imani.app.data.local.entity.ActivityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Query("SELECT * FROM worship_activities WHERE isArchived = 0 ORDER BY createdAt DESC")
    fun observeActiveActivities(): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM worship_activities WHERE id = :activityId LIMIT 1")
    suspend fun getById(activityId: String): ActivityEntity?

    @Upsert
    suspend fun upsert(activity: ActivityEntity)

    @Query("UPDATE worship_activities SET isArchived = 1, updatedAt = :updatedAt WHERE id = :activityId")
    suspend fun archive(activityId: String, updatedAt: Long)
}
