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
import com.example.data.model.MediaType
import com.example.data.model.PersonTypeOption
import com.example.data.model.ReferenceSlotItem
import com.example.data.model.RenderStyleOption
import com.example.data.model.SlotRole
import com.example.data.model.TargetDuration
import com.example.engine.AfskilZipParser
import com.example.engine.BackupImportMode
import com.example.engine.BackupManager
import com.example.engine.ImageCompressor
import com.example.engine.ImportedProjectZipResult
import com.example.engine.ProjectZipManager
import com.example.engine.TemplateJsonCodec
import com.example.engine.VideoKeyframeExtractor
import com.example.engine.ZipImportResult
import com.example.network.EncodedMediaFrame
import com.example.network.GeminiGenerationRequest
import com.example.network.GeminiRestClient
import com.example.network.ResolvedReferenceSlot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import java.io.File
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
    val videoExtractor = VideoKeyframeExtractor(context, imageCompressor)
    private val templateJsonCodec = TemplateJsonCodec(context)
    private val projectZipManager = ProjectZipManager(context, imageCompressor, videoExtractor, templateJsonCodec)
    private val zipParser = AfskilZipParser(context)
    private val geminiClient = GeminiRestClient()
    private val backupManager = BackupManager(context, imageCompressor)

    private val _logs = MutableStateFlow<List<ApiLogEntry>>(emptyList())
    val logs: StateFlow<List<ApiLogEntry>> = _logs.asStateFlow()

    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    suspend fun ensureSeededDefaults() {
        val now = System.currentTimeMillis()
        val existingPresets = presetDao.getAllOnce()
        val existingPresetIds = existingPresets.map { it.id }.toSet()
        val missingPresets = DefaultAfskilLibrary.defaultPresets(now).filter { !existingPresetIds.contains(it.id) }
        if (missingPresets.isNotEmpty()) {
            presetDao.upsertAll(missingPresets)
        }

        val existingSkills = skillDao.getAllOnce()
        // Remove legacy v1/v2 built-in skills so the 48-preset v3.0 catalog stays clean, while keeping custom & ZIP skills
        existingSkills
            .filter { it.isBuiltIn && !it.isCustomTemplate && !it.id.startsWith("v3_") }
            .forEach { skillDao.deleteById(it.id) }

        val currentSkillIds = skillDao.getAllOnce().map { it.id }.toSet()
        val missingV3Skills = DefaultAfskilLibrary.defaultSkills(now).filter { !currentSkillIds.contains(it.id) }
        if (missingV3Skills.isNotEmpty()) {
            skillDao.upsertAll(missingV3Skills)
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

    suspend fun processSlotMedia(uri: Uri, slot: ReferenceSlotItem): ReferenceSlotItem {
        val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
        val uriHint = uri.toString().lowercase()
        val isVideo = mime.startsWith("video/") || uriHint.endsWith(".mp4") || uriHint.endsWith(".webm")

        return if (isVideo) {
            val vid = videoExtractor.processVideoUri(uri)
            val durLabel = VideoKeyframeExtractor.formatDuration(vid.durationMs)
            addLog(
                LogLevel.INFO,
                "Video Referensi Diekstrak",
                "${slot.categoryLabel}: $durLabel • ${vid.keyframePaths.size} keyframe WebP"
            )
            slot.copy(
                mediaType = MediaType.VIDEO,
                localMediaPath = vid.videoPath,
                thumbnailPath = vid.thumbnailPath,
                keyframePaths = vid.keyframePaths,
                durationMs = vid.durationMs,
                metaText = "Video $durLabel • ${vid.keyframePaths.size} frame"
            )
        } else {
            val img = imageCompressor.compressFromUri(uri)
            val kb = (img.sizeBytes / 1024).coerceAtLeast(1)
            addLog(
                LogLevel.INFO,
                "Kompresi Gambar Slot",
                "${slot.categoryLabel}: ${img.width}x${img.height}px (${kb} KB WebP)"
            )
            slot.copy(
                mediaType = MediaType.IMAGE,
                localMediaPath = img.filePath,
                thumbnailPath = img.filePath,
                keyframePaths = listOf(img.filePath),
                durationMs = 0L,
                metaText = "${img.width}×${img.height}px • $kb KB WebP"
            )
        }
    }

    suspend fun generateAndSaveProject(
        editingProjectId: String?,
        projectName: String,
        productNotes: String,
        referenceSlots: List<ReferenceSlotItem>,
        duration: TargetDuration,
        aspectRatio: AspectRatioOption,
        renderStyle: RenderStyleOption,
        personType: PersonTypeOption,
        preset: StudioPresetEntity?,
        selectedSkills: List<SkillEntity>
    ): Result<Pair<ProjectEntity, GeneratedPromptBundle>> {
        val settings = settingsStore.settingsFlow.first()
        val activeSlotCount = referenceSlots.count { it.localMediaPath.isNotBlank() || it.thumbnailPath.isNotBlank() }
        addLog(
            LogLevel.INFO,
            "Generasi v3.0 Dimulai",
            "Model: ${settings.selectedModel.modelId} | Gaya: ${renderStyle.title} | Slot: $activeSlotCount | Preset: ${selectedSkills.size}"
        )

        return runCatching {
            val resolvedSlots = mutableListOf<ResolvedReferenceSlot>()
            for (slot in referenceSlots) {
                val framePaths = when {
                    slot.keyframePaths.isNotEmpty() -> slot.keyframePaths
                    slot.thumbnailPath.isNotBlank() -> listOf(slot.thumbnailPath)
                    slot.localMediaPath.isNotBlank() && slot.mediaType == MediaType.IMAGE -> listOf(slot.localMediaPath)
                    else -> emptyList()
                }
                val encodedFrames = framePaths.mapNotNull { path ->
                    imageCompressor.encodeFileToBase64(path)?.let { (mime, b64) ->
                        EncodedMediaFrame(mimeType = mime, base64 = b64)
                    }
                }
                if (encodedFrames.isNotEmpty()) {
                    resolvedSlots.add(
                        ResolvedReferenceSlot(
                            slotId = slot.slotId,
                            role = slot.role,
                            categoryLabel = slot.categoryLabel,
                            mediaType = slot.mediaType,
                            durationMs = slot.durationMs,
                            note = slot.note,
                            frames = encodedFrames
                        )
                    )
                }
            }

            if (resolvedSlots.none { it.role == SlotRole.PRIMARY_PRODUCT && it.frames.isNotEmpty() }) {
                throw IllegalStateException("Slot 1 (Produk Utama) wajib diisi foto atau video sebelum meracik prompt.")
            }

            val bundle = geminiClient.generateAffiliatePrompts(
                GeminiGenerationRequest(
                    apiKey = settings.apiKey,
                    modelId = settings.selectedModel.modelId,
                    projectName = projectName,
                    productNotes = productNotes,
                    duration = duration,
                    aspectRatio = aspectRatio,
                    renderStyle = renderStyle,
                    personType = personType,
                    preset = preset,
                    skills = selectedSkills,
                    referenceSlots = resolvedSlots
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
                renderStyle.title,
                presetTag,
                skillTags.takeIf { it.isNotBlank() }
            ).joinToString(",")

            val primarySlot = referenceSlots.firstOrNull { it.role == SlotRole.PRIMARY_PRODUCT }
            val modelSlot = referenceSlots.firstOrNull { it.role == SlotRole.MODEL_PERSON }
            val primaryThumb = primarySlot?.let {
                it.thumbnailPath.ifBlank { it.localMediaPath }
            }.orEmpty()
            val modelThumb = modelSlot?.let {
                it.thumbnailPath.ifBlank { it.localMediaPath }
            }?.takeIf { it.isNotBlank() }

            val entity = ProjectEntity(
                id = resolvedId,
                title = projectName.trim().ifBlank { "Proyek Affiliate ${timeFormatter.format(Date(now))}" },
                notes = productNotes.trim(),
                productImagePath = primaryThumb,
                modelImagePath = modelThumb,
                durationKey = duration.name,
                aspectRatio = aspectRatio.ratio,
                selectedPresetId = preset?.id.orEmpty(),
                selectedSkillSlugsCsv = slugCsv,
                tagsCsv = combinedTags,
                generatedOutputJson = geminiClient.serializeBundle(bundle),
                isPinned = existing?.isPinned ?: false,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
                renderStyleKey = renderStyle.key,
                personTypeKey = personType.key,
                referenceSlotsJson = projectZipManager.serializeSlots(referenceSlots)
            )

            projectDao.upsert(entity)
            entity to bundle
        }.onSuccess { (entity, _) ->
            addLog(
                LogLevel.SUCCESS,
                "Proyek v3.0 Tersimpan",
                "${entity.title} • Master Prompt + Video Scene + Editing Blueprint + VO/SFX siap."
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

    fun parseProjectSlots(project: ProjectEntity): List<ReferenceSlotItem> {
        val parsed = projectZipManager.parseSlots(project.referenceSlotsJson)
        if (parsed.isNotEmpty()) return parsed
        val fallback = mutableListOf<ReferenceSlotItem>()
        fallback.add(
            ReferenceSlotItem(
                slotId = "slot_1",
                role = SlotRole.PRIMARY_PRODUCT,
                categoryLabel = "Produk Utama",
                mediaType = MediaType.IMAGE,
                localMediaPath = project.productImagePath,
                thumbnailPath = project.productImagePath,
                keyframePaths = if (project.productImagePath.isNotBlank()) listOf(project.productImagePath) else emptyList(),
                metaText = if (project.productImagePath.isNotBlank()) "Dimuat dari Proyek" else ""
            )
        )
        fallback.add(
            ReferenceSlotItem(
                slotId = "slot_2",
                role = SlotRole.MODEL_PERSON,
                categoryLabel = "Model / Orang",
                mediaType = MediaType.IMAGE,
                localMediaPath = project.modelImagePath.orEmpty(),
                thumbnailPath = project.modelImagePath.orEmpty(),
                keyframePaths = if (!project.modelImagePath.isNullOrBlank()) listOf(project.modelImagePath) else emptyList(),
                metaText = if (!project.modelImagePath.isNullOrBlank()) "Dimuat dari Proyek" else ""
            )
        )
        fallback.add(
            ReferenceSlotItem(
                slotId = "slot_3",
                role = SlotRole.STUDIO_BG,
                categoryLabel = "Studio / Latar"
            )
        )
        return fallback
    }

    suspend fun duplicateProject(project: ProjectEntity): ProjectEntity {
        val now = System.currentTimeMillis()
        val originalSlots = parseProjectSlots(project)
        val clonedSlots = originalSlots.map { slot ->
            val copiedMedia = if (slot.mediaType == MediaType.VIDEO) {
                videoExtractor.duplicateVideoFile(slot.localMediaPath).orEmpty()
            } else {
                imageCompressor.duplicateImageFile(slot.localMediaPath).orEmpty()
            }
            val copiedThumb = if (slot.thumbnailPath == slot.localMediaPath) {
                copiedMedia
            } else {
                imageCompressor.duplicateImageFile(slot.thumbnailPath).orEmpty()
            }
            val copiedKeyframes = slot.keyframePaths.mapNotNull { kf ->
                if (kf == slot.localMediaPath) copiedMedia.takeIf { it.isNotBlank() }
                else imageCompressor.duplicateImageFile(kf)
            }
            slot.copy(
                localMediaPath = copiedMedia,
                thumbnailPath = copiedThumb,
                keyframePaths = copiedKeyframes
            )
        }
        val primaryThumb = clonedSlots.firstOrNull { it.role == SlotRole.PRIMARY_PRODUCT }
            ?.let { it.thumbnailPath.ifBlank { it.localMediaPath } }.orEmpty()
        val modelThumb = clonedSlots.firstOrNull { it.role == SlotRole.MODEL_PERSON }
            ?.let { it.thumbnailPath.ifBlank { it.localMediaPath } }?.takeIf { it.isNotBlank() }

        val clone = project.copy(
            id = UUID.randomUUID().toString(),
            title = "${project.title} (Salinan)",
            productImagePath = primaryThumb,
            modelImagePath = modelThumb,
            referenceSlotsJson = projectZipManager.serializeSlots(clonedSlots),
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
        val slots = parseProjectSlots(project)
        slots.forEach { slot ->
            if (slot.mediaType == MediaType.VIDEO) {
                videoExtractor.deleteVideoFile(slot.localMediaPath)
            } else {
                imageCompressor.deleteFile(slot.localMediaPath)
            }
            imageCompressor.deleteFile(slot.thumbnailPath)
            slot.keyframePaths.forEach { imageCompressor.deleteFile(it) }
        }
        imageCompressor.deleteFile(project.productImagePath)
        imageCompressor.deleteFile(project.modelImagePath)
        projectDao.deleteById(project.id)
        addLog(LogLevel.INFO, "Proyek Dihapus", project.title)
    }

    // --- Custom Templates & JSON Export/Import ---
    suspend fun saveCustomTemplate(skill: SkillEntity) {
        skillDao.upsert(skill.copy(isBuiltIn = false, isCustomTemplate = true, updatedAt = System.currentTimeMillis()))
        addLog(LogLevel.SUCCESS, "Template Kustom Disimpan", "${skill.slashCommand} • ${skill.name}")
    }

    suspend fun deleteCustomTemplate(skillId: String) {
        skillDao.deleteById(skillId)
        addLog(LogLevel.INFO, "Template Dihapus", skillId)
    }

    suspend fun exportTemplatesJson(uri: Uri, includeBuiltIn: Boolean): Result<Int> {
        return runCatching {
            val allSkills = skillDao.getAllOnce()
            val count = templateJsonCodec.exportTemplatesToUri(uri, allSkills, includeBuiltIn)
            if (count == 0) {
                throw IllegalStateException("Belum ada template kustom untuk diekspor. Centang ekspor semua bawaan atau buat template dulu.")
            }
            count
        }.onSuccess { count ->
            addLog(LogLevel.SUCCESS, "Ekspor Template JSON", "$count template diekspor ke .json.")
        }.onFailure { err ->
            addLog(LogLevel.ERROR, "Ekspor Template Gagal", err.message ?: "Gagal ekspor template JSON.")
        }
    }

    suspend fun importTemplatesJson(uri: Uri, mode: BackupImportMode): Result<Int> {
        return runCatching {
            val imported = templateJsonCodec.readTemplatesFromUri(uri)
            if (mode == BackupImportMode.REPLACE) {
                skillDao.deleteCustomTemplates()
                skillDao.upsertAll(imported)
            } else {
                val builtInIds = skillDao.getAllOnce().filter { it.isBuiltIn }.map { it.id }.toSet()
                val normalized = imported.map { tpl ->
                    if (builtInIds.contains(tpl.id)) {
                        tpl.copy(id = "custom_${tpl.id}_${UUID.randomUUID().toString().take(4)}")
                    } else tpl
                }
                skillDao.upsertAll(normalized)
            }
            imported.size
        }.onSuccess { count ->
            addLog(LogLevel.SUCCESS, "Impor Template JSON", "$count template dimuat (${mode.name}).")
        }.onFailure { err ->
            addLog(LogLevel.ERROR, "Impor Template Gagal", err.message ?: "Berkas JSON template tidak valid.")
        }
    }

    // --- Single-Project Complete ZIP Export / Import ---
    suspend fun exportSingleProjectZip(uri: Uri, project: ProjectEntity): Result<Int> {
        return runCatching {
            val slots = parseProjectSlots(project)
            val bundle = parseBundle(project.generatedOutputJson)
            val allPresets = presetDao.getAllOnce()
            val activePreset = allPresets.firstOrNull { it.id == project.selectedPresetId }
            val savedSlugs = project.selectedSkillSlugsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
            val activeSkills = skillDao.getAllOnce().filter { savedSlugs.contains(it.slashCommand) || savedSlugs.contains(it.id) }
            projectZipManager.exportSingleProjectZip(uri, project, slots, bundle, activePreset, activeSkills)
        }.onSuccess { assetCount ->
            addLog(LogLevel.SUCCESS, "Ekspor Proyek ZIP", "${project.title} diekspor ($assetCount berkas media di assets/).")
        }.onFailure { err ->
            addLog(LogLevel.ERROR, "Ekspor Proyek ZIP Gagal", err.message ?: "Gagal mengekspor ZIP proyek.")
        }
    }

    suspend fun importSingleProjectZip(uri: Uri): Result<ImportedProjectZipResult> {
        return runCatching {
            val imported = projectZipManager.importSingleProjectZip(uri)
            projectDao.upsert(imported.project)
            if (imported.importedTemplates.isNotEmpty()) {
                skillDao.upsertAll(imported.importedTemplates)
            }
            imported
        }.onSuccess { res ->
            addLog(
                LogLevel.SUCCESS,
                "Impor Proyek ZIP Sukses",
                "${res.project.title} • ${res.assetCount} aset dipulihkan."
            )
        }.onFailure { err ->
            addLog(LogLevel.ERROR, "Impor Proyek ZIP Gagal", err.message ?: "Berkas ZIP proyek tidak valid.")
        }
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
