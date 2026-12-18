package id.imani.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val content: String,
    val estimatedReadMinutes: Int,
    val contentVersion: Int,
    val updatedAt: Long,
    val isPublished: Boolean = true
)
