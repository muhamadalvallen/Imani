package id.imani.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sync_queue",
    indices = [Index(value = ["createdAt"])]
)
data class SyncQueueEntity(
    @PrimaryKey val id: String,
    val collectionName: String,
    val documentId: String,
    val operation: String,
    /** JSON payload for the pending remote write. Do not store secrets or auth tokens here. */
    val payloadJson: String,
    val createdAt: Long,
    val attemptCount: Int = 0
)
