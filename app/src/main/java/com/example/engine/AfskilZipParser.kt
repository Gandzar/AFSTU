package com.example.engine

import android.content.Context
import android.net.Uri
import com.example.data.local.DefaultAfskilLibrary
import com.example.data.local.SkillEntity
import com.example.data.local.StudioPresetEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.Locale
import java.util.zip.ZipInputStream

data class ZipImportResult(
    val presets: List<StudioPresetEntity>,
    val skills: List<SkillEntity>,
    val totalEntriesScanned: Int,
    val foundDatabaseJson: Boolean,
    val warnings: List<String>
)

class AfskilZipParser(private val context: Context) {

    suspend fun parseZipUri(uri: Uri): ZipImportResult = withContext(Dispatchers.IO) {
        val presets = mutableListOf<StudioPresetEntity>()
        val skills = mutableListOf<SkillEntity>()
        val warnings = mutableListOf<String>()
        var totalEntries = 0
        var foundDatabaseJson = false
        val now = System.currentTimeMillis()
        val categories = DefaultAfskilLibrary.supportedSkillCategories.toSet()

        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            ZipInputStream(inputStream.buffered()).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    totalEntries++
                    val rawPath = entry.name.replace("\\", "/").trimStart('/')
                    if (!entry.isDirectory && !rawPath.contains("..")) {
                        val lower = rawPath.lowercase(Locale.ROOT)
                        when {
                            lower.endsWith("fusion/presets/database.json") ||
                                lower.endsWith("presets/database.json") -> {
                                foundDatabaseJson = true
                                val jsonStr = readZipEntryText(zis, MAX_TEXT_BYTES)
                                runCatching {
                                    presets.addAll(parsePresetsJson(jsonStr, now))
                                }.onFailure { err ->
                                    warnings.add("Gagal membaca $rawPath: ${err.message}")
                                }
                            }
                            lower.endsWith("/skill.md") || lower == "skill.md" -> {
                                val segments = rawPath.split("/").filter { it.isNotBlank() }
                                val matchedCat = segments.firstOrNull { seg ->
                                    categories.contains(seg.lowercase(Locale.ROOT))
                                }?.lowercase(Locale.ROOT)
                                    ?: inferCategoryFromSegments(segments)

                                if (matchedCat != null) {
                                    val mdContent = readZipEntryText(zis, MAX_TEXT_BYTES)
                                    val parsedSkill = parseSkillMarkdown(
                                        rawPath = rawPath,
                                        category = matchedCat,
                                        markdown = mdContent,
                                        now = now
                                    )
                                    skills.add(parsedSkill)
                                }
                            }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        } ?: throw IllegalStateException("Tidak dapat membuka berkas ZIP yang dipilih.")

        ZipImportResult(
            presets = presets.distinctBy { it.id },
            skills = skills.distinctBy { it.id },
            totalEntriesScanned = totalEntries,
            foundDatabaseJson = foundDatabaseJson,
            warnings = warnings
        )
    }

    private fun readZipEntryText(zis: ZipInputStream, maxBytes: Int): String {
        val baos = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val count = zis.read(buffer)
            if (count == -1) break
            total += count
            if (total > maxBytes) break
            baos.write(buffer, 0, count)
        }
        return baos.toString(Charsets.UTF_8.name())
    }

    private fun inferCategoryFromSegments(segments: List<String>): String? {
        // Fallback when SKILL.md is inside a nested folder like AFSKIL-main/skills/custom/SKILL.md
        if (segments.size < 2) return null
        val parent = segments[segments.size - 2].lowercase(Locale.ROOT)
        return parent.takeIf { it.isNotBlank() }
    }

