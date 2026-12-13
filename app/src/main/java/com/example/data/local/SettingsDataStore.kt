package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.GeminiModelCatalog
import com.example.data.model.GeminiModelInfo
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "kruzen_settings")

data class AppSettingsState(
    val apiKey: String = "",
    val selectedModelId: String = GeminiModelCatalog.DEFAULT_MODEL_ID,
    val syncedModels: List<GeminiModelInfo> = emptyList(),
    val lastModelSyncAt: Long = 0L,
    val lastImportedZipName: String = "",
    val lastImportedZipAt: Long = 0L
) {
    val availableModels: List<GeminiModelInfo>
        get() = GeminiModelCatalog.mergeWithBuiltIn(syncedModels)

    val selectedModel: GeminiModelInfo
        get() = GeminiModelCatalog.resolveSelectedModel(selectedModelId, availableModels)
}

class SettingsDataStore(private val context: Context) {

    private val keyApiKey = stringPreferencesKey("gemini_api_key")
    private val keyModelId = stringPreferencesKey("gemini_model_id")
    private val keySyncedModelsJson = stringPreferencesKey("cached_synced_models_json")
    private val keyLastModelSyncAt = longPreferencesKey("last_model_sync_at")
    private val keyLastZipName = stringPreferencesKey("last_zip_name")
    private val keyLastZipAt = longPreferencesKey("last_zip_at")

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val modelListAdapter = moshi.adapter<List<GeminiModelInfo>>(
        Types.newParameterizedType(List::class.java, GeminiModelInfo::class.java)
    )

    val settingsFlow: Flow<AppSettingsState> = context.settingsDataStore.data.map { prefs ->
        val rawModelId = prefs[keyModelId].orEmpty()
        val normalizedId = GeminiModelCatalog.normalizeModelId(rawModelId)
        val cachedJson = prefs[keySyncedModelsJson].orEmpty()
        val synced = if (cachedJson.isNotBlank()) {
            runCatching { modelListAdapter.fromJson(cachedJson) }.getOrNull().orEmpty()
        } else emptyList()

        AppSettingsState(
            apiKey = prefs[keyApiKey].orEmpty(),
            selectedModelId = normalizedId,
            syncedModels = synced,
            lastModelSyncAt = prefs[keyLastModelSyncAt] ?: 0L,
            lastImportedZipName = prefs[keyLastZipName].orEmpty(),
            lastImportedZipAt = prefs[keyLastZipAt] ?: 0L
        )
    }

    suspend fun saveApiKey(apiKey: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[keyApiKey] = apiKey.trim()
        }
    }

    suspend fun saveModelId(modelId: String) {
        val clean = modelId.trim().removePrefix("models/")
        if (clean.isBlank()) return
        context.settingsDataStore.edit { prefs ->
            prefs[keyModelId] = clean
        }
    }

    suspend fun saveSyncedModels(models: List<GeminiModelInfo>, timestamp: Long) {
        val json = modelListAdapter.toJson(models)
        context.settingsDataStore.edit { prefs ->
            prefs[keySyncedModelsJson] = json
            prefs[keyLastModelSyncAt] = timestamp
        }
    }

    suspend fun saveLastZipImport(fileName: String, timestamp: Long) {
        context.settingsDataStore.edit { prefs ->
            prefs[keyLastZipName] = fileName
            prefs[keyLastZipAt] = timestamp
        }
    }
}
