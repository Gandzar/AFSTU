package com.example.engine

import android.content.Context
import android.net.Uri
import com.example.data.local.ProjectEntity
import com.example.data.local.SkillEntity
import com.example.data.local.StudioPresetEntity
import com.example.data.model.GeneratedPromptBundle
import com.example.data.model.MediaType
import com.example.data.model.PersonTypeOption
import com.example.data.model.ReferenceSlotItem
import com.example.data.model.RenderStyleOption
import com.example.data.model.SlotRole
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class ImportedProjectZipResult(
    val project: ProjectEntity,
    val restoredSlots: List<ReferenceSlotItem>,
    val importedTemplates: List<SkillEntity>,
    val assetCount: Int
)

class ProjectZipManager(
    private val context: Context,
    private val imageCompressor: ImageCompressor,
    private val videoExtractor: VideoKeyframeExtractor,
    private val templateJsonCodec: TemplateJsonCodec
) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val slotsAdapter = moshi.adapter<List<ReferenceSlotItem>>(
        Types.newParameterizedType(List::class.java, ReferenceSlotItem::class.java)
    )

    fun serializeSlots(slots: List<ReferenceSlotItem>): String = slotsAdapter.toJson(slots)

    fun parseSlots(json: String): List<ReferenceSlotItem> {
        if (json.isBlank()) return emptyList()
        return runCatching { slotsAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
    }

    suspend fun exportSingleProjectZip(
        uri: Uri,
        project: ProjectEntity,
        slots: List<ReferenceSlotItem>,
        bundle: GeneratedPromptBundle?,
        activePreset: StudioPresetEntity?,
        activeSkills: List<SkillEntity>
    ): Int = withContext(Dispatchers.IO) {
        val assetFilesToWrite = mutableListOf<Pair<String, File>>()
        val zipSlotsJson = JSONArray()

        val resolvedSlots = if (slots.isNotEmpty()) {
            slots
        } else {
            buildLegacyFallbackSlots(project)
        }

        resolvedSlots.forEachIndexed { idx, slot ->
            val slotObj = JSONObject().apply {
                put("slotId", slot.slotId)
                put("role", slot.role.name)
                put("categoryLabel", slot.categoryLabel)
                put("mediaType", slot.mediaType.name)
                put("durationMs", slot.durationMs)
                put("metaText", slot.metaText)
                put("note", slot.note)
            }

            val mediaFile = slot.localMediaPath.takeIf { it.isNotBlank() }?.let(::File)
            if (mediaFile != null && mediaFile.exists()) {
                val ext = mediaFile.extension.ifBlank {
                    if (slot.mediaType == MediaType.VIDEO) "mp4" else "webp"
                }
                val assetEntry = "assets/slot_${idx + 1}_${slot.role.name.lowercase()}.$ext"
                slotObj.put("assetMediaEntry", assetEntry)
                assetFilesToWrite.add(assetEntry to mediaFile)
            }

            val thumbFile = slot.thumbnailPath.takeIf {
                it.isNotBlank() && it != slot.localMediaPath
            }?.let(::File)
            if (thumbFile != null && thumbFile.exists()) {
                val thumbEntry = "assets/slot_${idx + 1}_thumb.webp"
                slotObj.put("assetThumbEntry", thumbEntry)
                assetFilesToWrite.add(thumbEntry to thumbFile)
            }

            zipSlotsJson.put(slotObj)
        }

        val projectManifest = JSONObject().apply {
            put("app", "Kruzen Affiliate Studio")
            put("schemaVersion", 3)
            put("exportedAt", System.currentTimeMillis())
            put("id", project.id)
            put("title", project.title)
            put("notes", project.notes)
            put("durationKey", project.durationKey)
            put("aspectRatio", project.aspectRatio)
            put("selectedPresetId", project.selectedPresetId)
            put("selectedSkillSlugsCsv", project.selectedSkillSlugsCsv)
            put("tagsCsv", project.tagsCsv)
            put("renderStyleKey", project.renderStyleKey)
            put("personTypeKey", project.personTypeKey)
            put("generatedOutputJson", project.generatedOutputJson)
            put("isPinned", project.isPinned)
            put("createdAt", project.createdAt)
            put("updatedAt", project.updatedAt)
            put("referenceSlots", zipSlotsJson)
        }

        val promptsTxt = buildPromptsReadableText(project, bundle, activePreset, activeSkills)
        val templateUsedJson = templateJsonCodec.serializeSkillsToPackJson(
            skills = activeSkills,
            includeBuiltIn = true
        )

        context.contentResolver.openOutputStream(uri)?.use { out ->
            ZipOutputStream(out.buffered()).use { zos ->
                zos.putNextEntry(ZipEntry("project.json"))
                zos.write(projectManifest.toString(2).toByteArray(Charsets.UTF_8))
                zos.closeEntry()

                zos.putNextEntry(ZipEntry("prompts_lengkap.txt"))
                zos.write(promptsTxt.toByteArray(Charsets.UTF_8))
                zos.closeEntry()

                zos.putNextEntry(ZipEntry("template_used.json"))
                zos.write(templateUsedJson.toByteArray(Charsets.UTF_8))
                zos.closeEntry()

                assetFilesToWrite.distinctBy { it.first }.forEach { (entryName, file) ->
                    zos.putNextEntry(ZipEntry(entryName))
                    file.inputStream().use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        } ?: throw IllegalStateException("Gagal membuat berkas ZIP proyek.")

        assetFilesToWrite.size
    }

    suspend fun importSingleProjectZip(uri: Uri): ImportedProjectZipResult = withContext(Dispatchers.IO) {
        var projectJsonStr: String? = null
        var templateJsonStr: String? = null
        val assetBytesMap = mutableMapOf<String, ByteArray>()

        context.contentResolver.openInputStream(uri)?.use { raw ->
            ZipInputStream(raw.buffered()).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val name = entry.name.replace("\\", "/").trimStart('/')
                    if (!entry.isDirectory && !name.contains("..")) {
                        val bytes = readBoundedBytes(zis)
                        when {
                            name == "project.json" -> projectJsonStr = String(bytes, Charsets.UTF_8)
                            name == "template_used.json" -> templateJsonStr = String(bytes, Charsets.UTF_8)
                            name.startsWith("assets/") -> assetBytesMap[name] = bytes
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        } ?: throw IllegalStateException("Tidak dapat membuka berkas ZIP proyek.")

        val manifestRaw = projectJsonStr
            ?: throw IllegalArgumentException("ZIP proyek tidak memiliki project.json yang valid.")
        val root = JSONObject(manifestRaw)
        val slotsArray = root.optJSONArray("referenceSlots") ?: JSONArray()
        val restoredSlots = mutableListOf<ReferenceSlotItem>()
        var restoredAssetsCount = 0

        for (i in 0 until slotsArray.length()) {
            val obj = slotsArray.optJSONObject(i) ?: continue
            val role = runCatching { SlotRole.valueOf(obj.optString("role")) }
                .getOrDefault(SlotRole.ACCESSORY_MOTION)
            val mediaType = runCatching { MediaType.valueOf(obj.optString("mediaType")) }
                .getOrDefault(MediaType.IMAGE)

            val mediaEntry = obj.optString("assetMediaEntry")
            val thumbEntry = obj.optString("assetThumbEntry")
            val mediaBytes = assetBytesMap[mediaEntry]

            var localMediaPath = ""
            var thumbnailPath = ""
            var keyframePaths = emptyList<String>()
            var durationMs = obj.optLong("durationMs", 0L)
            var metaText = obj.optString("metaText")

            if (mediaBytes != null) {
                restoredAssetsCount++
                if (mediaType == MediaType.VIDEO) {
                    val ext = mediaEntry.substringAfterLast('.', "mp4")
                    val vidRes = videoExtractor.saveVideoBytesAndExtract(mediaBytes, ext)
                    localMediaPath = vidRes.videoPath
                    thumbnailPath = vidRes.thumbnailPath
                    keyframePaths = vidRes.keyframePaths
                    if (vidRes.durationMs > 0L) durationMs = vidRes.durationMs
                    if (metaText.isBlank()) {
                        metaText = "Video ${VideoKeyframeExtractor.formatDuration(durationMs)}"
                    }
                } else {
                    val ext = mediaEntry.substringAfterLast('.', "webp")
                    val savedPath = imageCompressor.saveRawBytesAsFile(mediaBytes, ext)
                    localMediaPath = savedPath
                    thumbnailPath = savedPath
                }
            } else if (thumbEntry.isNotBlank() && assetBytesMap[thumbEntry] != null) {
                val thumbSaved = imageCompressor.saveRawBytesAsFile(assetBytesMap[thumbEntry]!!, "webp")
                thumbnailPath = thumbSaved
                if (localMediaPath.isBlank()) localMediaPath = thumbSaved
            }

            restoredSlots.add(
                ReferenceSlotItem(
                    slotId = obj.optString("slotId").ifBlank { "slot_${i + 1}" },
                    role = role,
                    categoryLabel = obj.optString("categoryLabel").ifBlank { role.label },
                    mediaType = mediaType,
                    localMediaPath = localMediaPath,
                    thumbnailPath = thumbnailPath,
                    keyframePaths = keyframePaths,
                    durationMs = durationMs,
                    metaText = metaText,
                    note = obj.optString("note")
                )
            )
        }

        val primarySlotPath = restoredSlots.firstOrNull { it.role == SlotRole.PRIMARY_PRODUCT }
            ?.let { if (it.mediaType == MediaType.VIDEO) it.thumbnailPath else it.localMediaPath }
            .orEmpty()
        val modelSlotPath = restoredSlots.firstOrNull { it.role == SlotRole.MODEL_PERSON }
            ?.let { if (it.mediaType == MediaType.VIDEO) it.thumbnailPath else it.localMediaPath }
            ?.takeIf { it.isNotBlank() }

        val now = System.currentTimeMillis()
        val importedProject = ProjectEntity(
            id = UUID.randomUUID().toString(),
            title = root.optString("title").ifBlank { "Proyek ZIP Impor" },
            notes = root.optString("notes"),
            productImagePath = primarySlotPath,
            modelImagePath = modelSlotPath,
            durationKey = root.optString("durationKey").ifBlank { "SEC_15" },
            aspectRatio = root.optString("aspectRatio").ifBlank { "9:16" },
            selectedPresetId = root.optString("selectedPresetId"),
            selectedSkillSlugsCsv = root.optString("selectedSkillSlugsCsv"),
            tagsCsv = root.optString("tagsCsv"),
            generatedOutputJson = root.optString("generatedOutputJson"),
            isPinned = false,
            createdAt = root.optLong("createdAt", now),
            updatedAt = now,
            renderStyleKey = root.optString("renderStyleKey").ifBlank { RenderStyleOption.REALISTIC_HUMAN.key },
            personTypeKey = root.optString("personTypeKey").ifBlank { PersonTypeOption.INDO_CASUAL_GIRL.key },
            referenceSlotsJson = serializeSlots(restoredSlots)
        )

        val importedTemplates = templateJsonStr?.let { raw ->
            runCatching {
                templateJsonCodec.parseTemplatesJson(raw).filter { it.isCustomTemplate }
            }.getOrDefault(emptyList())
        }.orEmpty()

        ImportedProjectZipResult(
            project = importedProject,
            restoredSlots = restoredSlots,
            importedTemplates = importedTemplates,
            assetCount = restoredAssetsCount
        )
    }

    private fun buildLegacyFallbackSlots(project: ProjectEntity): List<ReferenceSlotItem> {
        val list = mutableListOf<ReferenceSlotItem>()
        if (project.productImagePath.isNotBlank()) {
            list.add(
                ReferenceSlotItem(
                    slotId = "slot_product",
                    role = SlotRole.PRIMARY_PRODUCT,
                    categoryLabel = SlotRole.PRIMARY_PRODUCT.label,
                    mediaType = MediaType.IMAGE,
                    localMediaPath = project.productImagePath,
                    thumbnailPath = project.productImagePath
                )
            )
        }
        if (!project.modelImagePath.isNullOrBlank()) {
            list.add(
                ReferenceSlotItem(
                    slotId = "slot_model",
                    role = SlotRole.MODEL_PERSON,
                    categoryLabel = SlotRole.MODEL_PERSON.label,
                    mediaType = MediaType.IMAGE,
                    localMediaPath = project.modelImagePath,
                    thumbnailPath = project.modelImagePath
                )
            )
        }
        return list
    }

    private fun buildPromptsReadableText(
        project: ProjectEntity,
        bundle: GeneratedPromptBundle?,
        preset: StudioPresetEntity?,
        skills: List<SkillEntity>
    ): String = buildString {
        appendLine("==========================================")
        appendLine("KRUZEN AFFILIATE STUDIO v3.0 — EXPORT PAKET")
        appendLine("==========================================")
        appendLine("Judul Proyek  : ${project.title}")
        appendLine("Gaya Render   : ${RenderStyleOption.fromKey(project.renderStyleKey).title}")
        appendLine("Tipe Model    : ${PersonTypeOption.fromKey(project.personTypeKey).title}")
        appendLine("Durasi/Rasio  : ${project.durationKey} | ${project.aspectRatio}")
        if (preset != null) appendLine("Studio Preset : ${preset.name}")
        if (skills.isNotEmpty()) {
            appendLine("Preset Aktif  : ${skills.joinToString(", ") { it.slashCommand }}")
        }
        if (project.notes.isNotBlank()) {
            appendLine("Catatan       : ${project.notes}")
        }
        appendLine()

        if (bundle == null) {
            appendLine("(Belum ada hasil generasi AI pada proyek ini.)")
            return@buildString
        }

        if (bundle.masterPromptAllInOne.isNotBlank()) {
            appendLine("--- KARTU 0: MASTER PROMPT TERPADU (ALL-IN-ONE) ---")
            appendLine(bundle.masterPromptAllInOne)
            appendLine()
        }

        appendLine("--- ANALISIS VISUAL PRODUK ---")
        appendLine("Warna Dominan : ${bundle.visualAnalysis.dominantColors}")
        appendLine("Tekstur Bahan : ${bundle.visualAnalysis.materialTexture}")
        appendLine("Bentuk/Detail : ${bundle.visualAnalysis.packagingShape}")
        appendLine("Cahaya Asli   : ${bundle.visualAnalysis.originalLighting}")
        appendLine("Konsistensi   : ${bundle.visualAnalysis.consistencyNotes}")
        appendLine()

        appendLine("--- SCENE BREAKDOWN VIDEO DETIK-PER-DETIK ---")
        bundle.videoScenes.forEachIndexed { i, scene ->
            appendLine("${i + 1}. [${scene.timeRange}] ${scene.segmentLabel}")
            appendLine("   Aksi Subjek : ${scene.subjectAction}")
            appendLine("   Kamera      : ${scene.cameraMovement}")
            appendLine("   Cahaya      : ${scene.lightingAtmosphere}")
            appendLine("   Prompt (EN) : ${scene.promptEn}")
            appendLine()
        }

        appendLine("--- EDITING & TEKS ANIMASI BELAKANG OBJEK ---")
        appendLine("Masking Layer : ${bundle.editingBlueprint.maskingGuide}")
        appendLine("Font & Warna  : ${bundle.editingBlueprint.fontRecommendation}")
        appendLine("Intro/Outro   : ${bundle.editingBlueprint.introOutroAnimation}")
        appendLine("Callout Spek  : ${bundle.editingBlueprint.calloutPlacements}")
        appendLine("Tips Editor   : ${bundle.editingBlueprint.editorTips}")
        appendLine()

        appendLine("--- NASKAH SUARA, VO, SFX & BGM ---")
        appendLine("BGM Rekomendasi: ${bundle.voiceOverAndCopy.bgmRecommendation}")
        appendLine("On-Screen Hooks:")
        bundle.voiceOverAndCopy.onScreenHooks.forEachIndexed { idx, h ->
            appendLine("  ${idx + 1}. $h")
        }
        appendLine("Voice-Over:")
        bundle.voiceOverAndCopy.voiceOverSegments.forEach { vo ->
            appendLine("  [${vo.timeRange}] ${vo.intonationCue} -> ${vo.scriptId}")
        }
        appendLine("Timeline SFX:")
        bundle.voiceOverAndCopy.sfxTimeline.forEach { sfx ->
            appendLine("  [${sfx.timeRange}] ${sfx.sfxName} (${sfx.placementNote})")
        }
        appendLine()
        appendLine("Caption:")
        appendLine(bundle.voiceOverAndCopy.affiliateCaption)
        appendLine(bundle.voiceOverAndCopy.hashtags.joinToString(" "))
        appendLine()

        appendLine("--- LOOKBOOK FOTO (3 VARIASI) ---")
        bundle.lookbookPrompts.forEachIndexed { idx, lb ->
            appendLine("${idx + 1}. ${lb.title} [${lb.lensAndFraming} | ${lb.lightingSetup}]")
            appendLine(lb.promptEn)
            appendLine()
        }
    }

    private fun readBoundedBytes(zis: ZipInputStream): ByteArray {
        val baos = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0L
        while (true) {
            val count = zis.read(buf)
            if (count == -1) break
            total += count
            if (total > MAX_ZIP_ASSET_BYTES) break
            baos.write(buf, 0, count)
        }
        return baos.toByteArray()
    }

    companion object {
        private const val MAX_ZIP_ASSET_BYTES = 64L * 1024L * 1024L
    }
}
