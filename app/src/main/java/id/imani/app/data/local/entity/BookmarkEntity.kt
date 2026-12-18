package id.imani.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bookmarks",
    indices = [Index(value = ["lessonId"], unique = true)]
)
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val createdAt: Long
)
