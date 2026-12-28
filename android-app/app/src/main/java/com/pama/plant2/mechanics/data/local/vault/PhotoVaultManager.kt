package com.pama.plant2.mechanics.data.local.vault

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import androidx.exifinterface.media.ExifInterface
import com.pama.plant2.mechanics.data.local.db.PhotoVaultDao
import com.pama.plant2.mechanics.data.local.db.PhotoVaultEntity
import com.pama.plant2.mechanics.domain.model.PhotoEntityType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhotoVaultManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val photoVaultDao: PhotoVaultDao
) {
    private val vaultRoot: File
        get() = File(context.filesDir, "photo_vault").apply { if (!exists()) mkdirs() }

    private fun vaultKey(entityType: PhotoEntityType, recordId: String): String =
        "${entityType.folder}__$recordId"

    suspend fun saveCompressedPhotoFromUri(
        entityType: PhotoEntityType,
        recordId: String,
        sourceUri: Uri,
        maxDimensionPx: Int = 768,
        quality: Double = 0.72
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeOrientedBitmap(sourceUri, maxDimensionPx) ?: return@withContext null
            val scaled = scaleBitmap(bitmap, maxDimensionPx)
            if (scaled !== bitmap) bitmap.recycle()

            val dir = File(File(vaultRoot, entityType.folder), sanitizeSegment(recordId)).apply {
                if (!exists()) mkdirs()
            }
            val fileName = "photo_${System.currentTimeMillis()}_${(100..999).random()}.jpg"
            val destFile = File(dir, fileName)
            FileOutputStream(destFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, (quality * 100).toInt().coerceIn(30, 95), fos)
            }
            scaled.recycle()
            destFile.absolutePath
        }.getOrNull()
    }

    suspend fun saveDataUrlPhoto(
        entityType: PhotoEntityType,
        recordId: String,
        dataUrlOrPath: String,
        index: Int
    ): String? = withContext(Dispatchers.IO) {
        val trimmed = dataUrlOrPath.trim()
        if (trimmed.isEmpty()) return@withContext null
        if (trimmed.startsWith("/") && File(trimmed).exists()) return@withContext trimmed
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) return@withContext trimmed
        if (!trimmed.startsWith("data:image")) return@withContext null

        runCatching {
            val base64Part = trimmed.substringAfter("base64,", "")
            if (base64Part.isEmpty()) return@withContext null
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            val dir = File(File(vaultRoot, entityType.folder), sanitizeSegment(recordId)).apply {
                if (!exists()) mkdirs()
            }
            val destFile = File(dir, "sheet_img_${index}_${System.currentTimeMillis()}.jpg")
            destFile.writeBytes(bytes)
            destFile.absolutePath
        }.getOrNull()
    }

    suspend fun syncVaultPhotos(
        entityType: PhotoEntityType,
        recordId: String,
        paths: List<String>
    ) = withContext(Dispatchers.IO) {
        val cleaned = paths.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val id = vaultKey(entityType, recordId)
        val entry = PhotoVaultEntity(
            id = id,
            entityType = entityType.folder,
            recordId = recordId,
            localPaths = cleaned,
            isCleared = cleaned.isEmpty(),
            updatedAt = System.currentTimeMillis()
        )
        photoVaultDao.upsert(entry)
    }

    suspend fun resolveOrHydratePhotos(
        entityType: PhotoEntityType,
        recordId: String,
        incomingPhotos: List<String>
    ): List<String> = withContext(Dispatchers.IO) {
        val vaultEntry = photoVaultDao.getById(vaultKey(entityType, recordId))
        if (vaultEntry?.isCleared == true && incomingPhotos.isEmpty()) {
            return@withContext emptyList()
        }
        if (incomingPhotos.isNotEmpty()) {
            val materialized = incomingPhotos.mapIndexedNotNull { idx, raw ->
                saveDataUrlPhoto(entityType, recordId, raw, idx)
            }.distinct()
            if (materialized.isNotEmpty()) {
                syncVaultPhotos(entityType, recordId, materialized)
                return@withContext materialized
            }
        }
        val existing = vaultEntry?.localPaths?.filter {
            it.startsWith("http") || File(it).exists()
        } ?: emptyList()
        existing
    }

    suspend fun deleteVaultForRecord(entityType: PhotoEntityType, recordId: String) = withContext(Dispatchers.IO) {
        photoVaultDao.deleteByRecord(entityType.folder, recordId)
        val dir = File(File(vaultRoot, entityType.folder), sanitizeSegment(recordId))
        if (dir.exists()) dir.deleteRecursively()
    }

    suspend fun clearAllVault() = withContext(Dispatchers.IO) {
        photoVaultDao.deleteAll()
        if (vaultRoot.exists()) vaultRoot.deleteRecursively()
        vaultRoot.mkdirs()
    }

    fun encodePhotosForSheetCell(
        paths: List<String>,
        maxCellChars: Int = 46_000,
        maxDimension: Int = 480
    ): Pair<String, List<String>> {
        val limited = paths.filter { it.isNotBlank() }.take(10)
        if (limited.isEmpty()) return "" to emptyList()

        val resultEncoded = mutableListOf<String>()
        var currentLen = 0
        for (path in limited) {
            val encoded = when {
                path.startsWith("http://") || path.startsWith("https://") -> path
                path.startsWith("data:image") -> path
                File(path).exists() -> encodeFileToSmallDataUrl(File(path), maxDimension) ?: continue
                else -> continue
            }
            val addedLen = encoded.length + 12
            if (currentLen + addedLen > maxCellChars && resultEncoded.isNotEmpty()) break
            resultEncoded.add(encoded)
            currentLen += addedLen
        }
        val primary = resultEncoded.firstOrNull().orEmpty()
        return primary to resultEncoded
    }

    fun getShareableFile(path: String): File? {
        val f = File(path)
        return if (f.exists() && f.isFile) f else null
    }

    private fun encodeFileToSmallDataUrl(file: File, maxDimension: Int): String? = runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
        val maxSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        while (maxSide / sampleSize > maxDimension * 2) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inTempStorage = ByteArray(16 * 1024)
        }
        val rawBitmap = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return null
        val scaled = scaleBitmap(rawBitmap, maxDimension)
        if (scaled !== rawBitmap) rawBitmap.recycle()
        try {
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 60, baos)
            val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$b64"
        } finally {
            scaled.recycle()
        }
    }.getOrNull()

    private fun decodeOrientedBitmap(uri: Uri, maxDim: Int): Bitmap? {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }
        val maxSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        while (maxSide / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
            ?: return null

        val orientation = runCatching {
            resolver.openInputStream(uri)?.use { input ->
                ExifInterface(input).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val rotation = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (rotation == 0f) return decoded
        val matrix = Matrix().apply { postRotate(rotation) }
        val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (rotated !== decoded) decoded.recycle()
        return rotated
    }

    private fun scaleBitmap(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDim && h <= maxDim) return src
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        val newW = maxOf(1, (w * ratio).toInt())
        val newH = maxOf(1, (h * ratio).toInt())
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }

    private fun sanitizeSegment(raw: String): String =
        raw.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "default" }
}
