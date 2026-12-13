package com.example.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.AppSettingsState
import com.example.data.local.DefaultAfskilLibrary
import com.example.data.local.KruzenDatabase
import com.example.data.local.ProjectEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.SkillEntity
import com.example.data.local.StudioPresetEntity
import com.example.data.model.ApiLogEntry
import com.example.data.model.AspectRatioOption
import com.example.data.model.GeminiModelInfo
import com.example.data.model.GeneratedPromptBundle
import com.example.data.model.LogLevel
import com.example.data.model.TargetDuration
import com.example.engine.AfskilZipParser
import com.example.engine.BackupImportMode
import com.example.engine.BackupManager
import com.example.engine.CompressedImageResult
import com.example.engine.ImageCompressor
import com.example.engine.ZipImportResult
import com.example.network.GeminiGenerationRequest
import com.example.network.GeminiRestClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class KruzenRepository(private val context: Context) {

    private val db = KruzenDatabase.getInstance(context)
    private val projectDao = db.projectDao()
    private val skillDao = db.skillDao()
    private val presetDao = db.presetDao()

    val settingsStore = SettingsDataStore(context)
    val imageCompressor = ImageCompressor(context)
    private val zipParser = AfskilZipParser(context)
    private val geminiClient = GeminiRestClient()
    private val backupManager = BackupManager(context, imageCompressor)

    private val _logs = MutableStateFlow<List<ApiLogEntry>>(emptyList())
    val logs: StateFlow<List<ApiLogEntry>> = _logs.asStateFlow()

    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    suspend fun ensureSeededDefaults() {
        val now = System.currentTimeMillis()
        if (presetDao.getCount() == 0) {
            presetDao.upsertAll(DefaultAfskilLibrary.defaultPresets(now))
        }
        if (skillDao.getCount() == 0) {
            skillDao.upsertAll(DefaultAfskilLibrary.defaultSkills(now))
        }
    }

    fun observeTotalProjectCount(): Flow<Int> = projectDao.observeTotalCount()

    fun observeFilteredProjectCount(query: String, tagFilter: String): Flow<Int> =
        projectDao.observeFilteredCount(query, tagFilter)

    fun observeProjectsPaged(query: String, tagFilter: String, limit: Int): Flow<List<ProjectEntity>> =
        projectDao.observeProjectsPaged(query, tagFilter, limit)

    fun observeAllTagsCsv(): Flow<List<String>> = projectDao.observeAllTagsCsv()

    fun observeSkills(): Flow<List<SkillEntity>> = skillDao.observeAllSkills()

    fun observePresets(): Flow<List<StudioPresetEntity>> = presetDao.observeAllPresets()

    fun observeSettings(): Flow<AppSettingsState> = settingsStore.settingsFlow

    suspend fun saveApiKey(apiKey: String) {
        settingsStore.saveApiKey(apiKey)
        addLog(
            LogLevel.INFO,
            "API Key Diperbarui",
            if (apiKey.isBlank()) "API Key dikosongkan." else "API Key disimpan secara lokal (panjang ${apiKey.trim().length} karakter)."
        )
    }

    suspend fun saveModelId(modelId: String) {
        val clean = modelId.trim().removePrefix("models/")
        if (clean.isBlank()) return
        settingsStore.saveModelId(clean)
        addLog(LogLevel.INFO, "Model AI Diubah", "Model aktif: $clean")
    }

    suspend fun syncAvailableModels(): Result<List<GeminiModelInfo>> {
        val settings = settingsStore.settingsFlow.first()
        addLog(LogLevel.INFO, "Sinkronisasi Model AI", "Mengambil daftar model aktif dari v1beta/models…")
        return runCatching {
            val liveModels = geminiClient.fetchAvailableModels(settings.apiKey)
            settingsStore.saveSyncedModels(liveModels, System.currentTimeMillis())
            liveModels
        }.onSuccess { models ->
            addLog(
                LogLevel.SUCCESS,
                "Daftar Model Diperbarui",
                "${models.size} model multimodal generateContent tersedia dari API Google."
            )
        }.onFailure { err ->
            addLog(
                LogLevel.ERROR,
                "Sinkronisasi Model Gagal",
                err.message ?: "Gagal mengambil daftar model."
            )
        }
    }

    suspend fun testGeminiConnection(): Result<String> {
        val settings = settingsStore.settingsFlow.first()
        val activeModelId = settings.selectedModel.modelId
        addLog(LogLevel.INFO, "Tes Koneksi API", "Menguji $activeModelId…")
        return runCatching {
            val pingMsg = geminiClient.testConnection(settings.apiKey, activeModelId)
            val liveModels = runCatching { geminiClient.fetchAvailableModels(settings.apiKey) }.getOrNull()
            if (!liveModels.isNullOrEmpty()) {
                settingsStore.saveSyncedModels(liveModels, System.currentTimeMillis())
                "$pingMsg • ${liveModels.size} model aktif disinkronkan."
            } else {
                pingMsg
            }
        }.onSuccess { msg ->
            addLog(LogLevel.SUCCESS, "Koneksi Gemini OK", msg)
        }.onFailure { err ->
            addLog(LogLevel.ERROR, "Koneksi Gemini Gagal", err.message ?: "Error tidak diketahui")
        }
    }

    suspend fun compressPickedImage(uri: Uri): CompressedImageResult {
        val result = imageCompressor.compressFromUri(uri)
        val kb = (result.sizeBytes / 1024).coerceAtLeast(1)
        addLog(
            LogLevel.INFO,
            "Kompresi Gambar Otomatis",
            "${result.width}x${result.height}px (${kb} KB WebP)"
        )
        return result
    }

    suspend fun generateAndSaveProject(
        editingProjectId: String?,
        projectName: String,
        productNotes: String,
        productImagePath: String,
        modelImagePath: String?,
        duration: TargetDuration,
        aspectRatio: AspectRatioOption,
        preset: StudioPresetEntity?,
        selectedSkills: List<SkillEntity>
    ): Result<Pair<ProjectEntity, GeneratedPromptBundle>> {
        val settings = settingsStore.settingsFlow.first()
        addLog(
            LogLevel.INFO,
            "Generasi Prompt Dimulai",
            "Model: ${settings.selectedModel.modelId} | Durasi: ${duration.shortLabel} | Skill: ${selectedSkills.size}"
        )

        return runCatching {
            val (prodMime, prodB64) = imageCompressor.encodeFileToBase64(productImagePath)
                ?: throw IllegalStateException("Foto produk tidak ditemukan. Pilih ulang gambar produk.")

            val modelData = if (!modelImagePath.isNullOrBlank()) {
                imageCompressor.encodeFileToBase64(modelImagePath)
            } else null

            val bundle = geminiClient.generateAffiliatePrompts(
                GeminiGenerationRequest(
                    apiKey = settings.apiKey,
                    modelId = settings.selectedModel.modelId,
                    projectName = projectName,
                    productNotes = productNotes,
                    duration = duration,
                    aspectRatio = aspectRatio,
                    preset = preset,
                    skills = selectedSkills,
                    productImageMime = prodMime,
                    productImageBase64 = prodB64,
                    modelImageMime = modelData?.first,
                    modelImageBase64 = modelData?.second
                )
            )

            val now = System.currentTimeMillis()
            val existing = editingProjectId?.let { projectDao.getById(it) }
            val resolvedId = existing?.id ?: UUID.randomUUID().toString()
            val skillTags = selectedSkills.map { it.category }.distinct().joinToString(",")
            val slugCsv = selectedSkills.joinToString(",") { it.slashCommand }
            val presetTag = preset?.name?.takeIf { it.isNotBlank() }
            val combinedTags = listOfNotNull(
                aspectRatio.ratio,
                duration.shortLabel,
                presetTag,
                skillTags.takeIf { it.isNotBlank() }
            ).joinToString(",")

            val entity = ProjectEntity(
                id = resolvedId,
                title = projectName.trim().ifBlank { "Proyek Affiliate ${timeFormatter.format(Date(now))}" },
                notes = productNotes.trim(),
                productImagePath = productImagePath,
                modelImagePath = modelImagePath,
                durationKey = duration.name,
                aspectRatio = aspectRatio.ratio,
                selectedPresetId = preset?.id.orEmpty(),
                selectedSkillSlugsCsv = slugCsv,
                tagsCsv = combinedTags,
                generatedOutputJson = geminiClient.serializeBundle(bundle),
                isPinned = existing?.isPinned ?: false,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )

            projectDao.upsert(entity)
            entity to bundle
        }.onSuccess { (entity, _) ->
            addLog(
                LogLevel.SUCCESS,
                "Proyek Tersimpan",
                "${entity.title} • 3 Lookbook + Video Detik-per-Detik + VO siap."
            )
        }.onFailure { err ->
            addLog(
                LogLevel.ERROR,
                "Generasi Prompt Gagal",
                err.message ?: "Gagal menghubungi Gemini API."
            )
        }
    }

    fun parseBundle(json: String): GeneratedPromptBundle? = geminiClient.deserializeBundle(json)

    suspend fun duplicateProject(project: ProjectEntity): ProjectEntity {
        val now = System.currentTimeMillis()
        val copiedProductImg = imageCompressor.duplicateImageFile(project.productImagePath).orEmpty()
        val copiedModelImg = imageCompressor.duplicateImageFile(project.modelImagePath)
        val clone = project.copy(
            id = UUID.randomUUID().toString(),
            title = "${project.title} (Salinan)",
            productImagePath = copiedProductImg,
            modelImagePath = copiedModelImg,
            isPinned = false,
            createdAt = now,
            updatedAt = now
        )
        projectDao.upsert(clone)
        addLog(LogLevel.INFO, "Proyek Diduplikat", "${clone.title} berhasil dibuat.")
        return clone
    }

    suspend fun togglePinProject(project: ProjectEntity) {
        projectDao.updatePinned(project.id, !project.isPinned, System.currentTimeMillis())
    }

    suspend fun deleteProject(project: ProjectEntity) {
        projectDao.deleteById(project.id)
        imageCompressor.deleteFile(project.productImagePath)
        imageCompressor.deleteFile(project.modelImagePath)
        addLog(LogLevel.INFO, "Proyek Dihapus", project.title)
    }

    suspend fun importAfskilZip(uri: Uri): Result<ZipImportResult> {
        val fileName = resolveFileName(uri) ?: "AFSKIL-plugin.zip"
        addLog(LogLevel.INFO, "Memindai Paket ZIP", "Membaca $fileName…")
        return runCatching {
            val result = zipParser.parseZipUri(uri)
            if (result.presets.isEmpty() && result.skills.isEmpty()) {
                throw IllegalStateException(
                    "Tidak ditemukan database.json atau SKILL.md di dalam $fileName (${result.totalEntriesScanned} entri dipindai)."
                )
            }
            if (result.presets.isNotEmpty()) {
                presetDao.upsertAll(result.presets)
            }
            if (result.skills.isNotEmpty()) {
                skillDao.upsertAll(result.skills)
            }
            settingsStore.saveLastZipImport(fileName, System.currentTimeMillis())
            result
        }.onSuccess { result ->
            addLog(
                LogLevel.SUCCESS,
                "Impor ZIP Sukses",
                "$fileName: ${result.presets.size} preset studio & ${result.skills.size} skill terekstrak."
            )
        }.onFailure { err ->
            addLog(LogLevel.ERROR, "Impor ZIP Gagal", err.message ?: "Gagal membaca ZIP")
        }
    }

    suspend fun resetPluginsToDefaults() {
        presetDao.deleteImportedPresets()
        skillDao.deleteImportedSkills()
        ensureSeededDefaults()
        settingsStore.saveLastZipImport("", 0L)
        addLog(LogLevel.INFO, "Pustaka Direset", "Preset & skill dikembalikan ke bawaan aplikasi.")
    }

    suspend fun exportBackupJson(uri: Uri): Result<Int> {
        return runCatching {
            val all = projectDao.getAllOnce()
            backupManager.exportToJsonUri(uri, all)
        }.onSuccess { count ->
            addLog(LogLevel.SUCCESS, "Ekspor JSON Berhasil", "$count proyek diekspor lengkap dengan gambar.")
        }.onFailure { err ->
            addLog(LogLevel.ERROR, "Ekspor JSON Gagal", err.message ?: "Gagal ekspor JSON")
        }
    }

    suspend fun exportBackupZip(uri: Uri): Result<Int> {
        return runCatching {
            val all = projectDao.getAllOnce()
            backupManager.exportToZipUri(uri, all)
        }.onSuccess { count ->
            addLog(LogLevel.SUCCESS, "Ekspor ZIP Berhasil", "$count proyek diarsipkan ke berkas ZIP.")
        }.onFailure { err ->
            addLog(LogLevel.ERROR, "Ekspor ZIP Gagal", err.message ?: "Gagal ekspor ZIP")
        }
    }

    suspend fun importBackup(uri: Uri, mode: BackupImportMode): Result<Int> {
        addLog(LogLevel.INFO, "Impor Backup Dimulai", "Mode: ${mode.name}")
        return runCatching {
            val payload = backupManager.readBackupFromUri(uri)
            if (mode == BackupImportMode.REPLACE) {
                val existing = projectDao.getAllOnce()
                existing.forEach {
                    imageCompressor.deleteFile(it.productImagePath)
                    imageCompressor.deleteFile(it.modelImagePath)
                }
                projectDao.deleteAll()
                projectDao.upsertAll(payload.projects)
            } else {
                // Merge: preserve existing projects by assigning fresh IDs when an ID already exists
                val existingIds = projectDao.getAllOnce().map { it.id }.toSet()
                val merged = payload.projects.map { proj ->
                    if (existingIds.contains(proj.id)) {
                        proj.copy(id = UUID.randomUUID().toString(), updatedAt = System.currentTimeMillis())
                    } else proj
                }
                projectDao.upsertAll(merged)
            }
            payload.projects.size
        }.onSuccess { count ->
            addLog(
                LogLevel.SUCCESS,
                "Impor Backup Selesai",
                "$count proyek dipulihkan (${mode.name})."
            )
        }.onFailure { err ->
            addLog(LogLevel.ERROR, "Impor Backup Gagal", err.message ?: "Berkas backup tidak valid")
        }
    }

    fun clearLogs() {
        _logs.value = emptyList()
    }

    fun addLog(level: LogLevel, title: String, detail: String) {
        val entry = ApiLogEntry(
            id = System.nanoTime(),
            timestampFormatted = timeFormatter.format(Date()),
            level = level,
            title = title,
            detail = detail
        )
        _logs.update { current -> listOf(entry) + current.take(39) }
    }

    private fun resolveFileName(uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }
}
