package com.example.engine

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ProcessedVideoResult(
    val videoPath: String,
    val thumbnailPath: String,
    val keyframePaths: List<String>,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val sizeBytes: Long
)

class VideoKeyframeExtractor(
    private val context: Context,
    private val imageCompressor: ImageCompressor
) {

    private val videoDir: File by lazy {
        File(context.filesDir, "project_videos").apply {
            if (!exists()) mkdirs()
        }
    }

    suspend fun processVideoUri(uri: Uri): ProcessedVideoResult = withContext(Dispatchers.IO) {
        val mime = context.contentResolver.getType(uri).orEmpty()
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.takeIf { it.isNotBlank() }
            ?: if (mime.contains("webm", ignoreCase = true)) "webm" else "mp4"

        val outFile = File(videoDir, "vid_${UUID.randomUUID()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        } ?: throw IllegalStateException("Gagal membaca berkas video dari perangkat.")

        if (!outFile.exists() || outFile.length() == 0L) {
            outFile.delete()
            throw IllegalStateException("Berkas video kosong atau tidak didukung.")
        }

        extractFromLocalFile(outFile)
    }

    suspend fun saveVideoBytesAndExtract(bytes: ByteArray, extension: String = "mp4"): ProcessedVideoResult =
        withContext(Dispatchers.IO) {
            val cleanExt = extension.lowercase().takeIf { it in setOf("mp4", "webm", "mov", "mkv") } ?: "mp4"
            val outFile = File(videoDir, "vid_${UUID.randomUUID()}.$cleanExt")
            FileOutputStream(outFile).use { it.write(bytes) }
            extractFromLocalFile(outFile)
        }

    suspend fun extractFromLocalFile(videoFile: File): ProcessedVideoResult = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        var durationMs = 0L
        var videoW = 0
        var videoH = 0
        val keyframePaths = mutableListOf<String>()

        try {
            retriever.setDataSource(videoFile.absolutePath)
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            videoW = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                ?.toIntOrNull() ?: 0
            videoH = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                ?.toIntOrNull() ?: 0

            val sampleTimestampsUs = if (durationMs > 800L) {
                listOf(0.10, 0.35, 0.65, 0.90).map { frac ->
                    (durationMs * frac * 1000.0).toLong().coerceAtLeast(0L)
                }.distinct()
            } else {
                listOf(0L)
            }

            sampleTimestampsUs.forEach { timeUs ->
                val bmp = runCatching {
                    retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?: retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST)
                }.getOrNull()
                if (bmp != null) {
                    val saved = imageCompressor.compressBitmapToWebp(bmp, maxWidth = 768)
                    bmp.recycle()
                    keyframePaths.add(saved.filePath)
                }
            }
        } catch (_: Throwable) {
            // Fallback: preserve original video path even if codec metadata extraction fails on exotic devices
        } finally {
            runCatching { retriever.release() }
        }

        val thumb = keyframePaths.firstOrNull().orEmpty()
        ProcessedVideoResult(
            videoPath = videoFile.absolutePath,
            thumbnailPath = thumb,
            keyframePaths = keyframePaths,
            durationMs = durationMs,
            width = videoW,
            height = videoH,
            sizeBytes = videoFile.length()
        )
    }

    suspend fun duplicateVideoFile(sourcePath: String?): String? = withContext(Dispatchers.IO) {
        if (sourcePath.isNullOrBlank()) return@withContext null
        val src = File(sourcePath)
        if (!src.exists()) return@withContext null
        val ext = src.extension.ifBlank { "mp4" }
        val dst = File(videoDir, "vid_${UUID.randomUUID()}.$ext")
        src.copyTo(dst, overwrite = true)
        dst.absolutePath
    }

    suspend fun deleteVideoFile(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext
        runCatching {
            val file = File(path)
            if (file.exists() && file.parentFile?.absolutePath == videoDir.absolutePath) {
                file.delete()
            }
        }
    }

    companion object {
        fun formatDuration(durationMs: Long): String {
            if (durationMs <= 0L) return "Video"
            val totalSeconds = (durationMs / 1000L).coerceAtLeast(1L)
            val mins = totalSeconds / 60L
            val secs = totalSeconds % 60L
            return if (mins > 0L) String.format("%d:%02d", mins, secs) else "${secs}dtk"
        }
    }
}
