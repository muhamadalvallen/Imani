package id.imani.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import id.imani.app.data.local.dao.ActivityDao
import id.imani.app.data.local.dao.ActivityLogDao
import id.imani.app.data.local.dao.BookmarkDao
import id.imani.app.data.local.dao.LessonDao
import id.imani.app.data.local.dao.ReflectionDao
import id.imani.app.data.local.dao.SyncQueueDao
import id.imani.app.data.local.entity.ActivityEntity
import id.imani.app.data.local.entity.ActivityLogEntity
import id.imani.app.data.local.entity.BookmarkEntity
import id.imani.app.data.local.entity.LessonEntity
import id.imani.app.data.local.entity.ReflectionEntity
import id.imani.app.data.local.entity.SourceReferenceEntity
import id.imani.app.data.local.entity.SyncQueueEntity

@Database(
    entities = [
        ActivityEntity::class,
        ActivityLogEntity::class,
        ReflectionEntity::class,
        LessonEntity::class,
        BookmarkEntity::class,
        SourceReferenceEntity::class,
        SyncQueueEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class ImaniDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun reflectionDao(): ReflectionDao
    abstract fun lessonDao(): LessonDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun syncQueueDao(): SyncQueueDao

    companion object {
        @Volatile
        private var INSTANCE: ImaniDatabase? = null

        private val seedCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                DefaultWorshipSeeds.seedObligatoryPrayers(db)
            }
        }

        fun getInstance(context: Context): ImaniDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ImaniDatabase::class.java,
                    "imani_local.db"
                )
                    .addCallback(seedCallback)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
