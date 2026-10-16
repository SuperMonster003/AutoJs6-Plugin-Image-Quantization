package io.github.supermonster003.autojs6.plugin.imagequant.tool

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.IBinder
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.autojs.plugin.tool.api.IPluginToolCallback
import org.autojs.plugin.tool.api.IPluginToolProvider
import org.autojs.plugin.tool.api.PluginToolAcceptKeys
import org.autojs.plugin.tool.api.PluginToolCancelKeys
import org.autojs.plugin.tool.api.PluginToolCapabilityKeys
import org.autojs.plugin.tool.api.PluginToolCatalogKeys
import org.autojs.plugin.tool.api.PluginToolContract
import org.autojs.plugin.tool.api.PluginToolErrorCodes
import org.autojs.plugin.tool.api.PluginToolErrorKeys
import org.autojs.plugin.tool.api.PluginToolInvokeKeys
import org.autojs.plugin.tool.api.PluginToolResultKeys
import org.autojs.plugin.tool.api.PluginToolValues
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import java.util.zip.CRC32
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream
import kotlin.random.Random

/**
 * The plugin tool provider (MCP Server roadmap P12) over its own process boundary: discovery, capability, catalog, a
 * quantization whose PNG output comes back as a descriptor, a call that wants no output, the pngquant quality floor, the
 * pixel limit checked before decoding, cancellation and the refusals.
 */
