package io.github.supermonster003.autojs6.plugin.imagequant.tool

import android.app.Service
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.os.RemoteException
import io.github.supermonster003.autojs6.plugin.imagequant.imageQuantPluginInfo
import org.autojs.autojs.runtime.api.PngQuantBridge
import org.autojs.plugin.common.api.PluginInfo
import org.autojs.plugin.tool.api.IPluginToolCallback
import org.autojs.plugin.tool.api.IPluginToolProvider
import org.autojs.plugin.tool.api.PluginToolAcceptKeys
import org.autojs.plugin.tool.api.PluginToolCancelKeys
import org.autojs.plugin.tool.api.PluginToolCatalogKeys
import org.autojs.plugin.tool.api.PluginToolContract
import org.autojs.plugin.tool.api.PluginToolErrorCodes
import org.autojs.plugin.tool.api.PluginToolErrorKeys
import org.autojs.plugin.tool.api.PluginToolInputJson
import org.autojs.plugin.tool.api.PluginToolInvokeKeys
import org.autojs.plugin.tool.api.PluginToolLimits
import org.autojs.plugin.tool.api.PluginToolResultKeys
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.util.Collections
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException

/**
 * Provider of the AutoJs6 plugin tool contract v1 (action `org.autojs.plugin.TOOL_PROVIDER`, MCP Server roadmap P12):
 * `imagequant_quantize` turns an image or the screen into a palette PNG with libimagequant in the plugin process (roadmap
 * D41 / D51), through the plugin's copy of [PngQuantBridge]. AutoJs6's own path, which loads the library into its process
 * for `images.save` and `images.quantize`, does not use this service. Calls run one at a time on a worker thread; a
 * cancel drops a queued call and stops a running quantization through its cancellation token.
 */
class ImageQuantToolService : Service() {

