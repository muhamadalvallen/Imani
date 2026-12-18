package id.imani.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import id.imani.app.data.local.entity.ActivityLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs WHERE activityId = :activityId AND isDeleted = 0 ORDER BY logDate DESC")
    fun observeLogs(activityId: String): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE logDate = :date AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeLogsForDate(date: String): Flow<List<ActivityLogEntity>>

    @Upsert
    suspend fun upsert(log: ActivityLogEntity)

    @Query("UPDATE activity_logs SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :logId")
    suspend fun markDeleted(logId: String, updatedAt: Long)
}