@RunWith(AndroidJUnit4::class)
class ImageQuantToolServiceTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var directory: File

    @Before
    fun setUp() {
        directory = File(context.cacheDir, "imagequant-tool-test-${UUID.randomUUID()}").apply { mkdirs() }
    }

    @After
    fun tearDown() {
        directory.deleteRecursively()
    }

    @Test
    fun discoveryCapabilityCatalogAndThePngOutput() {
        val image = png("gradient.png", gradient(256, 192))
        withProvider { provider ->
            assertEquals(1, provider.info.capabilities?.getInt(PluginToolCapabilityKeys.CONTRACT_VERSION))
            val catalog = JSONObject(provider.getCatalog(Bundle()).getString(PluginToolCatalogKeys.CATALOG_JSON)!!)
            assertEquals("imagequant", catalog.getString("shortName"))
            assertEquals("quantize", catalog.getJSONArray("tools").getJSONObject(0).getString("name"))

            val answer = call(provider, image, JSONObject().put("maxColors", 16), outputs = listOf("png"))
            val result = answer.result()
            assertEquals(256, result.getInt("width"))
            assertEquals(192, result.getInt("height"))
            assertTrue(result.getInt("quality") in 1..100)
            assertEquals(1, answer.outputs.size)
            assertEquals("png", JSONArray(answer.bundle!!.getString(PluginToolResultKeys.OUTPUTS_JSON)).getJSONObject(0).getString("name"))
            val bytes = answer.outputs.single()
            assertEquals(result.getLong("bytes"), bytes.size.toLong())
            assertEquals(0x89.toByte(), bytes[0])
            assertEquals("PNG", String(bytes, 1, 3, Charsets.US_ASCII))
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            assertEquals(256, decoded.width)
            assertTrue("a palette of at most 16 colors", paletteSize(bytes) in 1..16)
            assertTrue(answer.bundle!!.getString(PluginToolResultKeys.TEXT)!!.contains("256x192 quantized to a PNG of ${bytes.size} bytes"))
        }
    }

    @Test
    fun aCallWithoutTheOutputStillReportsTheSize() {
        val image = png("gradient.png", gradient(64, 64))
        withProvider { provider ->
            // quality would set minQuality too (images.quantize semantics); maxQuality alone keeps the floor at 0.
            val answer = call(provider, image, JSONObject().put("maxQuality", 90), outputs = emptyList())
            assertTrue(answer.result().getLong("bytes") > 0)
            assertTrue(answer.outputs.isEmpty())
        }
    }

    @Test
    fun theQualityFloorAndThePixelLimitFailTheCall() {
        val image = png("noise.png", noise(128, 128))
        withProvider { provider ->
            val tooLow = call(provider, image, JSONObject().put("minQuality", 100).put("maxQuality", 100).put("maxColors", 2), outputs = listOf("png"))
            assertEquals(PluginToolErrorCodes.FAILED, tooLow.error!!.getString(PluginToolErrorKeys.CODE))
            assertTrue(tooLow.error!!.getString(PluginToolErrorKeys.MESSAGE)!!.startsWith("QUALITY_TOO_LOW"))

            // A tiny 1-bit PNG of 20 megapixels: the limit is checked from the bounds, before any pixel is decoded.
            val huge = File(directory, "huge.png").apply { writeBytes(blankPng(5000, 4000)) }
            val limit = call(provider, huge, JSONObject(), outputs = listOf("png"))
            assertEquals(PluginToolErrorCodes.LIMIT_EXCEEDED, limit.error!!.getString(PluginToolErrorKeys.CODE))
            assertTrue(limit.error!!.getString(PluginToolErrorKeys.MESSAGE)!!.startsWith("PIXEL_LIMIT: the image has 20000000 pixels"))

            val text = File(directory, "notes.txt").apply { writeText("not an image") }
            assertEquals(PluginToolErrorCodes.INPUT_UNREADABLE, call(provider, text, JSONObject(), outputs = emptyList()).error!!.getString(PluginToolErrorKeys.CODE))
        }
    }

    @Test
    fun aCancelStopsTheQuantization() {
        // Noise does not compress, so 1200x1200 stays below the 8 MiB of an image input.
        val image = png("large-noise.png", noise(1200, 1200))
        withProvider { provider ->
            val done = CountDownLatch(1)
            val failure = AtomicReference<Bundle?>()
            val invocationId = UUID.randomUUID().toString()
            val callback = object : IPluginToolCallback.Stub() {
                override fun onProgress(progress: Bundle?) = Unit
                override fun onResult(bundle: Bundle?, outputs: Array<out ParcelFileDescriptor>?) {
                    outputs?.forEach { it.close() }
                    done.countDown()
                }

                override fun onError(error: Bundle?) {
                    failure.set(error)
                    done.countDown()
                }
            }
            val accepted = invoke(provider, image, JSONObject().put("speed", 1), listOf("png"), callback, invocationId = invocationId)
            assertTrue(accepted.getBoolean(PluginToolAcceptKeys.ACCEPTED))
            provider.cancel(Bundle().apply {
                putString(PluginToolCancelKeys.INVOCATION_ID, invocationId)
                putString(PluginToolCancelKeys.REASON, PluginToolValues.CANCEL_REASON_CALLER)
            })
            assertTrue("the cancelled call did not answer", done.await(60, TimeUnit.SECONDS))
            assertEquals(PluginToolErrorCodes.CANCELLED, failure.get()?.getString(PluginToolErrorKeys.CODE))
        }
    }

    @Test
    fun badRequestsAreRefused() {
        val image = png("gradient.png", gradient(32, 32))
        withProvider { provider ->
            val crossed = invoke(provider, image, JSONObject().put("minQuality", 90).put("maxQuality", 50), emptyList(), noopCallback())
            assertFalse(crossed.getBoolean(PluginToolAcceptKeys.ACCEPTED))
            assertEquals(PluginToolErrorCodes.INVALID_ARGUMENTS, crossed.getString(PluginToolAcceptKeys.ERROR_CODE))
            assertTrue(crossed.getString(PluginToolAcceptKeys.ERROR_MESSAGE)!!.contains("minQuality 90 is above maxQuality 50"))
            val unknown = invoke(provider, image, JSONObject(), emptyList(), noopCallback(), tool = "posterize")
            assertEquals(PluginToolErrorCodes.UNKNOWN_TOOL, unknown.getString(PluginToolAcceptKeys.ERROR_CODE))
        }
    }

    private class Answer(val bundle: Bundle?, val error: Bundle?, val outputs: List<ByteArray>) {
        fun result(): JSONObject {
            error?.let { throw AssertionError("the call failed: ${it.getString(PluginToolErrorKeys.CODE)} ${it.getString(PluginToolErrorKeys.MESSAGE)}") }
            return JSONObject(bundle!!.getString(PluginToolResultKeys.RESULT_JSON)!!)
        }
    }

    private fun call(provider: IPluginToolProvider, image: File, arguments: JSONObject, outputs: List<String>): Answer {
        val done = CountDownLatch(1)
        val result = AtomicReference<Answer?>()
        val callback = object : IPluginToolCallback.Stub() {
            override fun onProgress(progress: Bundle?) = Unit
            override fun onResult(bundle: Bundle?, descriptors: Array<out ParcelFileDescriptor>?) {
                val bytes = descriptors.orEmpty().map { descriptor -> descriptor.use { FileInputStream(it.fileDescriptor).readBytes() } }
                result.set(Answer(bundle, null, bytes))
                done.countDown()
            }

            override fun onError(error: Bundle?) {
                result.set(Answer(null, error, emptyList()))
                done.countDown()
            }
        }
        val accepted = invoke(provider, image, arguments, outputs, callback)
        assertTrue(accepted.getString(PluginToolAcceptKeys.ERROR_MESSAGE), accepted.getBoolean(PluginToolAcceptKeys.ACCEPTED))
        assertTrue("the quantization did not answer", done.await(60, TimeUnit.SECONDS))
        return result.get()!!
    }

    private fun invoke(
        provider: IPluginToolProvider,
        image: File,
        arguments: JSONObject,
        outputs: List<String>,
        callback: IPluginToolCallback,
        tool: String = "quantize",
        invocationId: String = UUID.randomUUID().toString(),
    ): Bundle {
        val inputs = JSONArray().put(JSONObject().put("name", "image").put("source", PluginToolValues.INPUT_SOURCE_FILE).put("displayName", image.name))
        val descriptor = ParcelFileDescriptor.open(image, ParcelFileDescriptor.MODE_READ_ONLY)
        val request = Bundle().apply {
            putInt(PluginToolInvokeKeys.CONTRACT_VERSION, PluginToolContract.CONTRACT_VERSION)
            putString(PluginToolInvokeKeys.INVOCATION_ID, invocationId)
            putString(PluginToolInvokeKeys.TOOL, tool)
            putString(PluginToolInvokeKeys.ARGUMENTS_JSON, arguments.toString())
            putString(PluginToolInvokeKeys.INPUTS_JSON, inputs.toString())
            putString(PluginToolInvokeKeys.OUTPUTS_JSON, JSONArray(outputs).toString())
            putLong(PluginToolInvokeKeys.TIMEOUT_MS, 60_000L)
            putString(PluginToolInvokeKeys.CONSUMER, PluginToolValues.CONSUMER_SCRIPT)
        }
        try {
            return provider.invoke(request, arrayOf(descriptor), callback)
        } finally {
            runCatching { descriptor.close() }
        }
    }

    private fun noopCallback() = object : IPluginToolCallback.Stub() {
        override fun onProgress(progress: Bundle?) = Unit
        override fun onResult(bundle: Bundle?, outputs: Array<out ParcelFileDescriptor>?) = Unit
        override fun onError(error: Bundle?) = Unit
    }

    private fun png(name: String, bitmap: Bitmap): File = File(directory, name).also { file ->
        file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        bitmap.recycle()
    }

    private fun gradient(width: Int, height: Int): Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        val pixels = IntArray(width * height) { index ->
            val x = index % width
            val y = index / width
            (0xff shl 24) or ((x * 255 / width) shl 16) or ((y * 255 / height) shl 8) or ((x + y) * 255 / (width + height))
        }
        setPixels(pixels, 0, width, 0, 0, width, height)
    }

    private fun noise(width: Int, height: Int): Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        val random = Random(20261016)
        val pixels = IntArray(width * height) { (0xff shl 24) or random.nextInt(0x1000000) }
        setPixels(pixels, 0, width, 0, 0, width, height)
    }

    /** A valid all-black 1-bit grayscale PNG; its rows of zeros deflate to a few KiB at any size. */
    private fun blankPng(width: Int, height: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val data = DataOutputStream(out)
        fun chunk(type: String, body: ByteArray) {
            val typed = type.toByteArray(Charsets.US_ASCII) + body
            data.writeInt(body.size)
            data.write(typed)
            data.writeInt(CRC32().apply { update(typed) }.value.toInt())
        }
        data.write(byteArrayOf(0x89.toByte(), 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a))
        chunk("IHDR", ByteArrayOutputStream().also { DataOutputStream(it).apply { writeInt(width); writeInt(height); write(byteArrayOf(1, 0, 0, 0, 0)) } }.toByteArray())
        val rows = ByteArrayOutputStream()
        DeflaterOutputStream(rows, Deflater(Deflater.BEST_COMPRESSION)).use { deflate ->
            val row = ByteArray(1 + (width + 7) / 8)
            repeat(height) { deflate.write(row) }
        }
        chunk("IDAT", rows.toByteArray())
        chunk("IEND", ByteArray(0))
        return out.toByteArray()
    }

    /** The number of entries of the PLTE chunk. */
    private fun paletteSize(png: ByteArray): Int {
        var offset = 8
        while (offset + 8 <= png.size) {
            val length = ((png[offset].toInt() and 0xff) shl 24) or ((png[offset + 1].toInt() and 0xff) shl 16) or
                ((png[offset + 2].toInt() and 0xff) shl 8) or (png[offset + 3].toInt() and 0xff)
            val type = String(png, offset + 4, 4, Charsets.US_ASCII)
            if (type == "PLTE") return length / 3
            offset += 12 + length
        }
        return 0
    }

    private fun withProvider(block: (IPluginToolProvider) -> Unit) {
        val intent = Intent(PluginToolContract.SERVICE_ACTION).setPackage(context.packageName)
        @Suppress("DEPRECATION")
        val matches = context.packageManager.queryIntentServices(intent, 0)
        assertEquals("the tool provider discovery must resolve exactly one service", 1, matches.size)
        val service = matches.single().serviceInfo
        assertEquals("${context.packageName}.tool.ImageQuantToolService", service.name)
        assertEquals("org.autojs.permission.PLUGIN", service.permission)
        assertEquals("${context.packageName}:tool", service.processName)
        val latch = CountDownLatch(1)
        val binder = AtomicReference<IBinder?>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                binder.set(service)
                latch.countDown()
            }

            override fun onServiceDisconnected(name: ComponentName?) = Unit
        }
        assertTrue(context.bindService(Intent(intent).setComponent(ComponentName(service.packageName, service.name)), connection, Context.BIND_AUTO_CREATE))
        try {
            assertTrue("timed out binding the tool provider", latch.await(15, TimeUnit.SECONDS))
            val proxy = binder.get()
            assertNotNull(proxy)
            block(IPluginToolProvider.Stub.asInterface(proxy))
        } finally {
            context.unbindService(connection)
        }
    }
}
