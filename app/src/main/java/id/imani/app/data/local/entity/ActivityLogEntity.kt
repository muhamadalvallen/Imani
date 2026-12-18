package id.imani.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_logs",
    foreignKeys = [
        ForeignKey(
            entity = ActivityEntity::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["activityId", "logDate"], unique = true)]
)
data class ActivityLogEntity(
    /** Prefer deterministic daily IDs (e.g. "${activityId}_${logDate}") to prevent duplicates. */
    @PrimaryKey val id: String,
    val activityId: String,
    /** Store as ISO-8601 date (yyyy-MM-dd) to avoid timezone ambiguity for daily logs. */
    val logDate: String,
    val value: Double? = null,
    val note: String? = null,
    val updatedAt: Long,
    val isDeleted: Boolean = false
) {
    companion object {
        fun dailyId(activityId: String, logDate: String): String = "${activityId}_${logDate}"
    }
}
