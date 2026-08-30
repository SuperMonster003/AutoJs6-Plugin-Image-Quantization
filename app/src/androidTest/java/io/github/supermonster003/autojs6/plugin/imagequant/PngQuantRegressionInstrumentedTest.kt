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
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Random
import java.util.zip.InflaterInputStream

@RunWith(AndroidJUnit4::class)
class PngQuantRegressionInstrumentedTest {

    @Test
    fun probeAndQuantizeCloseTheNativeBridgeOnRequestedAbi() = withBitmap(goldenBitmap()) { bitmap ->
        val actualAbi = PngQuantBridge.nativeRuntimeAbi()
        val expectedAbi = InstrumentationRegistry.getArguments().getString(EXPECTED_ABI_ARGUMENT)

        assertTrue("Unexpected compiled ABI: $actualAbi", actualAbi in SUPPORTED_ABIS)
        if (expectedAbi != null) assertEquals(expectedAbi, actualAbi)
        assertEquals(EXPECTED_PROBE, PngQuantBridge.nativeProbe())

        val encoded = PngQuantBridge.nativeQuantizeWithOptions(
            bitmap,
            12,
            4,
            0,
            100,
            0.55F,
            0,
        )
        assertArrayEquals(PNG_SIGNATURE, encoded.copyOf(PNG_SIGNATURE.size))
    }

    @Test
    fun fixedInputKeepsPaletteAndIndexedPixelGoldens() = withBitmap(goldenBitmap()) { bitmap ->
        val encoded = PngQuantBridge.nativeQuantizeWithColorOptions(
            bitmap,
            12,
            4,
            0,
            100,
            0.55F,
            0,
            true,
        ).bytes
        val actual = GoldenFingerprint(
            paletteSha256 = encoded.canonicalPaletteRgba().sha256Hex(),
            indexedPixelsSha256 = encoded.indexedPixels(bitmap.width, bitmap.height).sha256Hex(),
        )
        val abi = PngQuantBridge.nativeRuntimeAbi()
        val expected = requireNotNull(EXPECTED_GOLDENS[abi]) { "No golden registered for ABI $abi" }

        assertEquals("ABI=$abi; actual=$actual", expected, actual)
    }

    @Test
    fun malformedLayoutsAndBitmapBoundariesUseTypedExceptions() {
        val validFormats = listOf(
            ANDROID_BITMAP_FORMAT_RGBA_8888 to 4L,
            ANDROID_BITMAP_FORMAT_RGB_565 to 2L,
            ANDROID_BITMAP_FORMAT_RGBA_4444 to 2L,
            ANDROID_BITMAP_FORMAT_A_8 to 1L,
            ANDROID_BITMAP_FORMAT_RGBA_F16 to 8L,
            ANDROID_BITMAP_FORMAT_RGBA_1010102 to 4L,
        )
        validFormats.forEach { (format, bytesPerPixel) ->
            PngQuantBridge.nativeValidateBitmapLayoutForDiagnostics(
                17,
                11,
                17 * bytesPerPixel + 16,
                format,
            )
        }

        val fixedInvalidCases = listOf(
            Layout(0, 1, 4, ANDROID_BITMAP_FORMAT_RGBA_8888),
            Layout(1, 0, 4, ANDROID_BITMAP_FORMAT_RGBA_8888),
            Layout(Int.MAX_VALUE.toLong() + 1, 1, Long.MAX_VALUE, ANDROID_BITMAP_FORMAT_RGBA_8888),
            Layout(50_000, 50_000, 200_000, ANDROID_BITMAP_FORMAT_RGBA_8888),
            Layout(2, 2, 7, ANDROID_BITMAP_FORMAT_RGBA_8888),
            Layout(2, 2, 4, ANDROID_BITMAP_FORMAT_NONE),
            Layout(-1, 1, 4, ANDROID_BITMAP_FORMAT_RGBA_8888),
        )
        fixedInvalidCases.forEach { layout -> assertInvalidLayout(layout) }

        val random = Random(FUZZ_SEED)
        repeat(FUZZ_CASES) { index ->
            val width = random.nextInt(4096).toLong() + 1
            val height = random.nextInt(4096).toLong() + 1
            val (format, bytesPerPixel) = validFormats[random.nextInt(validFormats.size)]
            val malformed = when (index % 4) {
                0 -> Layout(0, height, width * bytesPerPixel, format)
                1 -> Layout(width, 0, width * bytesPerPixel, format)
                2 -> Layout(width, height, width * bytesPerPixel - 1, format)
                else -> Layout(width, height, width * bytesPerPixel, 100 + random.nextInt(10_000))
            }
            assertInvalidLayout(malformed)
        }

        assertTypedIllegalArgument("null") {
            PngQuantBridge.nativeQuantize(null, 80)
        }
        val recycled = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        recycled.recycle()
        assertTypedIllegalArgument("recycled") {
            PngQuantBridge.nativeQuantize(recycled, 80)
        }
    }

    private fun assertInvalidLayout(layout: Layout) {
        assertTypedIllegalArgument("Bitmap") {
            PngQuantBridge.nativeValidateBitmapLayoutForDiagnostics(
                layout.width,
                layout.height,
                layout.stride,
                layout.format,
            )
        }
    }

    private fun assertTypedIllegalArgument(messagePart: String, block: () -> Unit) {
        val error = runCatching(block).exceptionOrNull()
        assertTrue("Expected IllegalArgumentException but was $error", error is IllegalArgumentException)
        assertTrue(
            "Expected message containing '$messagePart' but was '${error?.message}'",
            error?.message.orEmpty().contains(messagePart, ignoreCase = true),
        )
    }

