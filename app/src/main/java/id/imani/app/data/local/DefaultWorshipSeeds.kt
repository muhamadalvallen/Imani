package id.imani.app.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Default seed data inserted once when the local Room database is first created.
 * Keeps the five obligatory daily prayers ready to log without manual setup.
 */
object DefaultWorshipSeeds {
    private data class SeedPrayer(val id: String, val name: String)

    private val obligatoryPrayers = listOf(
        SeedPrayer(id = "prayer_subuh", name = "Subuh"),
        SeedPrayer(id = "prayer_zuhur", name = "Zuhur"),
        SeedPrayer(id = "prayer_asar", name = "Asar"),
        SeedPrayer(id = "prayer_magrib", name = "Magrib"),
        SeedPrayer(id = "prayer_isya", name = "Isya")
    )

    fun seedObligatoryPrayers(db: SupportSQLiteDatabase, nowMillis: Long = System.currentTimeMillis()) {
        obligatoryPrayers.forEachIndexed { index, prayer ->
            // Ascending offsets keep Subuh -> Isya ordering predictable across ORDER BY createdAt.
            val timestamp = nowMillis + index
            val values = ContentValues().apply {
                put("id", prayer.id)
                put("name", prayer.name)
                put("category", "SALAT_WAJIB")
                put("trackingType", "CHECKLIST")
                putNull("unit")
                put("targetValue", 1.0)
                put("frequency", "DAILY")
                put("createdAt", timestamp)
                put("updatedAt", timestamp)
                put("isArchived", 0)
            }
            db.insert("worship_activities", SQLiteDatabase.CONFLICT_IGNORE, values)
        }
    }
}
