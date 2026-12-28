package id.imani.app.ui.screens

import id.imani.app.data.local.entity.ActivityEntity
import id.imani.app.data.local.entity.ActivityLogEntity
import id.imani.app.data.local.entity.ReflectionEntity
import id.imani.app.data.repository.WorshipRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HomeViewModelTest {

    private fun prayer(id: String, name: String, isArchived: Boolean = false) = ActivityEntity(
        id = id,
        name = name,
        category = WorshipRepository.CATEGORY_SALAT_WAJIB,
        trackingType = WorshipRepository.TYPE_CHECKLIST,
        createdAt = 1L,
        updatedAt = 1L,
        isArchived = isArchived
    )

    private fun custom(id: String, name: String, isArchived: Boolean = false) = ActivityEntity(
        id = id,
        name = name,
        category = WorshipRepository.CATEGORY_CUSTOM,
        trackingType = WorshipRepository.TYPE_COUNTER,
        createdAt = 1L,
        updatedAt = 1L,
        isArchived = isArchived
    )

    private fun log(activityId: String, date: String, isDeleted: Boolean = false) = ActivityLogEntity(
        id = ActivityLogEntity.dailyId(activityId, date),
        activityId = activityId,
        logDate = date,
        value = 1.0,
        updatedAt = 10L,
        isDeleted = isDeleted
    )

    @Test
    fun emptyDatabaseProducesFriendlyEmptyState() {
        val today = LocalDate.of(2026, 12, 28)

        val state = buildHomeUiState(
            today = today,
            activities = emptyList(),
            todayLogs = emptyList(),
            reflections = emptyList()
        )

        assertFalse(state.isLoading)
        assertEquals(today, state.todayDate)
        assertEquals(0, state.recordedPrayerCount)
        assertEquals(0, state.totalPrayerCount)
        assertEquals(0f, state.prayerProgress, 0.001f)
        assertEquals("Belum ada daftar salat aktif", state.prayerSummaryText)
        assertEquals(0, state.recordedCustomCount)
        assertEquals(0, state.totalCustomCount)
        assertEquals("Belum ada aktivitas ibadah custom", state.customSummaryText)
        assertNull(state.latestReflection)
    }

    @Test
    fun partiallyRecordedSummaryCountsOnlyActiveTodayLogs() {
        val today = LocalDate.of(2026, 12, 28)
        val todayStr = today.toString()
        val activities = listOf(
            prayer("subuh", "Subuh"),
            prayer("dzuhur", "Dzuhur"),
            prayer("ashar", "Ashar"),
            prayer("maghrib", "Maghrib"),
            prayer("isya", "Isya"),
            prayer("archived_prayer", "Arsip", isArchived = true),
            custom("tilawah", "Tilawah"),
            custom("dzikir", "Dzikir"),
            custom("archived_custom", "Arsip Custom", isArchived = true)
        )
        val logs = listOf(
            log("subuh", todayStr),
            log("dzuhur", todayStr),
            log("ashar", todayStr, isDeleted = true),
            log("maghrib", "2026-12-27"),
            log("archived_prayer", todayStr),
            log("tilawah", todayStr),
            log("dzikir", "2026-12-27"),
            log("archived_custom", todayStr)
        )

        val state = buildHomeUiState(
            today = today,
            activities = activities,
            todayLogs = logs,
            reflections = emptyList()
        )

        assertEquals(2, state.recordedPrayerCount)
        assertEquals(5, state.totalPrayerCount)
        assertEquals(3, state.unrecordedPrayerCount)
        assertEquals(0.4f, state.prayerProgress, 0.001f)
        assertEquals("2 dari 5 tercatat", state.prayerSummaryText)
        assertEquals(1, state.recordedCustomCount)
        assertEquals(2, state.totalCustomCount)
        assertEquals("1 dari 2 tercatat", state.customSummaryText)
    }

    @Test
    fun allRecordedSummaryReportsFullProgress() {
        val today = LocalDate.of(2026, 12, 28)
        val todayStr = today.toString()
        val prayers = listOf("subuh", "dzuhur", "ashar", "maghrib", "isya").map { prayer(it, it) }
        val customs = listOf(custom("tilawah", "Tilawah"), custom("sedekah", "Sedekah"))
        val logs = (prayers + customs).map { log(it.id, todayStr) }

        val state = buildHomeUiState(
            today = today,
            activities = prayers + customs,
            todayLogs = logs,
            reflections = emptyList()
        )

        assertEquals(5, state.recordedPrayerCount)
        assertEquals(5, state.totalPrayerCount)
        assertEquals(0, state.unrecordedPrayerCount)
        assertEquals(1f, state.prayerProgress, 0.001f)
        assertEquals("5 dari 5 tercatat", state.prayerSummaryText)
        assertEquals(2, state.recordedCustomCount)
        assertEquals(2, state.totalCustomCount)
        assertEquals("2 dari 2 tercatat", state.customSummaryText)
    }

    @Test
    fun latestReflectionPicksNewestNonDeletedAndFormatsSummary() {
        val today = LocalDate.of(2026, 12, 28)
        val longContent = "  Alhamdulillah hari ini banyak belajar tentang sabar.\n" +
            "Semoga besok bisa menjaga shalat tepat waktu dan tetap tenang menghadapi ujian yang datang. " +
            "Terima kasih untuk hari yang penuh hikmah ini.  "

        val reflections = listOf(
            ReflectionEntity(
                id = "older",
                entryDate = "2026-12-26",
                title = "Lama",
                content = "Isi lama",
                createdAt = 100L,
                updatedAt = 100L
            ),
            ReflectionEntity(
                id = "same_day_early",
                entryDate = "2026-12-28",
                title = "Pagi",
                content = "Isi pagi",
                createdAt = 200L,
                updatedAt = 200L
            ),
            ReflectionEntity(
                id = "same_day_latest",
                entryDate = "2026-12-28",
                title = "   ",
                content = longContent,
                createdAt = 300L,
                updatedAt = 300L
            ),
            ReflectionEntity(
                id = "deleted_newest",
                entryDate = "2026-12-29",
                title = "Terhapus",
                content = "Tidak boleh muncul",
                createdAt = 400L,
                updatedAt = 400L,
                isDeleted = true
            )
        )

        val state = buildHomeUiState(
            today = today,
            activities = emptyList(),
            todayLogs = emptyList(),
            reflections = reflections
        )

        val latest = state.latestReflection
        assertEquals("same_day_latest", latest?.id)
        assertNull(latest?.title)
        assertEquals(formatReflectionDate("2026-12-28"), latest?.entryDateFormatted)
        assertTrue(latest!!.excerpt.endsWith("…"))
        assertFalse(latest.excerpt.contains("\n"))
        assertTrue(latest.excerpt.length <= 121)
    }
}