    private fun goldenBitmap(): Bitmap = Bitmap.createBitmap(
        GOLDEN_WIDTH,
        GOLDEN_HEIGHT,
        Bitmap.Config.ARGB_8888,
    ).apply {
        val pixels = IntArray(width * height) { index ->
            val x = index % width
            val y = index / width
            val alpha = if ((x + y) % 7 == 0) 64 + (x * 11 + y * 13) % 160 else 255
            val red = (x * 37 + y * 17 + x * y) and 0xff
            val green = (x * 11 + y * 43 + x * x) and 0xff
            val blue = (x * 29 + y * 7 + y * y) and 0xff
            (alpha shl 24) or (red shl 16) or (green shl 8) or blue
        }
        setPixels(pixels, 0, width, 0, 0, width, height)
    }

    private fun ByteArray.canonicalPaletteRgba(): ByteArray {
        val palette = chunks("PLTE").single()
        require(palette.size % 3 == 0) { "PLTE length must be divisible by three" }
        val transparency = chunks("tRNS").singleOrNull() ?: byteArrayOf()
        require(transparency.size <= palette.size / 3) { "tRNS is longer than PLTE" }
        return ByteArray(palette.size / 3 * 4).also { canonical ->
            for (index in 0 until palette.size / 3) {
                canonical[index * 4] = palette[index * 3]
                canonical[index * 4 + 1] = palette[index * 3 + 1]
                canonical[index * 4 + 2] = palette[index * 3 + 2]
                canonical[index * 4 + 3] = transparency.getOrElse(index) { 0xff.toByte() }
            }
        }
    }

    private fun ByteArray.indexedPixels(width: Int, height: Int): ByteArray {
        val compressed = ByteArrayOutputStream()
        chunks("IDAT").forEach(compressed::write)
        val inflated = InflaterInputStream(ByteArrayInputStream(compressed.toByteArray())).use {
            it.readBytes()
        }
        require(inflated.size == height * (width + 1)) {
            "Unexpected indexed payload size: ${inflated.size}"
        }
        return ByteArray(width * height).also { pixels ->
            for (row in 0 until height) {
                val sourceOffset = row * (width + 1)
                require(inflated[sourceOffset] == 0.toByte()) {
                    "Golden PNG row $row uses a non-deterministic filter"
                }
                inflated.copyInto(pixels, row * width, sourceOffset + 1, sourceOffset + width + 1)
            }
        }
    }

    private fun ByteArray.chunks(expectedType: String): List<ByteArray> {
        require(size >= PNG_SIGNATURE.size && copyOf(PNG_SIGNATURE.size).contentEquals(PNG_SIGNATURE)) {
            "Not a PNG stream"
        }
        val chunks = mutableListOf<ByteArray>()
        var offset = PNG_SIGNATURE.size
        while (offset <= size - PNG_CHUNK_OVERHEAD) {
            val length = readPngInt(offset)
            require(length >= 0 && length <= size - offset - PNG_CHUNK_OVERHEAD) {
                "PNG chunk at $offset is truncated"
            }
            val type = String(this, offset + 4, 4, StandardCharsets.US_ASCII)
            if (type == expectedType) chunks += copyOfRange(offset + 8, offset + 8 + length)
            offset += length + PNG_CHUNK_OVERHEAD
        }
        return chunks
    }

    private fun ByteArray.readPngInt(offset: Int): Int =
        ((this[offset].toInt() and 0xff) shl 24) or
            ((this[offset + 1].toInt() and 0xff) shl 16) or
            ((this[offset + 2].toInt() and 0xff) shl 8) or
            (this[offset + 3].toInt() and 0xff)

    private fun ByteArray.sha256Hex(): String = MessageDigest.getInstance("SHA-256")
        .digest(this)
        .joinToString("") { "%02x".format(it.toInt() and 0xff) }

    private inline fun <T> withBitmap(bitmap: Bitmap, block: (Bitmap) -> T): T =
        try {
            block(bitmap)
        } finally {
            bitmap.recycle()
        }

    private data class GoldenFingerprint(
        val paletteSha256: String,
        val indexedPixelsSha256: String,
    )

    private data class Layout(
        val width: Long,
        val height: Long,
        val stride: Long,
        val format: Int,
    )

    private companion object {
        const val EXPECTED_ABI_ARGUMENT = "pngquantExpectedAbi"
        const val EXPECTED_PROBE =
            "libimagequant=2.17.0;libpng=1.6.49;nativeAbi=1;stl=c++_static"
        const val GOLDEN_WIDTH = 24
        const val GOLDEN_HEIGHT = 16
        const val FUZZ_CASES = 512
        const val FUZZ_SEED = 0x514E545AL
        const val PNG_CHUNK_OVERHEAD = 12
        const val ANDROID_BITMAP_FORMAT_NONE = 0
        const val ANDROID_BITMAP_FORMAT_RGBA_8888 = 1
        const val ANDROID_BITMAP_FORMAT_RGB_565 = 4
        const val ANDROID_BITMAP_FORMAT_RGBA_4444 = 7
        const val ANDROID_BITMAP_FORMAT_A_8 = 8
        const val ANDROID_BITMAP_FORMAT_RGBA_F16 = 9
        const val ANDROID_BITMAP_FORMAT_RGBA_1010102 = 10

        val PNG_SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a)
        val SUPPORTED_ABIS = setOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
        val EXPECTED_GOLDENS = SUPPORTED_ABIS.associateWith {
            GoldenFingerprint(
                paletteSha256 = "97902ba95b62ab083d2887bae7936f323084937bfd79f5e42401ccf13cfaeb64",
                indexedPixelsSha256 = "9dd86eef5de991b5e0bcc83d5f640a7559a948787857ff04bd3b8766c766232b",
            )
        }
    }
}
