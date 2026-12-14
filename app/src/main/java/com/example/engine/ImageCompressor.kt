package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

data class CompressedImageResult(
    val filePath: String,
    val width: Int,
    val height: Int,
    val sizeBytes: Long
)

class ImageCompressor(private val context: Context) {

    private val imageDir: File by lazy {
        File(context.filesDir, "project_images").apply {
            if (!exists()) mkdirs()
        }
    }

    suspend fun compressFromUri(uri: Uri): CompressedImageResult = withContext(Dispatchers.IO) {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Gagal membaca berkas gambar dari perangkat.")
        compressAndSaveBytes(rawBytes)
    }

    suspend fun compressAndSaveBytes(rawBytes: ByteArray): CompressedImageResult = withContext(Dispatchers.IO) {
        val orientation = runCatching {
            ExifInterface(ByteArrayInputStream(rawBytes)).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
            throw IllegalArgumentException("Format gambar tidak valid atau rusak.")
        }

        val sampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, MAX_WIDTH_PX * 2)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
            ?: throw IllegalStateException("Gagal mendekode piksel gambar.")

        val rotated = applyExifOrientation(decoded, orientation)
        if (rotated !== decoded) decoded.recycle()

        val scaled = scaleToMaxWidth(rotated, MAX_WIDTH_PX)
        if (scaled !== rotated) rotated.recycle()

        val outFile = File(imageDir, "img_${UUID.randomUUID()}.webp")
        val compressedBytes = ByteArrayOutputStream().use { baos ->
            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            scaled.compress(format, QUALITY_PERCENT, baos)
            baos.toByteArray()
        }

        val finalW = scaled.width
        val finalH = scaled.height
        scaled.recycle()

        FileOutputStream(outFile).use { fos ->
            fos.write(compressedBytes)
        }

        CompressedImageResult(
            filePath = outFile.absolutePath,
            width = finalW,
            height = finalH,
            sizeBytes = outFile.length()
        )
    }

    suspend fun compressBitmapToWebp(
        bitmap: Bitmap,
        maxWidth: Int = MAX_WIDTH_PX
    ): CompressedImageResult = withContext(Dispatchers.IO) {
        val scaled = scaleToMaxWidth(bitmap, maxWidth)
        val outFile = File(imageDir, "img_${UUID.randomUUID()}.webp")
        val compressedBytes = ByteArrayOutputStream().use { baos ->
            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            scaled.compress(format, QUALITY_PERCENT, baos)
            baos.toByteArray()
        }
        val finalW = scaled.width
        val finalH = scaled.height
        if (scaled !== bitmap) scaled.recycle()

        FileOutputStream(outFile).use { fos ->
            fos.write(compressedBytes)
        }

        CompressedImageResult(
            filePath = outFile.absolutePath,
            width = finalW,
            height = finalH,
            sizeBytes = outFile.length()
        )
    }

    suspend fun duplicateImageFile(sourcePath: String?): String? = withContext(Dispatchers.IO) {
        if (sourcePath.isNullOrBlank()) return@withContext null
        val src = File(sourcePath)
        if (!src.exists()) return@withContext null
        val ext = src.extension.ifBlank { "webp" }
        val dst = File(imageDir, "img_${UUID.randomUUID()}.$ext")
        src.copyTo(dst, overwrite = true)
        dst.absolutePath
    }

    suspend fun saveRawBytesAsFile(bytes: ByteArray, extension: String = "webp"): String =
        withContext(Dispatchers.IO) {
            val outFile = File(imageDir, "img_${UUID.randomUUID()}.$extension")
            FileOutputStream(outFile).use { it.write(bytes) }
            outFile.absolutePath
        }

    suspend fun encodeFileToBase64(path: String): Pair<String, String>? = withContext(Dispatchers.IO) {
        val file = File(path)
        if (!file.exists()) return@withContext null
        val bytes = file.readBytes()
        val mime = when (file.extension.lowercase()) {
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            else -> "image/webp"
        }
        mime to Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    suspend fun deleteFile(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext
        runCatching {
            val file = File(path)
            if (file.exists() && file.parentFile?.absolutePath == imageDir.absolutePath) {
                file.delete()
            }
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqMax: Int): Int {
        var inSampleSize = 1
        val maxSide = max(width, height)
        if (maxSide > reqMax) {
            val halfMax = maxSide / 2
            while ((halfMax / inSampleSize) >= reqMax) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun scaleToMaxWidth(bitmap: Bitmap, maxWidth: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val targetWidth = if (w > maxWidth) maxWidth else w
        val ratio = targetWidth.toFloat() / w.toFloat()
        var targetHeight = (h * ratio).roundToInt().coerceAtLeast(1)

        if (targetHeight > MAX_HEIGHT_CAP_PX) {
            val hRatio = MAX_HEIGHT_CAP_PX.toFloat() / targetHeight.toFloat()
            targetHeight = MAX_HEIGHT_CAP_PX
            val adjustedWidth = (targetWidth * hRatio).roundToInt().coerceAtLeast(1)
            return Bitmap.createScaledBitmap(bitmap, adjustedWidth, targetHeight, true)
        }

        if (targetWidth == w) return bitmap
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    companion object {
        const val MAX_WIDTH_PX = 1024
        const val MAX_HEIGHT_CAP_PX = 1820
        const val QUALITY_PERCENT = 82
    }
}
