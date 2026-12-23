package id.imani.app.data.repository

import id.imani.app.data.local.dao.ActivityDao
import id.imani.app.data.local.dao.ActivityLogDao
import id.imani.app.data.local.entity.ActivityEntity
import id.imani.app.data.local.entity.ActivityLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorshipRepositoryTest {

    private class FakeActivityDao : ActivityDao {
        private val items = MutableStateFlow<Map<String, ActivityEntity>>(emptyMap())

        override fun observeActiveActivities(): Flow<List<ActivityEntity>> =
            items.map { map ->
                map.values.filter { !it.isArchived }.sortedByDescending { it.createdAt }
            }

        override suspend fun getById(activityId: String): ActivityEntity? =
            items.value[activityId]

        override suspend fun upsert(activity: ActivityEntity) {
            items.value = items.value + (activity.id to activity)
        }

        override suspend fun archive(activityId: String, updatedAt: Long) {
            val existing = items.value[activityId] ?: return
            items.value = items.value + (activityId to existing.copy(isArchived = true, updatedAt = updatedAt))
        }
    }

    private class FakeActivityLogDao : ActivityLogDao {
        private val logs = MutableStateFlow<Map<String, ActivityLogEntity>>(emptyMap())

        override fun observeLogs(activityId: String): Flow<List<ActivityLogEntity>> =
            logs.map { map ->
                map.values.filter { it.activityId == activityId && !it.isDeleted }
                    .sortedByDescending { it.logDate }
            }

        override fun observeLogsForDate(date: String): Flow<List<ActivityLogEntity>> =
            logs.map { map ->
                map.values.filter { it.logDate == date && !it.isDeleted }
                    .sortedByDescending { it.updatedAt }
            }

        override suspend fun upsert(log: ActivityLogEntity) {
            logs.value = logs.value + (log.id to log)
        }

        override suspend fun markDeleted(logId: String, updatedAt: Long) {
            val existing = logs.value[logId] ?: return
            logs.value = logs.value + (logId to existing.copy(isDeleted = true, updatedAt = updatedAt))
        }
    }

    @Test
    fun createUpdateAndArchiveCustomActivity() = runBlocking {
        val activityDao = FakeActivityDao()
        val repository = WorshipRepository(activityDao, FakeActivityLogDao())

        val created = repository.createCustomActivity(
            name = "  Tilawah  ",
            trackingType = WorshipRepository.TYPE_COUNTER,
            unit = "halaman",
            targetValue = 5.0,
            nowMillis = 100L
        )
        assertEquals("Tilawah", created.name)
        assertEquals(1, repository.observeActiveActivities().first().size)

        repository.updateCustomActivity(
            activityId = created.id,
            name = "Tilawah Harian",
            trackingType = WorshipRepository.TYPE_COUNTER,
            unit = "lembar",
            targetValue = 10.0,
            nowMillis = 200L
        )
        val updated = activityDao.getById(created.id)
        assertNotNull(updated)
        assertEquals("Tilawah Harian", updated?.name)
        assertEquals("lembar", updated?.unit)
        assertEquals(10.0, updated?.targetValue ?: 0.0, 0.0)

        repository.archiveActivity(created.id, nowMillis = 300L)
        assertTrue(repository.observeActiveActivities().first().isEmpty())
        assertTrue(activityDao.getById(created.id)?.isArchived == true)
    }

    @Test
    fun toggleChecklistAndCounterUseDailyIdWithoutDuplicates() = runBlocking {
        val logDao = FakeActivityLogDao()
        val repository = WorshipRepository(FakeActivityDao(), logDao)
        val date = "2026-12-18"

        repository.toggleChecklistLog("prayer_subuh", date, isCurrentlyRecorded = false, nowMillis = 100L)
        var logs = repository.observeLogsForDate(date).first()
        assertEquals(1, logs.size)
        assertEquals(ActivityLogEntity.dailyId("prayer_subuh", date), logs.first().id)

        repository.toggleChecklistLog("prayer_subuh", date, isCurrentlyRecorded = true, nowMillis = 200L)
        assertTrue(repository.observeLogsForDate(date).first().isEmpty())

        repository.setCounterLog("custom_1", date, newValue = 3.0, nowMillis = 300L)
        logs = repository.observeLogsForDate(date).first()
        assertEquals(1, logs.size)
        assertEquals(3.0, logs.first().value ?: 0.0, 0.0)

        repository.setCounterLog("custom_1", date, newValue = 0.0, nowMillis = 400L)
        assertTrue(repository.observeLogsForDate(date).first().isEmpty())
    }

    @Test
    fun logsAreIsolatedPerDateAndObservedInHistory() = runBlocking {
        val logDao = FakeActivityLogDao()
        val repository = WorshipRepository(FakeActivityDao(), logDao)

        repository.toggleChecklistLog("prayer_subuh", "2026-12-19", isCurrentlyRecorded = false, nowMillis = 100L)
        repository.toggleChecklistLog("prayer_subuh", "2026-12-21", isCurrentlyRecorded = false, nowMillis = 200L)
        repository.toggleChecklistLog("prayer_subuh", "2026-12-20", isCurrentlyRecorded = false, nowMillis = 300L)
        repository.toggleChecklistLog("prayer_subuh", "2026-12-20", isCurrentlyRecorded = true, nowMillis = 400L)

        assertEquals(1, repository.observeLogsForDate("2026-12-19").first().size)
        assertTrue(repository.observeLogsForDate("2026-12-20").first().isEmpty())
        assertEquals(1, repository.observeLogsForDate("2026-12-21").first().size)

        val history = repository.observeActivityHistory("prayer_subuh").first()
        assertEquals(listOf("2026-12-21", "2026-12-19"), history.map { it.logDate })
    }

    @Test
    fun quantityDurationAndNotesPersistAndClearCorrectly() = runBlocking {
        val activityDao = FakeActivityDao()
        val logDao = FakeActivityLogDao()
        val repository = WorshipRepository(activityDao, logDao)
        val date = "2026-12-23"

        val quantity = repository.createCustomActivity(
            name = "Tilawah",
            trackingType = WorshipRepository.TYPE_QUANTITY,
            unit = " halaman ",
            targetValue = 5.0,
            nowMillis = 100L
        )
        assertEquals(WorshipRepository.TYPE_QUANTITY, quantity.trackingType)
        assertEquals("halaman", quantity.unit)
        assertEquals(5.0, quantity.targetValue ?: 0.0, 0.0)

        val duration = repository.createCustomActivity(
            name = "Kajian",
            trackingType = WorshipRepository.TYPE_DURATION,
            unit = null,
            targetValue = 30.0,
            nowMillis = 110L
        )
        assertEquals(WorshipRepository.TYPE_DURATION, duration.trackingType)
        assertEquals("menit", duration.unit)
        assertEquals(30.0, duration.targetValue ?: 0.0, 0.0)

        val notes = repository.createCustomActivity(
            name = "Catatan Harian",
            trackingType = WorshipRepository.TYPE_NOTES,
            nowMillis = 120L
        )
        assertEquals(WorshipRepository.TYPE_NOTES, notes.trackingType)

        repository.setNumericLog(quantity.id, date, 2.5, nowMillis = 200L)
        repository.setNumericLog(duration.id, date, 15.0, nowMillis = 210L)
        repository.saveNoteLog(notes.id, date, "  Alhamdulillah lancar  ", nowMillis = 220L)

        val logs = repository.observeLogsForDate(date).first().associateBy { it.activityId }
        assertEquals(2.5, logs[quantity.id]?.value ?: 0.0, 0.0)
        assertEquals(15.0, logs[duration.id]?.value ?: 0.0, 0.0)
        assertEquals("Alhamdulillah lancar", logs[notes.id]?.note)

        var rejected = false
        try {
            repository.saveNoteLog(notes.id, "2026-12-22", "   ", nowMillis = 230L)
        } catch (_: IllegalArgumentException) {
            rejected = true
        }
        assertTrue(rejected)
        assertTrue(repository.observeLogsForDate("2026-12-22").first().isEmpty())

        repository.clearLog(notes.id, date, nowMillis = 240L)
        assertTrue(repository.observeLogsForDate(date).first().none { it.activityId == notes.id })
    }
}