    private val worker: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "imagequant-tool").apply { isDaemon = true }
    }

    /** Invocation ids cancelled before or during their call; bounded because cancels may arrive after a call ended. */
    private val cancelled: MutableSet<String> = Collections.synchronizedSet(
        Collections.newSetFromMap(object : LinkedHashMap<String, Boolean>() {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Boolean>?) = size > MAX_REMEMBERED_CANCELS
        }),
    )

    /** The call that is quantizing now and its token, so that a cancel can stop it. */
    @Volatile
    private var running: Pair<String, PngQuantBridge.CancellationToken>? = null

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onDestroy() {
        worker.shutdown()
        super.onDestroy()
    }

    private val binder = object : IPluginToolProvider.Stub() {

        override fun getInfo(): PluginInfo = applicationContext.imageQuantPluginInfo()

        override fun getCatalog(request: Bundle?): Bundle = Bundle().apply {
            putInt(PluginToolCatalogKeys.CONTRACT_VERSION, PluginToolContract.CONTRACT_VERSION)
            putString(PluginToolCatalogKeys.CATALOG_JSON, ImageQuantToolCatalog.JSON)
        }

        override fun invoke(request: Bundle?, inputs: Array<out ParcelFileDescriptor>?, callback: IPluginToolCallback?): Bundle {
            val descriptors = inputs?.toList().orEmpty()
            fun refuse(code: String, message: String): Bundle {
                descriptors.forEach { runCatching { it.close() } }
                return Bundle().apply {
                    putBoolean(PluginToolAcceptKeys.ACCEPTED, false)
                    putString(PluginToolAcceptKeys.ERROR_CODE, code)
                    putString(PluginToolAcceptKeys.ERROR_MESSAGE, message)
                }
            }
            val invocationId = request?.getString(PluginToolInvokeKeys.INVOCATION_ID)
            if (request == null || callback == null || invocationId == null) return refuse(PluginToolErrorCodes.FAILED, "the request is incomplete")
            val version = request.getInt(PluginToolInvokeKeys.CONTRACT_VERSION)
            if (!PluginToolContract.supportsContractVersion(version)) {
                return refuse(PluginToolErrorCodes.UNSUPPORTED_CONTRACT_VERSION, "plugin tool contract version $version is not supported")
            }
            val tool = request.getString(PluginToolInvokeKeys.TOOL)
            if (tool != ImageQuantToolCatalog.TOOL_QUANTIZE) return refuse(PluginToolErrorCodes.UNKNOWN_TOOL, "no tool \"$tool\"")
            if (!nativeReady) return refuse(PluginToolErrorCodes.NOT_READY, "the libimagequant runtime cannot be loaded on this device")
            val call = try {
                QuantizeCall.of(
                    JSONObject(request.getString(PluginToolInvokeKeys.ARGUMENTS_JSON) ?: "{}"),
                    JSONArray(request.getString(PluginToolInvokeKeys.INPUTS_JSON) ?: "[]"),
                    JSONArray(request.getString(PluginToolInvokeKeys.OUTPUTS_JSON) ?: "[]"),
                    descriptors,
                )
            } catch (e: Exception) {
                return refuse(PluginToolErrorCodes.INVALID_ARGUMENTS, e.message ?: e.toString())
            }
            try {
                worker.execute { run(invocationId, call, callback) }
            } catch (_: RejectedExecutionException) {
                call.close()
                return Bundle().apply {
                    putBoolean(PluginToolAcceptKeys.ACCEPTED, false)
                    putString(PluginToolAcceptKeys.ERROR_CODE, PluginToolErrorCodes.NOT_READY)
                    putString(PluginToolAcceptKeys.ERROR_MESSAGE, "the Image Quantization tool service is shutting down")
                }
            }
            return Bundle().apply { putBoolean(PluginToolAcceptKeys.ACCEPTED, true) }
        }

        override fun cancel(request: Bundle?) {
            val invocationId = request?.getString(PluginToolCancelKeys.INVOCATION_ID) ?: return
            cancelled.add(invocationId)
            running?.takeIf { it.first == invocationId }?.second?.cancel()
        }
    }

    private fun run(invocationId: String, call: QuantizeCall, callback: IPluginToolCallback) {
        var png: File? = null
        var bitmap: Bitmap? = null
        try {
            if (cancelled.remove(invocationId)) {
                deliver { callback.onError(error(invocationId, PluginToolErrorCodes.CANCELLED, "cancelled before the quantization started")) }
                return
            }
            val encoded = FileInputStream(call.image.fileDescriptor).readBytes()
            if (encoded.size > PluginToolLimits.MAX_DESCRIPTOR_BYTES) {
                deliver {
                    callback.onError(error(invocationId, PluginToolErrorCodes.LIMIT_EXCEEDED,
                        "the image has ${encoded.size} bytes, more than the ${PluginToolLimits.MAX_DESCRIPTOR_BYTES} of an image input"))
                }
                return
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(encoded, 0, encoded.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                deliver { callback.onError(error(invocationId, PluginToolErrorCodes.INPUT_UNREADABLE, "the image could not be decoded")) }
                return
            }
            val pixels = bounds.outWidth.toLong() * bounds.outHeight
            if (pixels > ImageQuantToolCatalog.MAX_PIXELS) {
                deliver {
                    callback.onError(error(invocationId, PluginToolErrorCodes.LIMIT_EXCEEDED,
                        "PIXEL_LIMIT: the image has $pixels pixels (${bounds.outWidth}x${bounds.outHeight}), more than ${ImageQuantToolCatalog.MAX_PIXELS}"))
                }
                return
            }
            val decoded = BitmapFactory.decodeByteArray(encoded, 0, encoded.size, BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 })
            if (decoded == null) {
                deliver { callback.onError(error(invocationId, PluginToolErrorCodes.INPUT_UNREADABLE, "the image could not be decoded")) }
                return
            }
            bitmap = decoded
            val token = PngQuantBridge.CancellationToken()
            running = invocationId to token
            if (cancelled.remove(invocationId)) token.cancel()
            val file = File(File(cacheDir, OUTPUT_DIRECTORY).apply { mkdirs() }, "${UUID.randomUUID()}.png")
            png = file
            val result = try {
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_TRUNCATE or ParcelFileDescriptor.MODE_READ_WRITE).use { output ->
                    PngQuantBridge.nativeQuantizeToFileDescriptorWithResourceControls(
                        decoded, output.fileDescriptor,
                        call.maxColors, call.speed, call.minQuality, call.maxQuality, call.ditheringLevel, call.posterizeBits, call.preserveAlpha,
                        ImageQuantToolCatalog.MAX_PIXELS, ImageQuantToolCatalog.MAX_MEMORY_BYTES, token,
                    )
                }
            } finally {
                running = null
            }
            if (cancelled.remove(invocationId)) {
                deliver { callback.onError(error(invocationId, PluginToolErrorCodes.CANCELLED, "cancelled during the quantization")) }
                return
            }
            val bytes = file.length()
            if (call.wantsPng && bytes > PluginToolLimits.MAX_DESCRIPTOR_BYTES) {
                deliver {
                    callback.onError(error(invocationId, PluginToolErrorCodes.LIMIT_EXCEEDED,
                        "the PNG has $bytes bytes, more than the ${PluginToolLimits.MAX_DESCRIPTOR_BYTES} AutoJs6 accepts as an output; lower maxColors or maxQuality"))
                }
                return
            }
            val width = decoded.width
            val height = decoded.height
            val resultJson = JSONObject()
                .put("width", width)
                .put("height", height)
                .put("bytes", bytes)
                .put("quality", result.quality)
                .put("quantizationError", Math.round(result.quantizationError * 10_000.0) / 10_000.0)
                .put("peakWorkingMemoryBytes", result.peakWorkingMemoryBytes)
            val outputs = if (call.wantsPng) arrayOf(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)) else emptyArray()
            try {
                deliver {
                    callback.onResult(Bundle().apply {
                        putString(PluginToolResultKeys.INVOCATION_ID, invocationId)
                        putString(PluginToolResultKeys.RESULT_JSON, resultJson.toString())
                        putString(PluginToolResultKeys.TEXT, ImageQuantToolCatalog.summary(width, height, bytes, result.quality))
                        putString(PluginToolResultKeys.OUTPUTS_JSON, JSONArray().apply {
                            if (outputs.isNotEmpty()) put(JSONObject().put("name", ImageQuantToolCatalog.OUTPUT_PNG).put("mimeType", "image/png"))
                        }.toString())
                    }, outputs)
                }
            } finally {
                outputs.forEach { runCatching { it.close() } }
            }
        } catch (e: PngQuantBridge.QualityTooLowException) {
            deliver { callback.onError(error(invocationId, PluginToolErrorCodes.FAILED, "QUALITY_TOO_LOW: ${e.message ?: "the image cannot reach minQuality ${call.minQuality} with ${call.maxColors} colors"}")) }
        } catch (e: PngQuantBridge.ResourceLimitException) {
            deliver { callback.onError(error(invocationId, PluginToolErrorCodes.LIMIT_EXCEEDED, "${e.reason}: ${limitDetail(e)}")) }
        } catch (_: PngQuantBridge.QuantizationCancelledException) {
            cancelled.remove(invocationId)
            deliver { callback.onError(error(invocationId, PluginToolErrorCodes.CANCELLED, "cancelled during the quantization")) }
        } catch (e: IllegalArgumentException) {
            deliver { callback.onError(error(invocationId, PluginToolErrorCodes.INVALID_ARGUMENTS, e.message ?: e.toString())) }
        } catch (t: Throwable) {
            val code = if (cancelled.remove(invocationId)) PluginToolErrorCodes.CANCELLED else PluginToolErrorCodes.FAILED
            deliver { callback.onError(error(invocationId, code, "the quantization failed: ${t.message ?: t}")) }
        } finally {
            bitmap?.recycle()
            png?.delete()
            call.close()
        }
    }

    private fun limitDetail(e: PngQuantBridge.ResourceLimitException): String = when (e.reason) {
        "PIXEL_LIMIT" -> "the image has ${e.actualPixels} pixels, more than ${e.maxPixels}"
        "MEMORY_LIMIT" -> "the quantization needs ${e.requiredMemoryBytes} bytes of working memory, more than ${e.maxMemoryBytes}"
        else -> "the working memory could not be allocated"
    }

    /** The host may be gone by the time a result is ready; there is nobody left to tell. */
    private inline fun deliver(block: () -> Unit) {
        try {
            block()
        } catch (_: RemoteException) {
        }
    }

    private fun error(invocationId: String, code: String, message: String) = Bundle().apply {
        putString(PluginToolErrorKeys.INVOCATION_ID, invocationId)
        putString(PluginToolErrorKeys.CODE, code)
        putString(PluginToolErrorKeys.MESSAGE, message)
    }

    /** One accepted call: its options, whether the caller wants the PNG, and the descriptor it owns until it ends. */
    private class QuantizeCall(
        val image: ParcelFileDescriptor,
        val maxColors: Int,
        val speed: Int,
        val minQuality: Int,
        val maxQuality: Int,
        val ditheringLevel: Float,
        val posterizeBits: Int,
        val preserveAlpha: Boolean,
        val wantsPng: Boolean,
        private val descriptors: List<ParcelFileDescriptor>,
    ) {
        fun close() = descriptors.forEach { runCatching { it.close() } }

        companion object {
            /** The options of `images.quantize`: quality sets maxQuality and, when given, minQuality (roadmap D52). */
            fun of(arguments: JSONObject, inputs: JSONArray, outputs: JSONArray, descriptors: List<ParcelFileDescriptor>): QuantizeCall {
                require(inputs.length() == descriptors.size) { "inputsJson describes ${inputs.length()} descriptors, ${descriptors.size} arrived" }
                val index = (0 until inputs.length()).firstOrNull { inputs.getJSONObject(it).optString(PluginToolInputJson.NAME) == "image" }
                    ?: throw IllegalArgumentException("the image did not arrive")
                fun int(name: String): Int? = if (arguments.has(name) && !arguments.isNull(name)) arguments.getInt(name) else null
                val quality = int("quality")
                val maxQuality = int("maxQuality") ?: quality ?: ImageQuantToolCatalog.DEFAULT_QUALITY
                val minQuality = int("minQuality") ?: quality ?: 0
                require(minQuality in 0..100 && maxQuality in 0..100) { "minQuality and maxQuality must lie between 0 and 100" }
                require(minQuality <= maxQuality) { "minQuality $minQuality is above maxQuality $maxQuality" }
                val maxColors = int("maxColors") ?: ImageQuantToolCatalog.DEFAULT_MAX_COLORS
                val speed = int("speed") ?: ImageQuantToolCatalog.DEFAULT_SPEED
                val posterizeBits = int("posterizeBits") ?: ImageQuantToolCatalog.DEFAULT_POSTERIZE_BITS
                val dithering = arguments.optDouble("ditheringLevel", ImageQuantToolCatalog.DEFAULT_DITHERING_LEVEL)
                require(maxColors in 2..256) { "maxColors must lie between 2 and 256" }
                require(speed in 1..10) { "speed must lie between 1 and 10" }
                require(posterizeBits in 0..4) { "posterizeBits must lie between 0 and 4" }
                require(dithering in 0.0..1.0) { "ditheringLevel must lie between 0 and 1" }
                return QuantizeCall(
                    image = descriptors[index],
                    maxColors = maxColors,
                    speed = speed,
                    minQuality = minQuality,
                    maxQuality = maxQuality,
                    ditheringLevel = dithering.toFloat(),
                    posterizeBits = posterizeBits,
                    preserveAlpha = arguments.optBoolean("preserveAlpha", ImageQuantToolCatalog.DEFAULT_PRESERVE_ALPHA),
                    wantsPng = (0 until outputs.length()).any { outputs.optString(it) == ImageQuantToolCatalog.OUTPUT_PNG },
                    descriptors = descriptors,
                )
            }
        }
    }

    private companion object {
        const val MAX_REMEMBERED_CANCELS = 64
        const val OUTPUT_DIRECTORY = "imagequant-tool-outputs"

        /** Loading [PngQuantBridge] loads the native library; a device without a matching ABI cannot run the tool. */
        val nativeReady: Boolean by lazy { runCatching { PngQuantBridge.nativeProbe() }.isSuccess }
    }
}
