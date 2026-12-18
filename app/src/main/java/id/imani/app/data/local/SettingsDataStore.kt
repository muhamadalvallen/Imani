package id.imani.app.data.local

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.imaniSettingsDataStore by preferencesDataStore(name = "imani_settings")
