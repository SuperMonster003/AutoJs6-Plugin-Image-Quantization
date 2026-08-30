package io.github.supermonster003.autojs6.plugin.imagequant

import android.graphics.Bitmap
import android.os.Build
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import org.autojs.autojs.runtime.api.PngQuantBridge
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/** Opt-in reproducible v4 benchmark. CI selects this class and sets pngquantBenchmark=true. */
class PngQuantBenchmarkInstrumentedTest {

    @Test
    fun recordReferenceMatrix() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        assumeTrue(
            "Set instrumentation argument pngquantBenchmark=true to run the benchmark",
            InstrumentationRegistry.getArguments().getString("pngquantBenchmark") == "true",
        )
        val context = instrumentation.targetContext

        withBitmap(deterministicBitmap(320, 180)) { warmup ->
            quantize(warmup, speed = 10, maxColors = 64)
        }

        val measurements = CASES.map { benchmarkCase(it) }
        val report = buildJson(measurements)
        File(context.filesDir, REPORT_FILE_NAME).writeText(report, Charsets.UTF_8)
        println("PNGQ_BENCHMARK_JSON=$report")
    }

    private fun benchmarkCase(case: BenchmarkCase): Measurement =
        withBitmap(deterministicBitmap(case.width, case.height)) { bitmap ->
            // One unmeasured iteration resolves code/data pages before the reported sample set.
            quantize(bitmap, case.speed, case.maxColors)
            val durations = LongArray(ITERATIONS)
            var peakWorkingMemoryBytes = 0L
            var outputBytes = 0
            repeat(ITERATIONS) { iteration ->
                Runtime.getRuntime().gc()
                SystemClock.sleep(75L)
                val started = SystemClock.elapsedRealtimeNanos()
                val result = quantize(bitmap, case.speed, case.maxColors)
                durations[iteration] =
                    (SystemClock.elapsedRealtimeNanos() - started + 500_000L) / 1_000_000L
                peakWorkingMemoryBytes = maxOf(
                    peakWorkingMemoryBytes,
                    result.peakWorkingMemoryBytes,
                )
                outputBytes = result.bytes.size
                assertTrue(result.peakWorkingMemoryBytes > 0L)
                assertTrue(result.bytes.isNotEmpty())
            }
            Measurement(
                case = case,
                medianDurationMs = durations.sorted()[ITERATIONS / 2],
                peakWorkingMemoryBytes = peakWorkingMemoryBytes,
                outputBytes = outputBytes,
            )
        }

    private fun quantize(
        bitmap: Bitmap,
        speed: Int,
        maxColors: Int,
    ): PngQuantBridge.Result = PngQuantBridge.nativeQuantizeWithResourceControls(
        bitmap,
        maxColors,
        speed,
        0,
        100,
        0.0F,
        0,
        true,
        DEFAULT_MAX_PIXELS,
        DEFAULT_MAX_MEMORY_BYTES,
        PngQuantBridge.CancellationToken(),
    )

    private fun deterministicBitmap(width: Int, height: Int): Bitmap =
        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            var state = 0x6d2b79f5
            val row = IntArray(width)
            for (y in 0 until height) {
                for (x in row.indices) {
                    state = state xor (state shl 13)
                    state = state xor (state ushr 17)
                    state = state xor (state shl 5)
                    val gradient = ((x * 255 / width) shl 16) or ((y * 255 / height) shl 8)
                    row[x] = 0xff000000.toInt() or ((state xor gradient) and 0x00ffffff)
                }
                setPixels(row, 0, width, 0, y, width, 1)
            }
        }

    private fun buildJson(measurements: List<Measurement>): String = buildString {
        append('{')
        append("\"schemaVersion\":1,")
        append("\"environment\":{")
        append("\"sdk\":").append(Build.VERSION.SDK_INT).append(',')
        append("\"abi\":\"").append(Build.SUPPORTED_ABIS.first()).append("\",")
        append("\"model\":\"").append(jsonEscape(Build.MODEL)).append("\",")
        append("\"device\":\"").append(jsonEscape(Build.DEVICE)).append("\"")
        append("},\"iterations\":").append(ITERATIONS).append(',')
        append("\"cases\":[")
        measurements.forEachIndexed { index, measurement ->
            if (index > 0) append(',')
            append('{')
            append("\"id\":\"").append(measurement.case.id).append("\",")
            append("\"width\":").append(measurement.case.width).append(',')
            append("\"height\":").append(measurement.case.height).append(',')
            append("\"speed\":").append(measurement.case.speed).append(',')
            append("\"maxColors\":").append(measurement.case.maxColors).append(',')
            append("\"medianDurationMs\":").append(measurement.medianDurationMs).append(',')
            append("\"peakWorkingMemoryBytes\":")
                .append(measurement.peakWorkingMemoryBytes).append(',')
            append("\"outputBytes\":").append(measurement.outputBytes)
            append('}')
        }
        append("]}")
    }

    private fun jsonEscape(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"")

    private inline fun <T> withBitmap(bitmap: Bitmap, block: (Bitmap) -> T): T =
        try {
            block(bitmap)
        } finally {
            bitmap.recycle()
        }

    private data class BenchmarkCase(
        val id: String,
        val width: Int,
        val height: Int,
        val speed: Int,
        val maxColors: Int,
    )

    private data class Measurement(
        val case: BenchmarkCase,
        val medianDurationMs: Long,
        val peakWorkingMemoryBytes: Long,
        val outputBytes: Int,
    )

    private companion object {
        const val REPORT_FILE_NAME = "imagequant-benchmark.json"
        const val ITERATIONS = 3
        const val DEFAULT_MAX_PIXELS = 16_000_000L
        const val DEFAULT_MAX_MEMORY_BYTES = 256L * 1024L * 1024L

        val CASES = listOf(
            BenchmarkCase("640x360-s10-c64", 640, 360, 10, 64),
            BenchmarkCase("640x360-s4-c256", 640, 360, 4, 256),
            BenchmarkCase("1280x720-s8-c128", 1280, 720, 8, 128),
            BenchmarkCase("1280x720-s3-c256", 1280, 720, 3, 256),
            BenchmarkCase("1920x1080-s10-c64", 1920, 1080, 10, 64),
            BenchmarkCase("1920x1080-s8-c256", 1920, 1080, 8, 256),
        )
    }
}
