package id.imani.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "worship_activities")
data class ActivityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val trackingType: String,
    val unit: String? = null,
    val targetValue: Double? = null,
    val frequency: String = "DAILY",
    val createdAt: Long,
    val updatedAt: Long,
    val isArchived: Boolean = false
)
