package id.imani.app.ui.screens

import id.imani.app.data.local.entity.ActivityEntity
import id.imani.app.data.local.entity.ActivityLogEntity
import id.imani.app.data.repository.WorshipRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WorshipDateAndHistoryTest {

    @Test
    fun clampToTodayPreventsFutureDates() {
        val today = LocalDate.of(2026, 12, 21)

        assertEquals(today, clampToToday(today.plusDays(1), today))
        assertEquals(today, clampToToday(today, today))
        assertEquals(today.minusDays(2), clampToToday(today.minusDays(2), today))
    }

    @Test
    fun buildActivityHistoryDistinguishesRecordedAndUnrecordedDays() {
        val today = LocalDate.of(2026, 12, 21)
        val activity = ActivityEntity(
            id = "custom_tilawah",
            name = "Tilawah",
            category = WorshipRepository.CATEGORY_CUSTOM,
            trackingType = WorshipRepository.TYPE_COUNTER,
            unit = "halaman",
            targetValue = 5.0,
            frequency = "DAILY",
            createdAt = 1L,
            updatedAt = 1L
        )
        val logs = listOf(
            ActivityLogEntity(
                id = ActivityLogEntity.dailyId(activity.id, "2026-12-21"),
                activityId = activity.id,
                logDate = "2026-12-21",
                value = 4.0,
                updatedAt = 100L
            ),
            ActivityLogEntity(
                id = ActivityLogEntity.dailyId(activity.id, "2026-12-19"),
                activityId = activity.id,
                logDate = "2026-12-19",
                value = 2.0,
                updatedAt = 90L
            )
        )

        val history = buildActivityHistory(
            activity = activity,
            logs = logs,
            endDate = today,
            days = 4
        )

        assertEquals(4, history.entries.size)
        assertEquals(LocalDate.of(2026, 12, 21), history.entries[0].date)
        assertTrue(history.entries[0].isRecorded)
        assertEquals("Tercatat", history.entries[0].statusText)
        assertEquals(4.0, history.entries[0].log?.value ?: 0.0, 0.0)

        assertEquals(LocalDate.of(2026, 12, 20), history.entries[1].date)
        assertFalse(history.entries[1].isRecorded)
        assertEquals("Belum dicatat", history.entries[1].statusText)

        assertEquals(LocalDate.of(2026, 12, 19), history.entries[2].date)
        assertTrue(history.entries[2].isRecorded)

        assertEquals(LocalDate.of(2026, 12, 18), history.entries[3].date)
        assertFalse(history.entries[3].isRecorded)
    }
}
