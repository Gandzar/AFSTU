package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.GeminiModelOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "kruzen_settings")

data class AppSettingsState(
    val apiKey: String = "",
    val selectedModel: GeminiModelOption = GeminiModelOption.FLASH,
    val lastImportedZipName: String = "",
    val lastImportedZipAt: Long = 0L
)

class SettingsDataStore(private val context: Context) {

    private val keyApiKey = stringPreferencesKey("gemini_api_key")
    private val keyModelId = stringPreferencesKey("gemini_model_id")
    private val keyLastZipName = stringPreferencesKey("last_zip_name")
    private val keyLastZipAt = longPreferencesKey("last_zip_at")

    val settingsFlow: Flow<AppSettingsState> = context.settingsDataStore.data.map { prefs ->
        AppSettingsState(
            apiKey = prefs[keyApiKey].orEmpty(),
            selectedModel = GeminiModelOption.fromModelId(prefs[keyModelId].orEmpty()),
            lastImportedZipName = prefs[keyLastZipName].orEmpty(),
            lastImportedZipAt = prefs[keyLastZipAt] ?: 0L
        )
    }

    suspend fun saveApiKey(apiKey: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[keyApiKey] = apiKey.trim()
        }
    }

    suspend fun saveModel(model: GeminiModelOption) {
        context.settingsDataStore.edit { prefs ->
            prefs[keyModelId] = model.modelId
        }
    }

    suspend fun saveLastZipImport(fileName: String, timestamp: Long) {
        context.settingsDataStore.edit { prefs ->
            prefs[keyLastZipName] = fileName
            prefs[keyLastZipAt] = timestamp
        }
    }
}
