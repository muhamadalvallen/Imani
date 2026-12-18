package id.imani.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "source_references",
    indices = [Index(value = ["lessonId"])]
)
data class SourceReferenceEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val sourceType: String,
    val citation: String,
    val url: String? = null,
    val verifiedAt: Long? = null
)
