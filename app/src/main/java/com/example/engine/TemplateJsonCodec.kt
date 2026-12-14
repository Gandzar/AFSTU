package com.example.engine

import android.content.Context
import android.net.Uri
import com.example.data.local.SkillEntity
import com.example.data.model.PresetCategory
import com.example.data.model.TemplateJsonItem
import com.example.data.model.TemplatePackJson
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class TemplateJsonCodec(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val packAdapter = moshi.adapter(TemplatePackJson::class.java).indent("  ")
    private val itemAdapter = moshi.adapter(TemplateJsonItem::class.java)
    private val listAdapter = moshi.adapter<List<TemplateJsonItem>>(
        Types.newParameterizedType(List::class.java, TemplateJsonItem::class.java)
    )

    fun serializeSkillsToPackJson(
        skills: List<SkillEntity>,
        includeBuiltIn: Boolean
    ): String {
        val filtered = if (includeBuiltIn) {
            skills
        } else {
            skills.filter { it.isCustomTemplate || !it.isBuiltIn }
        }
        val items = filtered.map { skill ->
            TemplateJsonItem(
                id = skill.id,
                name = skill.name,
                iconKey = skill.iconKey,
                category = skill.category,
                slashCommand = skill.slashCommand,
                summary = skill.summary,
                renderStyleKey = skill.renderStyleHint,
                personTypeKey = skill.personTypeHint,
                promptInstructions = skill.markdownContent,
                motionTextGuide = skill.motionTextGuide,
                soundDesignGuide = skill.soundDesignGuide,
                isCustom = skill.isCustomTemplate || !skill.isBuiltIn
            )
        }
        return packAdapter.toJson(
            TemplatePackJson(
                app = "Kruzen Affiliate Studio",
                schemaVersion = 3,
                exportedAt = System.currentTimeMillis(),
                templates = items
            )
        )
    }

    suspend fun exportTemplatesToUri(
        uri: Uri,
        skills: List<SkillEntity>,
        includeBuiltIn: Boolean
    ): Int = withContext(Dispatchers.IO) {
        val targetList = if (includeBuiltIn) {
            skills
        } else {
            skills.filter { it.isCustomTemplate || !it.isBuiltIn }
        }
        val json = serializeSkillsToPackJson(targetList, includeBuiltIn = true)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
        } ?: throw IllegalStateException("Gagal menulis berkas template JSON.")
        targetList.size
    }

    suspend fun readTemplatesFromUri(uri: Uri): List<SkillEntity> = withContext(Dispatchers.IO) {
        val raw = context.contentResolver.openInputStream(uri)?.use {
            it.readBytes().toString(Charsets.UTF_8)
        }?.trim() ?: throw IllegalStateException("Gagal membaca berkas template JSON.")

        parseTemplatesJson(raw)
    }

    fun parseTemplatesJson(rawJson: String): List<SkillEntity> {
        val trimmed = rawJson.trim()
        val items: List<TemplateJsonItem> = when {
            trimmed.startsWith("[") -> {
                listAdapter.fromJson(trimmed).orEmpty()
            }
            trimmed.startsWith("{") -> {
                val pack = runCatching { packAdapter.fromJson(trimmed) }.getOrNull()
                if (pack != null && pack.templates.isNotEmpty()) {
                    pack.templates
                } else {
                    val single = runCatching { itemAdapter.fromJson(trimmed) }.getOrNull()
                    if (single != null && single.name.isNotBlank()) listOf(single) else emptyList()
                }
            }
            else -> emptyList()
        }

        if (items.isEmpty()) {
            throw IllegalArgumentException("Berkas JSON tidak berisi daftar template yang valid.")
        }

        val now = System.currentTimeMillis()
        return items.mapNotNull { item ->
            val name = item.name.trim()
            if (name.isBlank()) return@mapNotNull null

            val resolvedCategory = PresetCategory.fromFolderOrCode(item.category)?.folderKey
                ?: PresetCategory.STUDIO_BG.folderKey
            val cleanSlug = name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
            val slash = item.slashCommand.trim().let { rawSlash ->
                when {
                    rawSlash.startsWith("/") -> rawSlash
                    rawSlash.isNotBlank() -> "/$rawSlash"
                    else -> "/custom-${cleanSlug.ifBlank { "template" }}"
                }
            }
            val resolvedId = item.id.trim().ifBlank {
                "custom_${UUID.randomUUID().toString().take(8)}"
            }
            val instructions = item.promptInstructions.trim().ifBlank {
                "# $name\n- ${item.summary.ifBlank { "Gunakan arahan template kustom $name secara konsisten." }}"
            }

            SkillEntity(
                id = resolvedId,
                name = name,
                category = resolvedCategory,
                slashCommand = slash,
                summary = item.summary.trim().ifBlank { "Template kustom $name" },
                markdownContent = instructions,
                isBuiltIn = false,
                updatedAt = now,
                iconKey = item.iconKey.ifBlank { "auto_awesome" },
                isCustomTemplate = true,
                renderStyleHint = item.renderStyleKey.trim(),
                personTypeHint = item.personTypeKey.trim(),
                motionTextGuide = item.motionTextGuide.trim(),
                soundDesignGuide = item.soundDesignGuide.trim()
            )
        }
    }
}
