package io.github.supermonster003.autojs6.plugin.imagequant

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.autojs.autojs.runtime.api.PngQuantBridge
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class PngQuantDocumentationInstrumentedTest {

    @Test
    fun readmeComparisonArtifactIsReproducibleAndPortable() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val sourceBytes = instrumentation.context.assets.open(SOURCE_ASSET).use { it.readBytes() }
        val expectedBytes = instrumentation.context.assets.open(QUANTIZED_ASSET).use { it.readBytes() }
        assertEquals(SOURCE_BYTES, sourceBytes.size)
        assertEquals(SOURCE_SHA256, sourceBytes.sha256())
        assertEquals(QUANTIZED_BYTES, expectedBytes.size)
        assertEquals(QUANTIZED_SHA256, expectedBytes.sha256())

        val bitmap = BitmapFactory.decodeByteArray(sourceBytes, 0, sourceBytes.size)
        assertNotNull("Unable to decode $SOURCE_ASSET", bitmap)
        try {
            assertEquals(1536, bitmap.width)
            assertEquals(1024, bitmap.height)
            val result = PngQuantBridge.nativeQuantizeWithResourceControls(
                bitmap,
                256,
                4,
                0,
                100,
                1.0F,
                0,
                true,
                16_000_000L,
                256L * 1024L * 1024L,
                PngQuantBridge.CancellationToken(),
            )
            val actualAbi = PngQuantBridge.nativeRuntimeAbi()
            assertEquals(1536, result.bytes.pngInt(16))
            assertEquals(1024, result.bytes.pngInt(20))
            assertEquals(8, result.bytes[24].toInt() and 0xff)
            assertEquals(3, result.bytes[25].toInt() and 0xff)
            assertTrue(result.bytes.size <= SOURCE_BYTES * 0.35)
            assertTrue(result.quality in 60..75)
            assertTrue(result.quantizationError in 0.0..15.0)
            assertTrue(result.peakWorkingMemoryBytes > 0L)

            val outputBitmap = BitmapFactory.decodeByteArray(result.bytes, 0, result.bytes.size)
            assertNotNull("Unable to decode quantized PNG for $actualAbi", outputBitmap)
            val meanAbsoluteRgbError = try {
                assertEquals(bitmap.width, outputBitmap.width)
                assertEquals(bitmap.height, outputBitmap.height)
                if (actualAbi == DOCUMENTED_ABI) {
                    // The encoder links Android's libz, so lossless deflate bytes may vary by OS.
                    assertGoldenPixels(expectedBytes, outputBitmap)
                }
                bitmap.meanAbsoluteRgbError(outputBitmap)
            } finally {
                outputBitmap.recycle()
            }
            assertTrue("Mean RGB error for $actualAbi was $meanAbsoluteRgbError", meanAbsoluteRgbError <= 6.0)

            Log.i(
                TAG,
                "abi=$actualAbi sourceBytes=${sourceBytes.size} outputBytes=${result.bytes.size} " +
                    "quality=${result.quality} error=${result.quantizationError} " +
                    "meanAbsoluteRgbError=$meanAbsoluteRgbError peakBytes=${result.peakWorkingMemoryBytes} " +
                    "sha256=${result.bytes.sha256()}",
            )
            if (actualAbi == DOCUMENTED_ABI) {
                assertEquals(DOCUMENTED_QUALITY, result.quality)
                assertEquals(DOCUMENTED_ERROR, result.quantizationError, 0.0)
            }
        } finally {
            bitmap.recycle()
        }
    }

    @Test
    fun pixelGoldenAcceptsLosslessPngReencoding() {
        val expectedBytes = InstrumentationRegistry.getInstrumentation().context.assets
            .open(QUANTIZED_ASSET).use { it.readBytes() }
        withBitmap(requireNotNull(BitmapFactory.decodeByteArray(expectedBytes, 0, expectedBytes.size))) { expected ->
            val reencoded = expected.pngBytes()
            assertFalse("The reencoded fixture must exercise different PNG bytes", expectedBytes.contentEquals(reencoded))
            withBitmap(requireNotNull(BitmapFactory.decodeByteArray(reencoded, 0, reencoded.size))) { actual ->
                assertGoldenPixels(expectedBytes, actual)
            }
        }
    }

    @Test
    fun pixelGoldenRejectsColorAlphaAndDimensionChanges() {
        withBitmap(Bitmap.createBitmap(2, 3, Bitmap.Config.ARGB_8888)) { expected ->
            expected.eraseColor(0xff000000.toInt())
            val expectedBytes = expected.pngBytes()
            // Change one channel of one pixel; even a one-level difference must fail.
            // Black keeps the alpha-only case free from premultiplication rounding in RGB.
            listOf(0xff010000, 0xff000100, 0xff000001, 0xfe000000).forEach { changedColor ->
                withBitmap(requireNotNull(expected.copy(Bitmap.Config.ARGB_8888, true))) { actual ->
                    actual.setPixel(1, 2, changedColor.toInt())
                    assertThrows(AssertionError::class.java) { assertGoldenPixels(expectedBytes, actual) }
                }
            }
            listOf(3 to 2, 2 to 4).forEach { (width, height) ->
                withBitmap(Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)) { actual ->
                    actual.eraseColor(0xff000000.toInt())
                    assertThrows(AssertionError::class.java) { assertGoldenPixels(expectedBytes, actual) }
                }
            }
        }
    }

    private fun assertGoldenPixels(expectedBytes: ByteArray, actual: Bitmap) {
        val expected = BitmapFactory.decodeByteArray(expectedBytes, 0, expectedBytes.size)
        assertNotNull("Unable to decode golden PNG", expected)
        withBitmap(expected) {
            assertEquals("Golden PNG width", it.width, actual.width)
            assertEquals("Golden PNG height", it.height, actual.height)
            val expectedRow = IntArray(it.width)
            val actualRow = IntArray(actual.width)
            for (y in 0 until it.height) {
                it.getPixels(expectedRow, 0, it.width, 0, y, it.width, 1)
                actual.getPixels(actualRow, 0, actual.width, 0, y, actual.width, 1)
                assertArrayEquals("Golden PNG ARGB pixels at row $y", expectedRow, actualRow)
            }
        }
    }

    private fun Bitmap.pngBytes(): ByteArray = ByteArrayOutputStream().use {
        assertTrue("Unable to encode PNG fixture", compress(Bitmap.CompressFormat.PNG, 100, it))
        it.toByteArray()
    }

    private inline fun <T> withBitmap(bitmap: Bitmap, block: (Bitmap) -> T): T =
        try {
            block(bitmap)
        } finally {
            bitmap.recycle()
        }

    private fun ByteArray.sha256(): String = MessageDigest.getInstance("SHA-256")
        .digest(this)
        .joinToString("") { "%02x".format(it) }

    private fun ByteArray.pngInt(offset: Int): Int =
        ((this[offset].toInt() and 0xff) shl 24) or
            ((this[offset + 1].toInt() and 0xff) shl 16) or
            ((this[offset + 2].toInt() and 0xff) shl 8) or
            (this[offset + 3].toInt() and 0xff)

    private fun Bitmap.meanAbsoluteRgbError(other: Bitmap): Double {
        val sourcePixels = IntArray(width * height)
        val outputPixels = IntArray(width * height)
        getPixels(sourcePixels, 0, width, 0, 0, width, height)
        other.getPixels(outputPixels, 0, width, 0, 0, width, height)
        var total = 0L
        sourcePixels.indices.forEach { index ->
            val source = sourcePixels[index]
            val output = outputPixels[index]
            total += abs((source shr 16 and 0xff) - (output shr 16 and 0xff))
            total += abs((source shr 8 and 0xff) - (output shr 8 and 0xff))
            total += abs((source and 0xff) - (output and 0xff))
        }
        return total.toDouble() / (sourcePixels.size * 3L)
    }

    private companion object {
        const val TAG = "PngQuantDocs"
        const val SOURCE_ASSET = "market-source.png"
        const val QUANTIZED_ASSET = "market-quantized.png"
        const val DOCUMENTED_ABI = "x86_64"
        const val SOURCE_BYTES = 2_416_557
        const val QUANTIZED_BYTES = 724_168
        const val SOURCE_SHA256 = "64a51891db0f772184f63a90e04b2775e6f0c379c8c07ba2c0d54b7d7f6ccdb4"
        const val QUANTIZED_SHA256 = "c89c44b41fab5d2110d1f53a31dbc7226dfe2b58df4d1b35b4be9095b0bdf6f1"
        const val DOCUMENTED_QUALITY = 69
        const val DOCUMENTED_ERROR = 9.832701580618945
    }
}
