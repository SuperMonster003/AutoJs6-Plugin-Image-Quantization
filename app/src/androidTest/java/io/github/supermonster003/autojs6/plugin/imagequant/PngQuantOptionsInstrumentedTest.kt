package io.github.supermonster003.autojs6.plugin.imagequant

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorSpace
import android.graphics.Paint
import android.os.Build
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.autojs.autojs.runtime.api.PngQuantBridge
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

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
    fun commonBitmapConfigsAndWideGamutAreNormalizedToSrgb() {
        val sources = mutableListOf<Bitmap>()
        try {
            sources += Bitmap.createBitmap(4, 4, Bitmap.Config.RGB_565).apply {
                setPixels(testColors(), 0, width, 0, 0, width, height)
            }
            sources += Bitmap.createBitmap(4, 4, Bitmap.Config.ALPHA_8).apply {
                setPixels(alphaOnlyColors(), 0, width, 0, 0, width, height)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                sources += displayP3Bitmap()
            }

            sources.forEach { source ->
                val expected = source.srgbPixels()
                val encoded = quantizeWithColorOptions(source, Options(), preserveAlpha = true).bytes
                val decoded = BitmapFactory.decodeByteArray(encoded, 0, encoded.size)
                assertNotNull("Unable to decode output for ${source.config}", decoded)
                withBitmap(decoded) {
                    assertEquals(source.width, it.width)
                    assertEquals(source.height, it.height)
                    assertPixelsVisuallyClose(expected, it.srgbPixels(), tolerance = 8)
                }
                assertTrue("Expected explicit sRGB metadata", encoded.hasChunk("sRGB"))
            }
        } finally {
            sources.forEach(Bitmap::recycle)
        }
    }

    @Test
    fun hardwareBitmapIsReadWithoutCallerPreprocessing() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        withBitmap(fourColorBitmap()) { source ->
            val expected = source.srgbPixels()
            withBitmap(requireNotNull(source.copy(Bitmap.Config.HARDWARE, false))) { hardware ->
                val encoded = quantizeWithColorOptions(hardware, Options(), preserveAlpha = true).bytes
                val decoded = BitmapFactory.decodeByteArray(encoded, 0, encoded.size)
                assertNotNull(decoded)
                withBitmap(decoded) {
                    assertPixelsVisuallyClose(expected, it.srgbPixels(), tolerance = 8)
                }
            }
        }
    }

    @Test
    fun alphaPolicyControlsTrnsWhilePreservedAlphaDecodesCorrectly() =
        withBitmap(transparentBitmap()) { bitmap ->
            val preserved = quantizeWithColorOptions(bitmap, Options(), preserveAlpha = true).bytes
            assertTrue("Expected a tRNS chunk", preserved.hasChunk("tRNS"))
            assertTrue("Expected an sRGB chunk", preserved.hasChunk("sRGB"))
            val preservedDecoded = BitmapFactory.decodeByteArray(preserved, 0, preserved.size)
            assertNotNull(preservedDecoded)
            withBitmap(preservedDecoded) { decoded ->
                assertPixelsVisuallyClose(bitmap.srgbPixels(), decoded.srgbPixels(), tolerance = 8)
            }

            val opaque = quantizeWithColorOptions(bitmap, Options(), preserveAlpha = false).bytes
            assertFalse("Opaque output must not contain tRNS", opaque.hasChunk("tRNS"))
            val opaqueDecoded = BitmapFactory.decodeByteArray(opaque, 0, opaque.size)
            assertNotNull(opaqueDecoded)
            withBitmap(opaqueDecoded) { decoded ->
                assertTrue(decoded.srgbPixels().all { Color.alpha(it) == 255 })
            }
        }

    @Test
    fun fileDescriptorOutputStreamsPngAndLeavesDescriptorOpen() =
        withBitmap(gradientBitmap()) { bitmap ->
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val outputFile = File.createTempFile("pngquant-m3-", ".png", context.cacheDir)
            try {
                val result = FileOutputStream(outputFile).use { output ->
                    PngQuantBridge.nativeQuantizeToFileDescriptor(
                        bitmap,
                        output.fd,
                        64,
                        8,
                        0,
                        100,
                        0.0F,
                        0,
                        true,
                    ).also {
                        assertTrue("Native code must not close the caller descriptor", output.fd.valid())
                    }
                }

                assertEquals(outputFile.length(), result.size)
                assertTrue(result.size > PNG_SIGNATURE_SIZE)
                assertTrue(result.quality in 0..100)
                assertTrue(result.quantizationError >= 0.0 && result.quantizationError.isFinite())
                val decoded = BitmapFactory.decodeFile(outputFile.absolutePath)
                assertNotNull(decoded)
                withBitmap(decoded) {
                    assertEquals(bitmap.width, it.width)
                    assertEquals(bitmap.height, it.height)
                }
            } finally {
                outputFile.delete()
            }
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

    @Test
    fun v4RejectsPixelAndMemoryBudgetsBeforeLargeAllocation() =
        withBitmap(gradientBitmap()) { bitmap ->
            val pixelError = runCatching {
                quantizeWithResourceControls(bitmap, maxPixels = bitmap.width * bitmap.height - 1L)
            }.exceptionOrNull()
            assertTrue(pixelError.toString(), pixelError is PngQuantBridge.ResourceLimitException)
            pixelError as PngQuantBridge.ResourceLimitException
            assertEquals("PIXEL_LIMIT", pixelError.reason)
            assertEquals((bitmap.width * bitmap.height).toLong(), pixelError.actualPixels)
            assertEquals((bitmap.width * bitmap.height - 1).toLong(), pixelError.maxPixels)

            val memoryError = runCatching {
                quantizeWithResourceControls(bitmap, maxMemoryBytes = 64L * 1024L)
            }.exceptionOrNull()
            assertTrue(memoryError.toString(), memoryError is PngQuantBridge.ResourceLimitException)
            memoryError as PngQuantBridge.ResourceLimitException
            assertEquals("MEMORY_LIMIT", memoryError.reason)
            assertTrue(memoryError.requiredMemoryBytes > memoryError.maxMemoryBytes)
        }

    @Test
    fun v4CancellationInterruptsInFlightQuantizationWithinBound() =
        withBitmap(largeNoiseBitmap()) { bitmap ->
            val token = PngQuantBridge.CancellationToken()
            val started = CountDownLatch(1)
            val error = AtomicReference<Throwable?>()
            val worker = Thread {
                started.countDown()
                try {
                    quantizeWithResourceControls(
                        bitmap,
                        speed = 1,
                        maxPixels = 16_000_000L,
                        maxMemoryBytes = 512L * 1024L * 1024L,
                        cancellationToken = token,
                    )
                    error.set(AssertionError("Quantization completed before cancellation"))
                } catch (caught: Throwable) {
                    error.set(caught)
                }
            }
            worker.start()
            assertTrue(started.await(1, TimeUnit.SECONDS))
            SystemClock.sleep(100L)
            val cancelStarted = SystemClock.elapsedRealtime()
            token.cancel()
            worker.join(5_000L)

            assertFalse("Cancellation exceeded 5 seconds", worker.isAlive)
            assertTrue(
                "Expected QuantizationCancelledException but was ${error.get()}",
                error.get() is PngQuantBridge.QuantizationCancelledException,
            )
            assertTrue(SystemClock.elapsedRealtime() - cancelStarted < 5_000L)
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

    private fun quantizeWithColorOptions(
        bitmap: Bitmap,
        options: Options,
        preserveAlpha: Boolean,
    ): PngQuantBridge.Result = PngQuantBridge.nativeQuantizeWithColorOptions(
        bitmap,
        options.maxColors,
        options.speed,
        options.minQuality,
        options.maxQuality,
        options.ditheringLevel,
        options.posterizeBits,
        preserveAlpha,
    )

    private fun quantizeWithResourceControls(
        bitmap: Bitmap,
        maxColors: Int = 256,
        speed: Int = 8,
        minQuality: Int = 0,
        maxQuality: Int = 100,
        ditheringLevel: Float = 0.0F,
        posterizeBits: Int = 0,
        preserveAlpha: Boolean = true,
        maxPixels: Long = 16_000_000L,
        maxMemoryBytes: Long = 256L * 1024L * 1024L,
        cancellationToken: PngQuantBridge.CancellationToken = PngQuantBridge.CancellationToken(),
    ): PngQuantBridge.Result = PngQuantBridge.nativeQuantizeWithResourceControls(
        bitmap,
        maxColors,
        speed,
        minQuality,
        maxQuality,
        ditheringLevel,
        posterizeBits,
        preserveAlpha,
        maxPixels,
        maxMemoryBytes,
        cancellationToken,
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

    private fun largeNoiseBitmap(): Bitmap =
        Bitmap.createBitmap(2048, 2048, Bitmap.Config.ARGB_8888).apply {
            var state = 0x12345678
            val row = IntArray(width)
            for (y in 0 until height) {
                for (x in row.indices) {
                    state = state * 1664525 + 1013904223
                    row[x] = 0xff000000.toInt() or (state and 0x00ffffff)
                }
                setPixels(row, 0, width, 0, y, width, 1)
            }
        }

    private fun transparentBitmap(): Bitmap = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888).apply {
        setPremultiplied(true)
        setPixels(alphaOnlyColors(), 0, width, 0, 0, width, height)
    }

    private fun testColors(): IntArray {
        val colors = intArrayOf(
            0xffff0000.toInt(),
            0xff00ff00.toInt(),
            0xff0000ff.toInt(),
            0xffffffff.toInt(),
        )
        return IntArray(16) { colors[it % colors.size] }
    }

    private fun alphaOnlyColors(): IntArray {
        val colors = intArrayOf(
            0x00ff0000,
            0x4000ff00,
            0x800000ff.toInt(),
            0xffffffff.toInt(),
        )
        return IntArray(16) { colors[it % colors.size] }
    }

    private fun displayP3Bitmap(): Bitmap {
        val colorSpace = ColorSpace.get(ColorSpace.Named.DISPLAY_P3)
        return Bitmap.createBitmap(4, 4, Bitmap.Config.RGBA_F16, true, colorSpace).apply {
            assertTrue(requireNotNull(this.colorSpace).isWideGamut)
            val canvas = Canvas(this)
            val paint = Paint()
            val colors = intArrayOf(
                Color.RED,
                Color.GREEN,
                Color.BLUE,
                Color.rgb(255, 128, 0),
            )
            colors.forEachIndexed { index, color ->
                paint.color = color
                val left = (index % 2) * 2.0F
                val top = (index / 2) * 2.0F
                canvas.drawRect(left, top, left + 2.0F, top + 2.0F, paint)
            }
        }
    }

    private fun Bitmap.srgbPixels(): IntArray = IntArray(width * height).also {
        getPixels(it, 0, width, 0, 0, width, height)
    }

    private fun assertPixelsVisuallyClose(expected: IntArray, actual: IntArray, tolerance: Int) {
        assertEquals(expected.size, actual.size)
        expected.indices.forEach { index ->
            val expectedColor = expected[index]
            val actualColor = actual[index]
            val expectedAlpha = Color.alpha(expectedColor)
            assertChannelClose("alpha[$index]", expectedAlpha, Color.alpha(actualColor), tolerance)
            if (expectedAlpha > 0) {
                assertChannelClose("red[$index]", Color.red(expectedColor), Color.red(actualColor), tolerance)
                assertChannelClose("green[$index]", Color.green(expectedColor), Color.green(actualColor), tolerance)
                assertChannelClose("blue[$index]", Color.blue(expectedColor), Color.blue(actualColor), tolerance)
            }
        }
    }

    private fun assertChannelClose(label: String, expected: Int, actual: Int, tolerance: Int) {
        assertTrue("$label expected=$expected actual=$actual tolerance=$tolerance", kotlin.math.abs(expected - actual) <= tolerance)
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

    private fun ByteArray.hasChunk(expectedType: String): Boolean {
        var offset = PNG_SIGNATURE_SIZE
        while (offset <= size - PNG_CHUNK_OVERHEAD) {
            val length = readPngInt(offset)
            require(length >= 0 && length <= size - offset - PNG_CHUNK_OVERHEAD) {
                "PNG chunk at $offset is truncated"
            }
            val type = String(this, offset + 4, 4, StandardCharsets.US_ASCII)
            if (type == expectedType) return true
            offset += length + PNG_CHUNK_OVERHEAD
        }
        return false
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
