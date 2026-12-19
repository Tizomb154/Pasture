package com.farm.cattlemanager.core.media

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.FileOutputStream

class WebpCompressorTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun compress_resizesToMaxDimension() {
        // Large bitmap: 2048x1536 → should become 1024x768
        val largeBitmap = TestBitmap.create(2048, 1536)
        val result = WebpCompressor.compress(largeBitmap)

        assertNotNull(result)
        assertEquals(1024, result!!.width)
        assertEquals(768, result!!.height)
    }

    @Test
    fun compress_preservesAspectRatioPortrait() {
        val portrait = TestBitmap.create(800, 1600) // 1:2
        val result = WebpCompressor.compress(portrait)

        assertNotNull(result)
        assertEquals(512, result!!.width)
        assertEquals(1024, result!!.height)
    }

    @Test
    fun compress_preservesAspectRatioLandscape() {
        val landscape = TestBitmap.create(1600, 800) // 2:1
        val result = WebpCompressor.compress(landscape)

        assertNotNull(result)
        assertEquals(1024, result!!.width)
        assertEquals(512, result!!.height)
    }

    @Test
    fun compress_quality75ProducesExpectedSizeRange() {
        val bitmap = TestBitmap.create(1024, 1024)
        val bytes = WebpCompressor.compressToBytes(bitmap)

        // 75% quality on 1MP should be ~60-120KB
        assertNotNull(bytes)
        assertTrue("Expected 60-120KB, got ${bytes!!.size / 1024}KB", bytes!!.size in 60_000..130_000)
    }

    @Test
    fun compress_toFile_writesLocalPhotosDirectory() {
        val bitmap = TestBitmap.create(1024, 768)
        val file = WebpCompressor.compressToFile(bitmap, "A-001_abc123", context)

        assertNotNull(file)
        assertTrue(file!!.exists())
        assertTrue(file!!.path.contains("photos"))
        assertTrue(file!!.name.endsWith(".webp"))
        assertTrue(file!!.name.contains("A-001"))
    }

    @Test
    fun compress_toFile_atomicWrite_noPartialFiles() {
        val bitmap = TestBitmap.create(1024, 768)
        val file = WebpCompressor.compressToFile(bitmap, "atomic_test", context)

        assertNotNull(file)
        assertTrue(file!!.exists())
        // No .tmp files should remain
        val photosDir = File(context.filesDir, "photos")
        val tmpFiles = photosDir.listFiles { _, name -> name.endsWith(".tmp") }
        assertTrue("Found leftover .tmp files: ${tmpFiles?.size ?: 0}", tmpFiles == null || tmpFiles.isEmpty())
    }

    @Test
    fun compress_malformedInput_returnsNull() {
        val result = WebpCompressor.compressToBytes(null)

        assertNull(result)
    }

    @Test
    fun decodeFileBounds_returnsCorrectDimensions() {
        val bitmap = TestBitmap.create(2048, 1536)
        val tempFile = File.createTempFile("test_bounds", ".webp", context.cacheDir)
        FileOutputStream(tempFile).use { bitmap.compress(android.graphics.Bitmap.CompressFormat.WEBP, 75, it) }

        val (width, height) = WebpCompressor.decodeFileBounds(tempFile.absolutePath)

        assertEquals(2048, width)
        assertEquals(1536, height)
        tempFile.delete()
    }

    @Test
    fun decodeFileSafely_downsamplesLargeImage() {
        val bitmap = TestBitmap.create(4000, 3000) // 12MP
        val tempFile = File.createTempFile("test_large", ".webp", context.cacheDir)
        FileOutputStream(tempFile).use { bitmap.compress(android.graphics.Bitmap.CompressFormat.WEBP, 75, it) }

        val result = WebpCompressor.decodeFileSafely(tempFile.absolutePath)

        assertNotNull(result)
        // Should be downscaled to max 1024
        assertTrue("Width ${result!!.width} > 1024", result.width <= 1024)
        assertTrue("Height ${result.height} > 1024", result.height <= 1024)
        // Aspect ratio preserved (4:3)
        assertEquals(1024, result.width)
        assertEquals(768, result.height)
        tempFile.delete()
    }
}