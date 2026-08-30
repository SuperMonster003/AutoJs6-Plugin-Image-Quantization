package io.github.supermonster003.autojs6.plugin.imagequant

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.autojs.autojs.runtime.api.PngQuantBridge
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.nio.charset.StandardCharsets

@RunWith(AndroidJUnit4::class)
class PngQuantOptionsInstrumentedTest {

    @Test
    fun legacyEntryIsByteIdenticalToItsExplicitOptionDefaults() = withBitmap(fourColorBitmap()) { bitmap ->
        val legacy = PngQuantBridge.nativeQuantize(bitmap, 80)
        val explicit = quantize(bitmap, Options(minQuality = 80, maxQuality = 80))

        assertArrayEquals(legacy, explicit)
    }

    @Test
    fun integerAndDitheringOptionsClampAtDocumentedBounds() = withBitmap(fourColorBitmap()) { bitmap ->
        val cases = listOf(
            Options(maxColors = 1) to Options(maxColors = 2),
            Options(maxColors = 257) to Options(maxColors = 256),
            Options(speed = 0) to Options(speed = 1),
            Options(speed = 11) to Options(speed = 10),
            Options(minQuality = -1) to Options(minQuality = 0),
            Options(maxQuality = 101) to Options(maxQuality = 100),
            Options(ditheringLevel = -1.0F) to Options(ditheringLevel = 0.0F),
            Options(ditheringLevel = 2.0F) to Options(ditheringLevel = 1.0F),
            Options(posterizeBits = -1) to Options(posterizeBits = 0),
            Options(posterizeBits = 5) to Options(posterizeBits = 4),
        )

        cases.forEach { (outside, boundary) ->
            assertArrayEquals("Expected $outside to clamp to $boundary", quantize(bitmap, boundary), quantize(bitmap, outside))
        }
    }

    @Test
    fun malformedOptionRelationshipsRaiseTypedJavaErrors() = withBitmap(fourColorBitmap()) { bitmap ->
        assertIllegalArgument("minQuality") {
            quantize(bitmap, Options(minQuality = 81, maxQuality = 80))
        }
        assertIllegalArgument("ditheringLevel") {
            quantize(bitmap, Options(ditheringLevel = Float.NaN))
        }
        assertIllegalArgument("ditheringLevel") {
            quantize(bitmap, Options(ditheringLevel = Float.POSITIVE_INFINITY))
        }

        assertTrue(PngQuantBridge.nativeQuantize(bitmap, 80).isNotEmpty())
    }

    @Test
    fun maxColorsLimitsTheEncodedPngPalette() = withBitmap(gradientBitmap()) { bitmap ->
        val encoded = quantize(bitmap, Options(maxColors = 4))

        assertTrue("Expected no more than four palette entries", encoded.paletteSize() in 2..4)
    }

    @Test
    fun bestEffortReturnsQualityMetricsWhileStrictMinimumHasTypedFailure() =
        withBitmap(gradientBitmap()) { bitmap ->
            val result = quantizeWithResult(
                bitmap,
                Options(maxColors = 2, minQuality = 0, maxQuality = 100),
            )

            assertTrue(result.bytes.isNotEmpty())
            assertTrue(result.quality in 0..100)
            assertTrue(result.quantizationError >= 0.0 && result.quantizationError.isFinite())
            assertTrue("Expected at most two palette entries", result.bytes.paletteSize() in 1..2)

            val error = runCatching {
                quantizeWithResult(
                    bitmap,
                    Options(maxColors = 2, minQuality = 100, maxQuality = 100),
                )
            }.exceptionOrNull()
            assertTrue("Expected QualityTooLowException but was $error", error is PngQuantBridge.QualityTooLowException)
        }

    @Test
    fun pluginInfoAdvertisesTheOptionalOptionsApi() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val info = context.imageQuantPluginInfo()

        assertEquals(
            ImageQuantRuntimeCapabilities.OPTIONS_API_VERSION,
            info.capabilities?.getInt(ImageQuantRuntimeCapabilities.META_DATA_OPTIONS_API_VERSION),
        )
    }

    private fun quantize(bitmap: Bitmap, options: Options): ByteArray =
        PngQuantBridge.nativeQuantizeWithOptions(
            bitmap,
            options.maxColors,
            options.speed,
            options.minQuality,
            options.maxQuality,
            options.ditheringLevel,
            options.posterizeBits,
        )

    private fun quantizeWithResult(bitmap: Bitmap, options: Options): PngQuantBridge.Result =
        PngQuantBridge.nativeQuantizeWithResult(
            bitmap,
            options.maxColors,
            options.speed,
            options.minQuality,
            options.maxQuality,
            options.ditheringLevel,
            options.posterizeBits,
        )

    private fun assertIllegalArgument(messagePart: String, block: () -> Unit) {
        val error = runCatching(block).exceptionOrNull()
        assertTrue("Expected IllegalArgumentException but was $error", error is IllegalArgumentException)
        assertTrue(error?.message.orEmpty(), error?.message.orEmpty().contains(messagePart))
    }

    private fun fourColorBitmap(): Bitmap = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888).apply {
        val colors = intArrayOf(
            0xffff0000.toInt(),
            0xff00ff00.toInt(),
            0xff0000ff.toInt(),
            0x80ffffff.toInt(),
        )
        setPixels(IntArray(width * height) { colors[it % colors.size] }, 0, width, 0, 0, width, height)
    }

    private fun gradientBitmap(): Bitmap = Bitmap.createBitmap(32, 16, Bitmap.Config.ARGB_8888).apply {
        val colors = IntArray(width * height) { index ->
            val x = index % width
            val y = index / width
            val red = x * 255 / (width - 1)
            val green = y * 255 / (height - 1)
            val blue = (x + y) * 255 / (width + height - 2)
            (0xff shl 24) or (red shl 16) or (green shl 8) or blue
        }
        setPixels(colors, 0, width, 0, 0, width, height)
    }

    private fun ByteArray.paletteSize(): Int {
        var offset = PNG_SIGNATURE_SIZE
        while (offset <= size - PNG_CHUNK_OVERHEAD) {
            val length = readPngInt(offset)
            require(length >= 0 && length <= size - offset - PNG_CHUNK_OVERHEAD) {
                "PNG chunk at $offset is truncated"
            }
            val type = String(this, offset + 4, 4, StandardCharsets.US_ASCII)
            if (type == "PLTE") {
                require(length % 3 == 0) { "PNG palette length is not divisible by three" }
                return length / 3
            }
            offset += length + PNG_CHUNK_OVERHEAD
        }
        throw AssertionError("PNG contains no PLTE chunk")
    }

    private fun ByteArray.readPngInt(offset: Int): Int =
        ((this[offset].toInt() and 0xff) shl 24) or
            ((this[offset + 1].toInt() and 0xff) shl 16) or
            ((this[offset + 2].toInt() and 0xff) shl 8) or
            (this[offset + 3].toInt() and 0xff)

    private inline fun <T> withBitmap(bitmap: Bitmap, block: (Bitmap) -> T): T =
        try {
            block(bitmap)
        } finally {
            bitmap.recycle()
        }

    private data class Options(
        val maxColors: Int = 256,
        val speed: Int = 8,
        val minQuality: Int = 0,
        val maxQuality: Int = 100,
        val ditheringLevel: Float = 0.0F,
        val posterizeBits: Int = 0,
    )

    private companion object {
        const val PNG_SIGNATURE_SIZE = 8
        const val PNG_CHUNK_OVERHEAD = 12
    }
}
