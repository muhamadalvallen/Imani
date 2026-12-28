package id.imani.app

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import id.imani.app.data.local.ImaniDatabase
import id.imani.app.data.local.imaniSettingsDataStore
import id.imani.app.data.repository.ReflectionRepository
import id.imani.app.data.repository.WorshipRepository

/**
 * Simple manual dependency container for the app.
 * Register repositories here in Phase 2+ so ViewModels share one database instance.
 */
class AppContainer(context: Context) {
    private val appContext: Context = context.applicationContext

    val database: ImaniDatabase by lazy {
        ImaniDatabase.getInstance(appContext)
    }

    val settingsDataStore: DataStore<Preferences> by lazy {
        appContext.imaniSettingsDataStore
    }

    val worshipRepository: WorshipRepository by lazy {
        WorshipRepository(
            activityDao = database.activityDao(),
            activityLogDao = database.activityLogDao()
        )
    }

    val reflectionRepository: ReflectionRepository by lazy {
        ReflectionRepository(
            reflectionDao = database.reflectionDao()
        )
    }
}
