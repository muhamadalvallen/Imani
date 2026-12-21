package id.imani.app.data.repository

import id.imani.app.data.local.dao.ActivityDao
import id.imani.app.data.local.dao.ActivityLogDao
import id.imani.app.data.local.entity.ActivityEntity
import id.imani.app.data.local.entity.ActivityLogEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class WorshipRepository(
    private val activityDao: ActivityDao,
    private val activityLogDao: ActivityLogDao
) {
    fun observeActiveActivities(): Flow<List<ActivityEntity>> =
        activityDao.observeActiveActivities()

    fun observeLogsForDate(date: String): Flow<List<ActivityLogEntity>> =
        activityLogDao.observeLogsForDate(date)

    fun observeActivityHistory(activityId: String): Flow<List<ActivityLogEntity>> =
        activityLogDao.observeLogs(activityId)

    suspend fun createCustomActivity(
        name: String,
        trackingType: String,
        unit: String? = null,
        targetValue: Double? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): ActivityEntity {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Nama aktivitas tidak boleh kosong" }
        val normalizedType = normalizeTrackingType(trackingType)
        val entity = ActivityEntity(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            category = CATEGORY_CUSTOM,
            trackingType = normalizedType,
            unit = unit?.trim()?.takeIf { it.isNotEmpty() },
            targetValue = if (normalizedType == TYPE_COUNTER) targetValue?.takeIf { it > 0.0 } else null,
            frequency = "DAILY",
            createdAt = nowMillis,
            updatedAt = nowMillis,
            isArchived = false
        )
        activityDao.upsert(entity)
        return entity
    }

    suspend fun updateCustomActivity(
        activityId: String,
        name: String,
        trackingType: String,
        unit: String? = null,
        targetValue: Double? = null,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val existing = activityDao.getById(activityId) ?: return
        if (existing.category == CATEGORY_SALAT_WAJIB) return

        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Nama aktivitas tidak boleh kosong" }
        val normalizedType = normalizeTrackingType(trackingType)

        activityDao.upsert(
            existing.copy(
                name = cleanName,
                trackingType = normalizedType,
                unit = unit?.trim()?.takeIf { it.isNotEmpty() },
                targetValue = if (normalizedType == TYPE_COUNTER) targetValue?.takeIf { it > 0.0 } else null,
                updatedAt = nowMillis
            )
        )
    }

    suspend fun archiveActivity(
        activityId: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        activityDao.archive(activityId, nowMillis)
    }

    suspend fun toggleChecklistLog(
        activityId: String,
        logDate: String,
        isCurrentlyRecorded: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val logId = ActivityLogEntity.dailyId(activityId, logDate)
        if (isCurrentlyRecorded) {
            activityLogDao.markDeleted(logId, nowMillis)
        } else {
            activityLogDao.upsert(
                ActivityLogEntity(
                    id = logId,
                    activityId = activityId,
                    logDate = logDate,
                    value = 1.0,
                    note = null,
                    updatedAt = nowMillis,
                    isDeleted = false
                )
            )
        }
    }

    suspend fun setCounterLog(
        activityId: String,
        logDate: String,
        newValue: Double,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val logId = ActivityLogEntity.dailyId(activityId, logDate)
        if (newValue <= 0.0) {
            activityLogDao.markDeleted(logId, nowMillis)
        } else {
            activityLogDao.upsert(
                ActivityLogEntity(
                    id = logId,
                    activityId = activityId,
                    logDate = logDate,
                    value = newValue,
                    note = null,
                    updatedAt = nowMillis,
                    isDeleted = false
                )
            )
        }
    }

    private fun normalizeTrackingType(trackingType: String): String =
        if (trackingType == TYPE_COUNTER) TYPE_COUNTER else TYPE_CHECKLIST

    companion object {
        const val CATEGORY_SALAT_WAJIB = "SALAT_WAJIB"
        const val CATEGORY_CUSTOM = "CUSTOM"
        const val TYPE_CHECKLIST = "CHECKLIST"
        const val TYPE_COUNTER = "COUNTER"
    }
}
