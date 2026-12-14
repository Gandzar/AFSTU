package com.example.engine

import android.content.Context
import android.net.Uri
import android.util.Base64
import com.example.data.local.ProjectEntity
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

enum class BackupImportMode {
    MERGE,
    REPLACE
}

data class BackupRestorePayload(
    val projects: List<ProjectEntity>,
    val sourceFormat: String
)

class BackupManager(
    private val context: Context,
    private val imageCompressor: ImageCompressor
) {

    suspend fun exportToJsonUri(uri: Uri, projects: List<ProjectEntity>): Int = withContext(Dispatchers.IO) {
        val root = JSONObject().apply {
            put("app", "Kruzen Affiliate Studio")
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put("projectCount", projects.size)
            put("projects", JSONArray().apply {
                projects.forEach { project ->
                    put(projectToJson(project, embedBase64Images = true))
                }
            })
        }

        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(root.toString(2).toByteArray(Charsets.UTF_8))
        } ?: throw IllegalStateException("Gagal menulis berkas backup JSON.")
        projects.size
    }

    suspend fun exportToZipUri(uri: Uri, projects: List<ProjectEntity>): Int = withContext(Dispatchers.IO) {
        val manifestProjects = JSONArray()
        val imageEntries = mutableListOf<Pair<String, File>>()

        projects.forEach { project ->
            val obj = projectToJson(project, embedBase64Images = false)
            val prodFile = File(project.productImagePath)
            if (prodFile.exists()) {
                val entryName = "images/${project.id}_product.${prodFile.extension.ifBlank { "webp" }}"
                obj.put("zipProductImageEntry", entryName)
                imageEntries.add(entryName to prodFile)
            }
            val modelPath = project.modelImagePath
            if (!modelPath.isNullOrBlank()) {
                val modelFile = File(modelPath)
                if (modelFile.exists()) {
                    val entryName = "images/${project.id}_model.${modelFile.extension.ifBlank { "webp" }}"
                    obj.put("zipModelImageEntry", entryName)
                    imageEntries.add(entryName to modelFile)
                }
            }
            manifestProjects.put(obj)
        }

        val manifestRoot = JSONObject().apply {
            put("app", "Kruzen Affiliate Studio")
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put("projectCount", projects.size)
            put("projects", manifestProjects)
        }

        context.contentResolver.openOutputStream(uri)?.use { out ->
            ZipOutputStream(out.buffered()).use { zos ->
                zos.putNextEntry(ZipEntry("projects.json"))
                zos.write(manifestRoot.toString(2).toByteArray(Charsets.UTF_8))
                zos.closeEntry()

                imageEntries.forEach { (entryName, file) ->
                    zos.putNextEntry(ZipEntry(entryName))
                    file.inputStream().use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        } ?: throw IllegalStateException("Gagal menulis berkas backup ZIP.")
        projects.size
    }

    suspend fun readBackupFromUri(uri: Uri): BackupRestorePayload = withContext(Dispatchers.IO) {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Tidak dapat membaca berkas backup.")

        val isZip = rawBytes.size >= 4 &&
            rawBytes[0] == 0x50.toByte() &&
            rawBytes[1] == 0x4B.toByte()

        if (isZip) {
            readZipBackup(rawBytes)
        } else {
            readJsonBackup(String(rawBytes, Charsets.UTF_8))
        }
    }

    private suspend fun readZipBackup(zipBytes: ByteArray): BackupRestorePayload {
        var manifestText: String? = null
        val imageMap = mutableMapOf<String, ByteArray>()

        ZipInputStream(zipBytes.inputStream().buffered()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val name = entry.name.replace("\\", "/").trimStart('/')
                if (!entry.isDirectory && !name.contains("..")) {
                    val bytes = readBoundedBytes(zis)
                    if (name == "projects.json") {
                        manifestText = String(bytes, Charsets.UTF_8)
                    } else if (name.startsWith("images/")) {
                        imageMap[name] = bytes
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val jsonText = manifestText
            ?: throw IllegalArgumentException("Berkas ZIP backup tidak memiliki projects.json.")
        val root = JSONObject(jsonText)
        val arr = root.optJSONArray("projects") ?: JSONArray()
        val restored = mutableListOf<ProjectEntity>()

        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val prodEntry = obj.optString("zipProductImageEntry")
            val modelEntry = obj.optString("zipModelImageEntry")

            val prodBytes = imageMap[prodEntry]
            val prodPath = if (prodBytes != null) {
                val ext = prodEntry.substringAfterLast('.', "webp")
                imageCompressor.saveRawBytesAsFile(prodBytes, ext)
            } else ""

            val modelBytes = imageMap[modelEntry]
            val modelPath = if (modelBytes != null) {
                val ext = modelEntry.substringAfterLast('.', "webp")
                imageCompressor.saveRawBytesAsFile(modelBytes, ext)
            } else null

            restored.add(jsonToProject(obj, prodPath, modelPath))
        }
        return BackupRestorePayload(projects = restored, sourceFormat = "ZIP")
    }

    private suspend fun readJsonBackup(jsonText: String): BackupRestorePayload {
        val root = JSONObject(jsonText)
        val arr = root.optJSONArray("projects") ?: JSONArray()
        val restored = mutableListOf<ProjectEntity>()

        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val prodB64 = obj.optString("productImageBase64")
            val prodPath = if (prodB64.isNotBlank()) {
                val bytes = Base64.decode(prodB64, Base64.DEFAULT)
                imageCompressor.saveRawBytesAsFile(bytes, "webp")
            } else ""

            val modelB64 = obj.optString("modelImageBase64")
            val modelPath = if (modelB64.isNotBlank()) {
                val bytes = Base64.decode(modelB64, Base64.DEFAULT)
                imageCompressor.saveRawBytesAsFile(bytes, "webp")
            } else null

            restored.add(jsonToProject(obj, prodPath, modelPath))
        }
        return BackupRestorePayload(projects = restored, sourceFormat = "JSON")
    }

    private fun projectToJson(project: ProjectEntity, embedBase64Images: Boolean): JSONObject {
        return JSONObject().apply {
            put("id", project.id)
            put("title", project.title)
            put("notes", project.notes)
            put("durationKey", project.durationKey)
            put("aspectRatio", project.aspectRatio)
            put("selectedPresetId", project.selectedPresetId)
            put("selectedSkillSlugsCsv", project.selectedSkillSlugsCsv)
            put("tagsCsv", project.tagsCsv)
            put("generatedOutputJson", project.generatedOutputJson)
            put("isPinned", project.isPinned)
            put("createdAt", project.createdAt)
            put("updatedAt", project.updatedAt)
            put("renderStyleKey", project.renderStyleKey)
            put("personTypeKey", project.personTypeKey)
            put("referenceSlotsJson", project.referenceSlotsJson)

            if (embedBase64Images) {
                val prodFile = File(project.productImagePath)
                if (prodFile.exists()) {
                    put("productImageBase64", Base64.encodeToString(prodFile.readBytes(), Base64.NO_WRAP))
                }
                val modelPath = project.modelImagePath
                if (!modelPath.isNullOrBlank()) {
                    val modelFile = File(modelPath)
                    if (modelFile.exists()) {
                        put("modelImageBase64", Base64.encodeToString(modelFile.readBytes(), Base64.NO_WRAP))
                    }
                }
            }
        }
    }

    private fun jsonToProject(obj: JSONObject, prodPath: String, modelPath: String?): ProjectEntity {
        val now = System.currentTimeMillis()
        return ProjectEntity(
            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
            title = obj.optString("title").ifBlank { "Proyek Impor" },
            notes = obj.optString("notes"),
            productImagePath = prodPath,
            modelImagePath = modelPath,
            durationKey = obj.optString("durationKey").ifBlank { "SEC_15" },
            aspectRatio = obj.optString("aspectRatio").ifBlank { "9:16" },
            selectedPresetId = obj.optString("selectedPresetId"),
            selectedSkillSlugsCsv = obj.optString("selectedSkillSlugsCsv"),
            tagsCsv = obj.optString("tagsCsv"),
            generatedOutputJson = obj.optString("generatedOutputJson"),
            isPinned = obj.optBoolean("isPinned", false),
            createdAt = obj.optLong("createdAt", now),
            updatedAt = obj.optLong("updatedAt", now),
            renderStyleKey = obj.optString("renderStyleKey").ifBlank { "REALISTIC_HUMAN" },
            personTypeKey = obj.optString("personTypeKey").ifBlank { "INDO_CASUAL_GIRL" },
            referenceSlotsJson = obj.optString("referenceSlotsJson").ifBlank { "[]" }
        )
    }

    private fun readBoundedBytes(zis: ZipInputStream): ByteArray {
        val baos = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (true) {
            val read = zis.read(buf)
            if (read == -1) break
            total += read
            if (total > MAX_ENTRY_BYTES) break
            baos.write(buf, 0, read)
        }
        return baos.toByteArray()
    }

    companion object {
        private const val MAX_ENTRY_BYTES = 16 * 1024 * 1024
    }
}
