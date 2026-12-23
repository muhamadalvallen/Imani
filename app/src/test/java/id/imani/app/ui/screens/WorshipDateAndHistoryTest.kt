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

    @Test
    fun validateActivityFormRejectsInvalidInputsAndAcceptsValidOnes() {
        assertTrue(
            validateActivityForm("   ", WorshipRepository.TYPE_CHECKLIST, "", "") is ValidationResult.Invalid
        )
        assertTrue(
            validateActivityForm("Tilawah", WorshipRepository.TYPE_QUANTITY, "   ", "5") is ValidationResult.Invalid
        )
        assertTrue(
            validateActivityForm("Tilawah", WorshipRepository.TYPE_QUANTITY, "halaman", "0") is ValidationResult.Invalid
        )
        assertTrue(
            validateActivityForm("Kajian", WorshipRepository.TYPE_DURATION, "", "-10") is ValidationResult.Invalid
        )
        assertTrue(
            validateActivityForm("Kajian", WorshipRepository.TYPE_DURATION, "", "abc") is ValidationResult.Invalid
        )

        val validQuantity = validateActivityForm(" Tilawah ", WorshipRepository.TYPE_QUANTITY, " halaman ", "2,5")
        assertTrue(validQuantity is ValidationResult.Valid)
        val qValue = (validQuantity as ValidationResult.Valid).value
        assertEquals("Tilawah", qValue.name)
        assertEquals("halaman", qValue.unit)
        assertEquals(2.5, qValue.targetValue ?: 0.0, 0.0)

        val validDuration = validateActivityForm("Kajian", WorshipRepository.TYPE_DURATION, "", "30")
        assertTrue(validDuration is ValidationResult.Valid)
        val dValue = (validDuration as ValidationResult.Valid).value
        assertEquals("menit", dValue.unit)
        assertEquals(30.0, dValue.targetValue ?: 0.0, 0.0)
    }

    @Test
    fun validatePositiveNumberAndNoteInputEnforceBounds() {
        assertTrue(validatePositiveNumberInput("", "Jumlah") is ValidationResult.Invalid)
        assertTrue(validatePositiveNumberInput("0", "Jumlah") is ValidationResult.Invalid)
        assertTrue(validatePositiveNumberInput("-3", "Durasi") is ValidationResult.Invalid)
        assertTrue(validatePositiveNumberInput("abc", "Durasi") is ValidationResult.Invalid)

        val decimal = validatePositiveNumberInput(" 3,5 ", "Jumlah")
        assertTrue(decimal is ValidationResult.Valid)
        assertEquals(3.5, (decimal as ValidationResult.Valid).value, 0.0)

        assertTrue(validateNoteInput("   ") is ValidationResult.Invalid)
        val validNote = validateNoteInput("  Catatan singkat  ")
        assertTrue(validNote is ValidationResult.Valid)
        assertEquals("Catatan singkat", (validNote as ValidationResult.Valid).value)
    }

    @Test
    fun formatHistoryAndSubtitleSupportQuantityDurationAndNotes() {
        val date = LocalDate.of(2026, 12, 23)
        val quantityActivity = ActivityEntity(
            id = "q1",
            name = "Tilawah",
            category = WorshipRepository.CATEGORY_CUSTOM,
            trackingType = WorshipRepository.TYPE_QUANTITY,
            unit = "halaman",
            targetValue = 5.0,
            createdAt = 1L,
            updatedAt = 1L
        )
        val quantityLog = ActivityLogEntity(
            id = ActivityLogEntity.dailyId("q1", date.toString()),
            activityId = "q1",
            logDate = date.toString(),
            value = 3.0,
            updatedAt = 10L
        )
        assertEquals(
            "Tercatat · 3 / 5 halaman",
            formatHistoryStatusLabel(quantityActivity, ActivityHistoryEntryUi(date, quantityLog))
        )
        assertEquals(
            "Belum dicatat",
            formatHistoryStatusLabel(quantityActivity, ActivityHistoryEntryUi(date, null))
        )
        assertEquals(
            "Tercatat · 3 / 5 halaman",
            formatActivitySubtitle(WorshipItemUi(quantityActivity, quantityLog))
        )

        val durationActivity = ActivityEntity(
            id = "d1",
            name = "Kajian",
            category = WorshipRepository.CATEGORY_CUSTOM,
            trackingType = WorshipRepository.TYPE_DURATION,
            unit = "menit",
            createdAt = 1L,
            updatedAt = 1L
        )
        val durationLog = ActivityLogEntity(
            id = ActivityLogEntity.dailyId("d1", date.toString()),
            activityId = "d1",
            logDate = date.toString(),
            value = 15.0,
            updatedAt = 10L
        )
        assertEquals(
            "Tercatat · 15 menit",
            formatHistoryStatusLabel(durationActivity, ActivityHistoryEntryUi(date, durationLog))
        )
        assertEquals(
            "Belum dicatat · durasi (menit)",
            formatActivitySubtitle(WorshipItemUi(durationActivity, null))
        )

        val notesActivity = ActivityEntity(
            id = "n1",
            name = "Catatan",
            category = WorshipRepository.CATEGORY_CUSTOM,
            trackingType = WorshipRepository.TYPE_NOTES,
            createdAt = 1L,
            updatedAt = 1L
        )
        val notesLog = ActivityLogEntity(
            id = ActivityLogEntity.dailyId("n1", date.toString()),
            activityId = "n1",
            logDate = date.toString(),
            note = "Bersyukur hari ini",
            updatedAt = 10L
        )
        assertEquals(
            "Tercatat · Bersyukur hari ini",
            formatHistoryStatusLabel(notesActivity, ActivityHistoryEntryUi(date, notesLog))
        )
        assertEquals(
            "Tercatat · Bersyukur hari ini",
            formatActivitySubtitle(WorshipItemUi(notesActivity, notesLog))
        )
    }
}
