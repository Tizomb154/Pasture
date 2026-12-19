package com.farm.cattlemanager.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import java.io.File
import java.io.FileOutputStream

object WebpCompressor {
    private const val MAX_DIMENSION = 1024
    private const val QUALITY = 75
    private const val TAG = "WebpCompressor"

    @JvmStatic
    fun compress(bitmap: Bitmap?): Bitmap? = bitmap?.let { input ->
        val (width, height) = calculateDimensions(input.width, input.height)
        if (width == input.width && height == input.height) {
            input.copy(Bitmap.Config.ARGB_8888, true)
        } else {
            Bitmap.createScaledBitmap(input, width, height, true)
        }
    }

    @JvmStatic
    fun compressToBytes(bitmap: Bitmap?): ByteArray? = bitmap?.let { input ->
        val scaled = compress(input) ?: return@let null
        val output = java.io.ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.WEBP, QUALITY, output)
        output.toByteArray()
    }

    @JvmStatic
    fun compressToFile(bitmap: Bitmap?, fileNamePrefix: String, context: Context): File? = bitmap?.let { input ->
        val bytes = compressToBytes(input) ?: return@let null
        val photosDir = File(context.filesDir, "photos")
        if (!photosDir.exists()) photosDir.mkdirs()
        val safePrefix = fileNamePrefix.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val ts = System.currentTimeMillis()
        val tempFile = File(photosDir, "${safePrefix}_${ts}.webp.tmp")
        val finalFile = File(photosDir, "${safePrefix}_${ts}.webp")
        FileOutputStream(tempFile).use { it.write(bytes) }
        if (!tempFile.renameTo(finalFile)) {
            Log.w(TAG, "Failed to rename temp file, falling back to direct write")
            tempFile.delete()
            FileOutputStream(finalFile).use { it.write(bytes) }
        }
        finalFile
    }

    @JvmStatic
    fun decodeFileBounds(filePath: String): Pair<Int, Int> {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(filePath, options)
        return options.outWidth to options.outHeight
    }

    @JvmStatic
    fun decodeFileSafely(filePath: String): Bitmap? {
        val (originalWidth, originalHeight) = decodeFileBounds(filePath)
        val (targetWidth, targetHeight) = calculateDimensions(originalWidth, originalHeight)

        val sampleSize = calculateInSampleSize(originalWidth, originalHeight, targetWidth, targetHeight)
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = BitmapFactory.decodeFile(filePath, options)
        return bitmap?.let { downsampled ->
            if (downsampled.width != targetWidth || downsampled.height != targetHeight) {
                Bitmap.createScaledBitmap(downsampled, targetWidth, targetHeight, true)
            } else {
                downsampled
            }
        }
    }

    private fun calculateInSampleSize(srcWidth: Int, srcHeight: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (srcHeight > reqHeight || srcWidth > reqWidth) {
            val halfHeight = srcHeight / 2
            val halfWidth = srcWidth / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun calculateDimensions(originalWidth: Int, originalHeight: Int): Pair<Int, Int> {
        if (originalWidth <= MAX_DIMENSION && originalHeight <= MAX_DIMENSION) {
            return originalWidth to originalHeight
        }
        val ratio = originalWidth.toDouble() / originalHeight
        return if (ratio >= 1.0) {
            MAX_DIMENSION to (MAX_DIMENSION / ratio).toInt()
        } else {
            (MAX_DIMENSION * ratio).toInt() to MAX_DIMENSION
        }
    }
}