    private fun parsePresetsJson(jsonString: String, now: Long): List<StudioPresetEntity> {
        val trimmed = jsonString.trim()
        val items = mutableListOf<StudioPresetEntity>()

        fun extractArray(arr: JSONArray) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name")
                    .ifBlank { obj.optString("title") }
                    .ifBlank { obj.optString("label") }
                    .ifBlank { "Studio Preset ${i + 1}" }
                val rawId = obj.optString("id").ifBlank {
                    name.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_")
                }
                val room = obj.optString("roomStyle")
                    .ifBlank { obj.optString("room") }
                    .ifBlank { obj.optString("environment") }
                    .ifBlank { obj.optString("setting") }
                    .ifBlank { obj.optString("description") }
                    .ifBlank { "Studio setup $name" }
                val lighting = obj.optString("lightingSetup")
                    .ifBlank { obj.optString("lighting") }
                    .ifBlank { obj.optString("light") }
                    .ifBlank { "Balanced studio key + rim fill" }
                val fusion = obj.optString("fusionAlgorithm")
                    .ifBlank { obj.optString("fusion") }
                    .ifBlank { obj.optString("algorithm") }
                    .ifBlank { "Preserve product geometry & realistic contact shadows" }
                val directives = obj.optString("promptDirectives")
                    .ifBlank { obj.optString("prompt") }
                    .ifBlank { obj.optString("rules") }
                    .ifBlank { "$room. Lighting: $lighting. Fusion: $fusion" }

                items.add(
                    StudioPresetEntity(
                        id = "zip_$rawId",
                        name = name,
                        roomStyle = room,
                        lightingSetup = lighting,
                        fusionAlgorithm = fusion,
                        promptDirectives = directives,
                        isBuiltIn = false,
                        updatedAt = now
                    )
                )
            }
        }

        if (trimmed.startsWith("[")) {
            extractArray(JSONArray(trimmed))
        } else if (trimmed.startsWith("{")) {
            val root = JSONObject(trimmed)
            val candidateKeys = listOf("presets", "rooms", "studios", "database", "items", "data")
            var extracted = false
            for (key in candidateKeys) {
                val arr = root.optJSONArray(key)
                if (arr != null) {
                    extractArray(arr)
                    extracted = true
                }
            }
            if (!extracted) {
                // Handle map-style object: { "soft_carpet": { ... }, ... }
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.optJSONObject(key) ?: continue
                    val name = obj.optString("name").ifBlank { key.replace('_', ' ').replace('-', ' ') }
                    val room = obj.optString("roomStyle").ifBlank { obj.optString("room").ifBlank { obj.optString("description") } }
                    val lighting = obj.optString("lightingSetup").ifBlank { obj.optString("lighting").ifBlank { "Soft studio lighting" } }
                    val fusion = obj.optString("fusionAlgorithm").ifBlank { obj.optString("fusion").ifBlank { "Natural contact shadow blend" } }
                    val directives = obj.optString("promptDirectives").ifBlank { obj.optString("prompt").ifBlank { "$room. $lighting" } }
                    items.add(
                        StudioPresetEntity(
                            id = "zip_${key.lowercase(Locale.ROOT)}",
                            name = name,
                            roomStyle = room.ifBlank { name },
                            lightingSetup = lighting,
                            fusionAlgorithm = fusion,
                            promptDirectives = directives,
                            isBuiltIn = false,
                            updatedAt = now
                        )
                    )
                }
            }
        }
        return items
    }

    private fun parseSkillMarkdown(
        rawPath: String,
        category: String,
        markdown: String,
        now: Long
    ): SkillEntity {
        val lines = markdown.lines()
        var frontmatterName = ""
        var frontmatterDesc = ""
        var inFrontmatter = false
        var frontmatterEnded = false
        val bodyLines = mutableListOf<String>()

        for ((index, line) in lines.withIndex()) {
            val t = line.trim()
            if (index == 0 && t == "---") {
                inFrontmatter = true
                continue
            }
            if (inFrontmatter && !frontmatterEnded) {
                if (t == "---") {
                    frontmatterEnded = true
                } else if (t.startsWith("name:")) {
                    frontmatterName = t.removePrefix("name:").trim().trim('"', '\'')
                } else if (t.startsWith("description:")) {
                    frontmatterDesc = t.removePrefix("description:").trim().trim('"', '\'')
                }
                continue
            }
            bodyLines.add(line)
        }

        val heading = bodyLines.firstOrNull { it.trim().startsWith("#") }
            ?.trimStart('#', ' ')
            ?.trim()
            .orEmpty()

        val segments = rawPath.split("/").filter { it.isNotBlank() }
        val folderSlug = segments.getOrNull(segments.size - 2) ?: category

        val resolvedName = frontmatterName.ifBlank { heading }.ifBlank {
            folderSlug.replace('-', ' ').replace('_', ' ')
                .split(" ")
                .joinToString(" ") { w -> w.replaceFirstChar { it.titlecase(Locale.ROOT) } }
        }

        val summary = frontmatterDesc.ifBlank {
            bodyLines.firstOrNull {
                val s = it.trim()
                s.isNotBlank() && !s.startsWith("#") && !s.startsWith("```")
            }?.trim()?.trimStart('-', '*', ' ')?.take(140) ?: "Aturan skill $resolvedName ($category)"
        }

        val cleanSlug = folderSlug.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9-]+"), "-")
        val slash = if (cleanSlug == category) "/$category" else "/$category-$cleanSlug"
        val id = "zip/$category/$cleanSlug"

        return SkillEntity(
            id = id,
            name = resolvedName,
            category = category,
            slashCommand = slash,
            summary = summary,
            markdownContent = markdown.take(MAX_SKILL_CHARS),
            isBuiltIn = false,
            updatedAt = now
        )
    }

    companion object {
        private const val MAX_TEXT_BYTES = 512 * 1024
        private const val MAX_SKILL_CHARS = 6000
    }
}
